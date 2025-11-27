package student.projects.studynest

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {

    // Retrieves all study sessions for a specific user that are not marked for deletion, ordered by date.
    @Query("SELECT * FROM study_sessions WHERE userId = :userId AND requiresDeletion = 0 ORDER BY studyDate DESC")
    fun getSessions(userId: String): Flow<List<StudySession>>

    // Retrieves all study sessions that haven't been synced with the remote server and are not marked for deletion.
    @Query("SELECT * FROM study_sessions WHERE isSynced = 0 AND requiresDeletion = 0")
    suspend fun getUnsyncedSessions(): List<StudySession>


    // Retrieves all study sessions that are marked for deletion from the remote server.
    @Query("SELECT * FROM study_sessions WHERE requiresDeletion = 1")
    suspend fun getDeletedSessions(): List<StudySession>

    // Inserts a single study session into the database. If it already exists, it will be replaced.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySession)

    // Inserts a list of study sessions into the database. If any exist, they will be replaced.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<StudySession>)

    // Deletes a study session from the local database using its local ID.
    @Query("DELETE FROM study_sessions WHERE localId = :localId")
    suspend fun deleteSessionByLocalId(localId: String)

    // Retrieves all study sessions from the database, regardless of user or sync status.
    @Query("SELECT * FROM study_sessions")
    suspend fun getAllSessions(): List<StudySession>
}