package student.projects.studynest

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class NotesAdapter(
    private val notesList: List<Note>,
    private val onEdit: (Note) -> Unit,
    private val onDelete: (Note) -> Unit
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {


    inner class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // TextViews to display the note's title, description, and creation date.
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)

        // Buttons for editing and deleting the note.
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    // Creates new views (invoked by the layout manager).
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notesList[position]
        // Set the text for the title, description, and date TextViews.
        holder.tvTitle.text = note.title
        holder.tvDescription.text = note.description
        holder.tvDate.text = note.createdAt?.toReadableString() ?: "No date"

        // Set up click listeners for the edit and delete buttons.
        holder.btnEdit.setOnClickListener { onEdit(note) }
        holder.btnDelete.setOnClickListener { onDelete(note) }
    }


    override fun getItemCount(): Int = notesList.size
}



    private fun Date.toReadableString(): String {
        val format = SimpleDateFormat("yyyy -MM-dd  HH:mm", Locale.getDefault())
        return format.format(this)
    }

