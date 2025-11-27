package student.projects.studynest

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import student.projects.studynest.databinding.FragmentMenuBinding
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView


class MenuFragment : Fragment() {

    // View binding instance for this fragment's layout.
    private var _binding: FragmentMenuBinding? = null
    // This property is only valid between onCreateView and onDestroyView.
    private val binding get() = _binding!!

    // Manages app settings, particularly for theme loading and application.
    private lateinit var settingsManager: SettingsManager
    // Adapter for the RecyclerView that displays the menu items.
    private lateinit var menuAdapter: MenuAdapter


    override fun onAttach(context: Context) {
        super.onAttach(context)
        settingsManager = SettingsManager(context)
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbarMenu()
        setupMenuItems()
    }


    override fun onResume() {
        super.onResume()
        if (::menuAdapter.isInitialized) {
            setupMenuItems()
        }
        applyToolbarTheme()
    }


    private fun setupToolbarMenu() {
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_main, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_notifications -> {
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }


    private fun applyToolbarTheme() {
        val palette = settingsManager.loadTheme().palette
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        settingsManager.applyColorToView(requireContext(), binding.toolbar, palette.primaryColorRes)
    }


    private fun setupMenuItems() {
        val menuItems = listOf(
            MenuItem("POMODORO", R.drawable.ic_pomodoro),
            MenuItem("STUDY PLANNER", R.drawable.ic_study_planner),
            MenuItem("ANALYTICS", R.drawable.ic_analytics),
            MenuItem("SETTINGS", R.drawable.ic_settings),
            MenuItem("NOTES", R.drawable.ic_notes),
        )
        val bottomNavView = (activity as? MainActivity)?.findViewById<BottomNavigationView>(R.id.bottom_navigation_view)

        val theme = settingsManager.loadTheme().palette

        bottomNavView?.setBackgroundColor(
            ContextCompat.getColor(requireContext(), theme.bottomNavColor)
        )


        menuAdapter = MenuAdapter(menuItems, settingsManager) { menuItem ->
            when (menuItem.title) {
                "NOTES" -> bottomNavView?.selectedItemId = R.id.viewNotesFragment
                "STUDY PLANNER" -> bottomNavView?.selectedItemId = R.id.calenderFragment
                "POMODORO" -> bottomNavView?.selectedItemId = R.id.pomodoroFragment
                "SETTINGS" -> bottomNavView?.selectedItemId = R.id.settingsFragment
                "ANALYTICS" -> {
                    if (findNavController().currentDestination?.id == R.id.menuFragment) {
                        findNavController().navigate(R.id.action_menuFragment_to_analyticsFragment)
                    }
                }
                else -> {  }
            }
        }

        binding.menuRecyclerView.layoutManager = GridLayoutManager(context, 2)
        binding.menuRecyclerView.adapter = menuAdapter
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
