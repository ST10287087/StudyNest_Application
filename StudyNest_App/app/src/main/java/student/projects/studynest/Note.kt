package student.projects.studynest

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.util.Date
import java.util.UUID


@Entity(tableName = "notes") // Defines the table name for this data class in the Room database.
data class Note(

    @SerializedName("id") // Maps this field to the "id" key during JSON serialization/deserialization.
    val id: String?, // The unique identifier from the remote server (nullable for new local notes).

    @SerializedName("userId") // Maps to the "userId" key in JSON.
    val userId: String, // The ID of the user who owns this note.

    @SerializedName("title") // Maps to the "title" key in JSON.
    val title: String, // The title of the note.

    @SerializedName("description") // Maps to the "description" key in JSON.
    val description: String, // The main content/body of the note.

    @SerializedName("createdAt") // Maps to the "createdAt" key in JSON.
    val createdAt: Date? = null, // The creation timestamp from the server (nullable for new local notes).

    @PrimaryKey
    val localId: String = UUID.randomUUID().toString(), // The primary key for the local Room database, generated on the device.

    // Flag to track if this note is synced with the server
    val isSynced: Boolean = false, // A flag to indicate if the note has been successfully saved to the remote server.


    val requiresDeletion: Boolean = false // A flag to mark a note for deletion on the server during the next sync.

) : java.io.Serializable {

    // Secondary constructor to create a Note object, typically from server data.
    constructor(
        id: String,
        userId: String,
        title: String,
        description: String,
        createdAt: Date?
    ) : this(
        id = id,
        userId = userId,
        title = title,
        description = description,
        createdAt = createdAt,
        localId = UUID.randomUUID().toString(), // A new local ID is still generated.
        isSynced = true, // Assumes this note is already synced as it comes from the server.
        requiresDeletion = false
    )
}