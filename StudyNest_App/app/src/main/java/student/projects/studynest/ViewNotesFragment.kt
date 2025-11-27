package student.projects.studynest

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import student.projects.studynest.databinding.FragmentViewNotesBinding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

// Fragment responsible for displaying the list of user notes
class ViewNotesFragment : Fragment() {
    // View binding instance for this fragment
    private var _binding: FragmentViewNotesBinding? = null

    // Non-null accessor for the view binding
    private val binding get() = _binding!!
    // List to hold the notes fetched from the server
    private var notesList = mutableListOf<Note>()

    // Firebase authentication instance
    private lateinit var auth: FirebaseAuth

    // Adapter for the RecyclerView to display notes
    private lateinit var notesAdapter: NotesAdapter

    private lateinit var repository: NoteRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentViewNotesBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = NoteRepository(requireContext())

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }


        auth = FirebaseAuth.getInstance()

        binding.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        notesAdapter = NotesAdapter(
            notesList,
            onEdit = { note -> showEditNoteFragment(note) },
            onDelete = { note -> deleteNote(note) }
        )
        binding.rvNotes.adapter = notesAdapter

        binding.btnAddNew.setOnClickListener {
            findNavController().navigate(R.id.action_viewNotesFragment_to_addNoteFragment)
        }
        repository.triggerSync()
        observeNotes()
    }

    private fun observeNotes() {
        val userUid = getUserUid() ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            repository.getNotes(userUid).collect { notes ->
                // This runs every time the local DB changes
                notesList.clear()
                notesList.addAll(notes)
                notesAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun getUserUid(): String? = auth.currentUser?.uid


    private fun deleteNote(note: Note) {
        viewLifecycleOwner.lifecycleScope.launch {
            repository.deleteNote(note)
            Toast.makeText(requireContext(), "Note marked for deletion", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showEditNoteFragment(note: Note) {
        val bundle = Bundle().apply {
            putString("note_local_id", note.localId)
        }
        findNavController().navigate(R.id.action_viewNotesFragment_to_editNoteFragment, bundle)
    }

    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
