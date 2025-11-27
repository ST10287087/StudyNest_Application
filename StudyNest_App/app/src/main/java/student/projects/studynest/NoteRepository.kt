package student.projects.studynest

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow

class NoteRepository(context: Context) {

    val noteDao = AppDatabase.getDatabase(context).noteDao()
    private val workManager = WorkManager.getInstance(context)

    // UI gets data from the local DB only
    fun getNotes(userId: String): Flow<List<Note>> {
        return noteDao.getNotes(userId)
    }
    suspend fun getAllNotes(): List<Note> = noteDao.getAllNotes()

    // UI call when adding or editing a note.
    suspend fun saveNote(note: Note) {
        // Save to local DB immediately, marked as unsynced
        noteDao.insertNote(note.copy(isSynced = false))
        // Start the background sync job
        startSyncWorker()
    }

    suspend fun deleteNote(note: Note) {
        // Mark for deletion locally
        noteDao.insertNote(note.copy(requiresDeletion = true))
        // Start the background sync job
        startSyncWorker()
    }

    suspend fun getUnsyncedNotes(): List<Note> = noteDao.getUnsyncedNotes()
    suspend fun getDeletedNotes(): List<Note> = noteDao.getDeletedNotes()
    suspend fun markNoteAsSynced(note: Note, newServerId: String?) {
        // Update locally
        noteDao.deleteNoteByLocalId(note.localId)
        noteDao.insertNote(
            note.copy(
                id = newServerId ?: note.id, // Update with the real server ID
                isSynced = true
            )
        )
    }
    suspend fun removeDeletedNote(note: Note) {
        noteDao.deleteNoteByLocalId(note.localId)
    }

    suspend fun getNoteByLocalId(localId: String): Note? {
        return noteDao.getNoteByLocalId(localId)
    }

    fun triggerSync() {
        startSyncWorker()
    }

    private fun startSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // Create a unique sync request
        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniqueWork(
            "full_sync", // A unique name for this job
            ExistingWorkPolicy.KEEP, // skip a job that's already running
            syncRequest
        )
    }
}