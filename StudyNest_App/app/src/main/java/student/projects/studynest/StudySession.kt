package student.projects.studynest

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "study_sessions")
data class StudySession(
    val id: String?,
    val userId: String,
    val title: String,
    val studyDate: String,

    // Local primary key
    @PrimaryKey
    val localId: String = UUID.randomUUID().toString(),

    // Sync flags
    val isSynced: Boolean = false,
    val requiresDeletion: Boolean = false
)