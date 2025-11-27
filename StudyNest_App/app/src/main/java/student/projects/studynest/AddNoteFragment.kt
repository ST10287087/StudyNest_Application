package student.projects.studynest

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Response
import retrofit2.Callback
import student.projects.studynest.databinding.FragmentAddNoteBinding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch // To launch coroutines in the lifecycle scope
import java.util.Date // For timestamping notes

// Fragment for adding a new note.
class AddNoteFragment : Fragment() {
    // View binding for the fragment layout
    private var _binding: FragmentAddNoteBinding? = null
    private val binding get() = _binding!!

    // Firebase Authentication instance to get the current user's UID
    private lateinit var auth: FirebaseAuth

    private lateinit var repository: NoteRepository


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddNoteBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = NoteRepository(requireContext())
        // Initialise Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Set up the toolbar and the back navigation
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }


        binding.btnSave.setOnClickListener { addNote() }
    }


    private fun getUserUid(): String? = auth.currentUser?.uid


    private fun addNote() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val userUid = getUserUid()

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter title and description", Toast.LENGTH_SHORT).show()
            return
        }

        if (userUid.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        // Create a Note object with the user's input
        val note = Note(
            id = null, // no server ID yet
            userId = userUid,
            title = title,
            description = description,
            createdAt = Date() // Set creation date locally
        )

        viewLifecycleOwner.lifecycleScope.launch {
            repository.saveNote(note)
            // UI updates instantly, then syncs in background
            Toast.makeText(requireContext(), "Note saved!", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

    }

    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
