package student.projects.studynest

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import student.projects.studynest.databinding.FragmentAnalyticsBinding
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.util.Locale

class AnalyticsFragment : Fragment() {
    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!
    private val auth = FirebaseAuth.getInstance()

    private lateinit var noteRepository: NoteRepository
    private lateinit var sessionRepository: StudySessionRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        noteRepository = NoteRepository(requireContext())
        sessionRepository = StudySessionRepository(requireContext())

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        loadAnalyticsLocally()
    }

    private fun loadAnalyticsLocally() {
        val userId = auth.currentUser?.uid ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val notesDeferred = async { noteRepository.getNotes(userId).first() }
                val sessionsDeferred = async { sessionRepository.getSessions(userId).first() }

                val notes = notesDeferred.await()
                val sessions = sessionsDeferred.await()

                binding.tvTotalNotes.text = notes.size.toString()
                binding.tvTotalSessions.text = sessions.size.toString()

                // Calculate Weekly Activity Locally
                val now = ZonedDateTime.now()
                val sevenDaysAgo = now.minusDays(7)

                // Filter and Group
                val weeklyActivity = sessions
                    .mapNotNull { session ->
                        try {
                            ZonedDateTime.parse(session.studyDate)
                        } catch (_: Exception) {
                            null // Ignore invalid dates
                        }
                    }
                    .filter { it.isAfter(sevenDaysAgo) }
                    .groupBy {
                        // Group by Day Name
                        it.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
                    }
                    .mapValues { it.value.size } // Count sessions per day

                // Draw the Chart
                drawChart(weeklyActivity)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun drawChart(activityMap: Map<String, Int>) {
        binding.llWeeklyChart.removeAllViews()

        if (activityMap.isEmpty()) {
            val emptyView = TextView(requireContext()).apply {
                text = "No sessions scheduled recently."
                textSize = 16f
            }
            binding.llWeeklyChart.addView(emptyView)
            return
        }

        // Find Max for scaling
        val maxCount = activityMap.values.maxOrNull() ?: 1

        // Define standard order
        val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

        daysOfWeek.forEach { day ->
            val count = activityMap[day] ?: 0

            // Inflate and Bind
            val rowView = layoutInflater.inflate(R.layout.item_analytics_row, binding.llWeeklyChart, false)

            rowView.findViewById<TextView>(R.id.tvDayName).text = day.take(3)
            rowView.findViewById<TextView>(R.id.tvCount).text = count.toString()

            val progressBar = rowView.findViewById<ProgressBar>(R.id.progressBar)
            progressBar.max = maxCount
            progressBar.progress = count

            binding.llWeeklyChart.addView(rowView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}