@file:Suppress("DEPRECATION")

package student.projects.studynest

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import student.projects.studynest.databinding.FragmentEditNoteBinding
import java.util.Date


// Fragment for editing an existing note.
@Suppress("DEPRECATION")
class EditNoteFragment : Fragment() {
    private var _binding: FragmentEditNoteBinding? = null // View binding for the fragment's layout.
    private val binding get() = _binding!!

    // Repository for data operations.
    private lateinit var repository: NoteRepository

    // The local ID of the note being edited.
    private var noteLocalId: String? = null

    // The current Note object being edited.
    private var currentNote: Note? = null

    // Firebase authentication instance.
    private lateinit var auth: FirebaseAuth


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        // Get the local ID string from the navigation arguments
        arguments?.let {
            noteLocalId = it.getString("note_local_id")
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditNoteBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialise repository
        repository = NoteRepository(requireContext())

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSave.setOnClickListener { updateNote() }

        // Fetch the note details from the local DB
        noteLocalId?.let {
            if (it.isNotEmpty()) {
                getNoteDetails(it)
            }
        }
    }


    private fun getNoteDetails(localId: String) {
        // Use a coroutine to fetch from the local database
        viewLifecycleOwner.lifecycleScope.launch {
            currentNote = repository.getNoteByLocalId(localId)
            currentNote?.let {
                binding.etTitle.setText(it.title)
                binding.etDescription.setText(it.description)
            } ?: run {
                Toast.makeText(requireContext(), "Failed to load note details", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun updateNote() {
        val updatedTitle = binding.etTitle.text.toString().trim()
        val updatedDescription = binding.etDescription.text.toString().trim()
        val localNoteToUpdate = currentNote ?: return

        if (updatedTitle.isEmpty() || updatedDescription.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter title and description", Toast.LENGTH_SHORT).show()
            return
        }

        // Create the updated note object, keeping its ID and local ID
        val updatedNote = localNoteToUpdate.copy(
            title = updatedTitle,
            description = updatedDescription,
            isSynced = false // Mark as unsynced
        )

        // Save to repository
        viewLifecycleOwner.lifecycleScope.launch {
            repository.saveNote(updatedNote)
            Toast.makeText(requireContext(), "Note updated!", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}