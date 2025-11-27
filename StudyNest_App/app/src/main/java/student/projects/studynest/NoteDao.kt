package student.projects.studynest

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    // Get all notes for a user
    @Query("SELECT * FROM notes WHERE userId = :userId AND requiresDeletion = 0 ORDER BY createdAt DESC")
    fun getNotes(userId: String): Flow<List<Note>>

    // Get all notes that need to be created on the server
    @Query("SELECT * FROM notes WHERE isSynced = 0 AND requiresDeletion = 0")
    suspend fun getUnsyncedNotes(): List<Note>

    // Get all notes that need to be deleted from the server
    @Query("SELECT * FROM notes WHERE requiresDeletion = 1")
    suspend fun getDeletedNotes(): List<Note>

    // Insert a note. If it already exists, replace it.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    // Insert multiple notes
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<Note>)

    // Delete a note by its local ID
    @Query("DELETE FROM notes WHERE localId = :localId")
    suspend fun deleteNoteByLocalId(localId: String)

    // Get a note by its local ID
    @Query("SELECT * FROM notes WHERE localId = :localId LIMIT 1")
    suspend fun getNoteByLocalId(localId: String): Note?

    // Get all notes
    @Query("SELECT * FROM notes")
    suspend fun getAllNotes(): List<Note>
}