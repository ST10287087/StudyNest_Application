package student.projects.studynest

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.findNavController
import retrofit2.Callback
import student.projects.studynest.databinding.FragmentAddStudySessionBinding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch


class AddStudySessionFragment : Fragment() {
    // View binding for the fragment's layout
    private var _binding: FragmentAddStudySessionBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: StudySessionRepository // Repository for managing study sessions
    private lateinit var auth: FirebaseAuth

    private var fullIsoDateTime: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddStudySessionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // back button
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        // Variable to hold the selected date string
        var selectedDate: String? = null
        auth = FirebaseAuth.getInstance()
        val userId = auth.currentUser?.uid

        // Ensure user is logged in before proceeding
        if (userId == null) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        repository = StudySessionRepository(requireContext())

        // Set up the date picker dialog when the Pick Date button is clicked
        binding.btnPickDate.setOnClickListener {
            val calendar = Calendar.getInstance()

            // Pick the Date
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, day)

                    //Pick the Time
                    TimePickerDialog(
                        requireContext(),
                        { _, hour, minute ->
                            calendar.set(Calendar.HOUR_OF_DAY, hour)
                            calendar.set(Calendar.MINUTE, minute)
                            calendar.set(Calendar.SECOND, 0) // Reset seconds to 0

                            val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault())
                            fullIsoDateTime = isoFormatter.format(calendar.time)

                            // Format for User Display
                            val displayFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                            binding.btnPickDate.text = displayFormatter.format(calendar.time)
                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        true
                    ).show()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }


        // Set up the Save button click listener to add the new session
        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString()

            if (title.isEmpty() || fullIsoDateTime == null) {
                Toast.makeText(requireContext(), "Please enter title and pick a date", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val session = StudySession(
                id = null, // No server ID yet
                userId = userId,
                title = title,
                studyDate = fullIsoDateTime!!
            )

            // Save to repository using a coroutine
            viewLifecycleOwner.lifecycleScope.launch {
                repository.saveSession(session)
                Toast.makeText(requireContext(), "Study session added!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
