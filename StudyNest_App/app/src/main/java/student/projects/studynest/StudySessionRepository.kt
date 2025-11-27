package student.projects.studynest

import android.content.Context
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow
import androidx.work.ExistingWorkPolicy

class StudySessionRepository(context: Context) {
    // Data Access Object for study sessions, from the Room database.
    val sessionDao = AppDatabase.getDatabase(context).studySessionDao()
    // WorkManager instance to handle background tasks like syncing.
    private val workManager = WorkManager.getInstance(context)

    // Retrieves all study sessions for a specific user as a Flow, which updates automatically.
    fun getSessions(userId: String): Flow<List<StudySession>> {
        return sessionDao.getSessions(userId)
    }

    // Saves a new or updated session to the local database.
    suspend fun saveSession(session: StudySession) {
        // Save to local DB immediately, marked as unsynced
        sessionDao.insertSession(session.copy(isSynced = false))
        // Schedule a background sync job.
        startSyncWorker()
    }

    // Marks a session for deletion.
    suspend fun deleteSession(session: StudySession) {
        // Mark for deletion locally
        sessionDao.insertSession(session.copy(requiresDeletion = true))
        // Schedule a background sync job.
        startSyncWorker()
    }

    // Fetches all sessions that haven't been synced with the server yet.
    suspend fun getUnsyncedSessions(): List<StudySession> = sessionDao.getUnsyncedSessions()
    // Fetches all sessions that are marked for deletion from the server.
    suspend fun getDeletedSessions(): List<StudySession> = sessionDao.getDeletedSessions()
    // Fetches all sessions from the local database.
    suspend fun getAllSessions(): List<StudySession> = sessionDao.getAllSessions()

    // Updates a local session to mark it as synced with the server.
    suspend fun markSessionAsSynced(session: StudySession, newServerId: String?) {
        sessionDao.deleteSessionByLocalId(session.localId) // Remove the old local version.
        // Insert the updated session, marking it as synced and updating its ID if it was newly created on the server.
        sessionDao.insertSession(
            session.copy(
                id = newServerId ?: session.id,
                isSynced = true
            )
        )
    }

    // Permanently removes a session from the local database after it's been deleted from the server.
    suspend fun removeDeletedSession(session: StudySession) {
        sessionDao.deleteSessionByLocalId(session.localId)
    }

    // Manually triggers the background sync process.
    fun triggerSync() {
        startSyncWorker()
    }

    private fun startSyncWorker() {
        // Define constraints for the sync worker, e.g., requires network connection.
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        // Enqueue a unique work request to prevent multiple syncs from running simultaneously.
        workManager.enqueueUniqueWork(
            "full_sync", // A unique name for this work.
            ExistingWorkPolicy.KEEP, // If a sync is already pending, keep it and don't add a new one.
            syncRequest
        )
    }
}