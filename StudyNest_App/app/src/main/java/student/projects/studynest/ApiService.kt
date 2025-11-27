package student.projects.studynest


import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class ApiResponse(
    val success: Boolean,
    val message: String
)

data class TokenRequest(
    val userId: String,
    val token: String
)

data class NoteRequest(
    val id: String?,
    val userId: String,
    val title: String,
    val description: String
)

data class AnalyticsResponse(
    @SerializedName("totalNotes")
    val TotalNotes: Int,

    @SerializedName("totalSessions")
    val TotalSessions: Int,

    @SerializedName("weeklyActivity")
    val WeeklyActivity: Map<String, Int>
)

interface ApiService {
    // Add a note
    @POST("api/notes/add")
    suspend fun addNote(@Body note: NoteRequest): ApiResponse

    // Get user notes
    @GET("api/notes/{userUid}")
    suspend fun getNotes(@Path("userUid") userUid: String): List<Note>

    // Update a note
    @PUT("api/notes/update/{id}")
    suspend fun updateNote(@Path("id") id: String, @Body note: NoteRequest): ApiResponse

    // Delete a note
    @DELETE("api/notes/delete/{id}")
    suspend fun deleteNote(@Path("id") id: String): ApiResponse

    // Add a study session
    @POST("api/studysessions/add")
    suspend fun addStudySession(@Body session: StudySession): ApiResponse

    // Get user study sessions
    @GET("api/studysessions/user/{userId}")
    suspend fun getUserStudySessions(@Path("userId") userId: String): List<StudySession>

    // Get note by ID
    @GET("api/notes/note/{id}")
    suspend fun getNote(@Path("id") id: String): Note

    @POST("api/users/register-token")
    suspend fun registerToken(@Body request: TokenRequest): ApiResponse

    @GET("api/analytics/dashboard/{userId}")
    suspend fun getAnalytics(@Path("userId") userId: String): AnalyticsResponse
}