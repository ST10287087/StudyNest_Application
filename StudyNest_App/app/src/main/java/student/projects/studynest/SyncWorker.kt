package student.projects.studynest

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import retrofit2.HttpException
import java.io.IOException
import java.util.UUID

class SyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val noteRepository = NoteRepository(appContext)
    private val sessionRepository = StudySessionRepository(appContext)

    private val apiService = RetrofitClient.instance
    private val auth = FirebaseAuth.getInstance() // Firebase Auth

    override suspend fun doWork(): Result {
        val userId = auth.currentUser?.uid
        if (userId.isNullOrEmpty()) {
            // If user is logged out, we can't sync
            return Result.success()
        }

        try {
            // Upload note deletions
            val notesToDelete = noteRepository.getDeletedNotes()
            notesToDelete.forEach { note ->
                if (note.id != null) {
                    apiService.deleteNote(note.id)
                }
                noteRepository.removeDeletedNote(note)
            }

            val sessionsToDelete = sessionRepository.getDeletedSessions()
            sessionsToDelete.forEach { session ->
                // apiService.deleteStudySession(session.id) // API does not support
                sessionRepository.removeDeletedSession(session)
            }

            // Upload note creation or changes
            val unsyncedNotes = noteRepository.getUnsyncedNotes()
            unsyncedNotes.forEach { note ->

                val request = NoteRequest(
                    id = note.id,
                    userId = note.userId,
                    title = note.title,
                    description = note.description
                )

                if (note.id == null) {
                    // Send 'request' instead of 'note'
                    apiService.addNote(request)
                    noteRepository.removeDeletedNote(note)
                } else {
                    // Send 'request' instead of 'note'
                    apiService.updateNote(note.id, request)
                    noteRepository.markNoteAsSynced(note, note.id)
                }
            }
            // Upload session creation or changes
            val unsyncedSessions = sessionRepository.getUnsyncedSessions()
            unsyncedSessions.forEach { session ->
                if (session.id == null) {
                    apiService.addStudySession(session)
                    sessionRepository.removeDeletedSession(session)
                } else {
                    sessionRepository.markSessionAsSynced(session, session.id)
                }
            }


            // Download Notes
            val serverNotes = apiService.getNotes(userId)
            val localNotesMap = noteRepository.getAllNotes().filter { it.id != null }.associateBy { it.id }
            val notesToUpsert = serverNotes.map { serverNote ->
                val existingLocalNote = localNotesMap[serverNote.id]
                serverNote.copy(
                    localId = existingLocalNote?.localId ?: UUID.randomUUID().toString(),
                    isSynced = true,
                    requiresDeletion = false
                )
            }
            noteRepository.noteDao.insertNotes(notesToUpsert)

            // Download Sessions
            val serverSessions = apiService.getUserStudySessions(userId)
            val localSessionsMap = sessionRepository.getAllSessions().filter { it.id != null }.associateBy { it.id }
            val sessionsToUpsert = serverSessions.map { serverSession ->
                val existingLocalSession = localSessionsMap[serverSession.id]
                serverSession.copy(
                    localId = existingLocalSession?.localId ?: UUID.randomUUID().toString(),
                    isSynced = true,
                    requiresDeletion = false
                )
            }
            sessionRepository.sessionDao.insertSessions(sessionsToUpsert)

            return Result.success()

        } catch (_: HttpException) {
            return Result.retry()
        } catch (_: IOException) {
            return Result.retry()
        }
    }

}