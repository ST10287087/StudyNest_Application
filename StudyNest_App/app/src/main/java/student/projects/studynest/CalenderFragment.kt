package student.projects.studynest

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import student.projects.studynest.databinding.FragmentCalenderBinding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale


class CalenderFragment : Fragment() {
    // View binding instance for this fragment
    private var _binding: FragmentCalenderBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: StudySessionRepository
    private lateinit var userId: String// The ID of the currently logged-in user
    private lateinit var adapter: StudySessionAdapter// Adapter for the RecyclerView that displays study sessions
    private var allSessions = listOf<StudySession>()// List to hold the fetched study sessions

    private var selectedDateString: String = ""
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout using view binding
        _binding = FragmentCalenderBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set up the toolbar with a back navigation button
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        repository = StudySessionRepository(requireContext()) // Initialise the study repository

        adapter = StudySessionAdapter(emptyList())
        binding.rvSessions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSessions.adapter = adapter

        val currentUser = FirebaseAuth.getInstance().currentUser
        // Get the current user's ID, return if not available
        userId = currentUser?.uid ?: ""
        if (userId.isEmpty()) return

        val calendar = Calendar.getInstance()
        updateSelectedDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))

        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            updateSelectedDate(year, month, dayOfMonth)
            filterSessionsForSelectedDate()
        }

        // Set up the button to navigate to the AddStudySessionFragment
        binding.btnAddSession.setOnClickListener {
            findNavController().navigate(R.id.action_calenderFragment_to_addStudySessionFragment)
        }

        // Start observing the local database
        observeStudySessions()

        // Trigger a sync with the server
        repository.triggerSync()
    }

    private fun updateSelectedDate(year: Int, month: Int, dayOfMonth: Int) {

        selectedDateString = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth)
    }

    private fun filterSessionsForSelectedDate() {
        // Filter the  list for sessions starting with the selected date string
        val sessionsForDay = allSessions.filter {
            it.studyDate.startsWith(selectedDateString)
        }.sortedBy { it.studyDate } // Sort by time ascending

        adapter.updateSessions(sessionsForDay)

    }

    private fun observeStudySessions() {
        viewLifecycleOwner.lifecycleScope.launch {
            repository.getSessions(userId).collect { sessionList ->
                if (!isAdded) return@collect
                allSessions = sessionList
                filterSessionsForSelectedDate()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
