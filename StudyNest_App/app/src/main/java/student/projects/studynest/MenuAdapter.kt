package student.projects.studynest

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import androidx.core.content.ContextCompat
import android.graphics.Color


data class MenuItem(val title: String, val iconResId: Int)


class MenuAdapter(
    private val menuItems: List<MenuItem>,
    private val settingsManager: SettingsManager,
    private val onItemClicked: (MenuItem) -> Unit
) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    class MenuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: MaterialCardView = view.findViewById(R.id.menu_item_card)
        val icon: ImageView = view.findViewById(R.id.item_icon)
        val title: TextView = view.findViewById(R.id.item_title)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        // Inflate the layout for a single menu item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu, parent, false)

        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        // Get the MenuItem at the current position
        val item = menuItems[position]
        // Set the title and icon from the MenuItem data
        holder.title.text = item.title
        holder.icon.setImageResource(item.iconResId)

        // load and apply the color from saved settings
        val currentPalette = settingsManager.loadTheme().palette
        val primaryColor = ContextCompat.getColor(holder.itemView.context, currentPalette.primaryColorRes)

        // Sets the background color of the card view
        holder.cardView.setCardBackgroundColor(primaryColor)


        // Set icon and title text color to white for better contrast
        holder.icon.setColorFilter(Color.WHITE)
        holder.title.setTextColor(Color.WHITE)

        // Set an OnClickListener to handle item clicks
        holder.itemView.setOnClickListener {
            onItemClicked(item)
        }
    }


    override fun getItemCount() = menuItems.size
}
