package student.projects.studynest

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import java.util.Date

@Database( // Defines the Room database configuration.
    entities = [Note::class, StudySession::class], // Lists all data entities (tables) for the database.
    version = 1, // Sets the database version for migration purposes.
    exportSchema = false // Disables exporting the database schema to a JSON file.
)
@TypeConverters(Converters::class) // Registers type converters for custom data types.
abstract class AppDatabase : RoomDatabase() { // The main database class for the app, extending RoomDatabase.

    abstract fun noteDao(): NoteDao
    abstract fun studySessionDao(): StudySessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "studynest_database"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @androidx.room.TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @androidx.room.TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

}