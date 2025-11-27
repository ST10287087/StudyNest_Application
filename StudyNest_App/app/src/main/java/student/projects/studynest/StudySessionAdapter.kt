package student.projects.studynest

// Imports for creating the RecyclerView adapter and handling views
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
// Imports for handling date and time formatting
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Adapter for displaying a list of study sessions in a RecyclerView
class StudySessionAdapter(private var sessions: List<StudySession>) :
    RecyclerView.Adapter<StudySessionAdapter.SessionViewHolder>() {

    // Inner class to hold the views for each item in the RecyclerView
    inner class SessionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // TextView to display the session title
        val tvTitle: TextView = view.findViewById(R.id.tvSessionTitle)
        // TextView to display the session time
        val tvTime: TextView = view.findViewById(R.id.tvSessionTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_session, parent, false)
        return SessionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        val session = sessions[position]
        holder.tvTitle.text = session.title

        holder.tvTime.text = formatTime(session.studyDate)
    }

    // Returns the total number of items in the list
    override fun getItemCount() = sessions.size

    fun updateSessions(newSessions: List<StudySession>) {
        sessions = newSessions
        notifyDataSetChanged()
    }

    private fun formatTime(isoString: String): String {
        return try {
            val utcDateTime = ZonedDateTime.parse(isoString)

            val localDateTime = utcDateTime.withZoneSameInstant(ZoneId.systemDefault())

            val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
            localDateTime.format(formatter)

        } catch (e: Exception) {
            e.printStackTrace()
            if (isoString.length >= 10) "All Day" else "Invalid Time"
        }
    }
}
