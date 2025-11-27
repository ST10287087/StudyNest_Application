@file:Suppress("DEPRECATION")

package student.projects.studynest

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import student.projects.studynest.databinding.FragmentSettingsBinding
import com.google.android.material.card.MaterialCardView
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

@Suppress("DEPRECATION")
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var settingsManager: SettingsManager
    private var selectedNotificationOption: TimerNotification? = null
    private lateinit var themeCards: Map<AppTheme, MaterialCardView>
    private lateinit var auth: FirebaseAuth

    override fun onAttach(context: Context) {
        super.onAttach(context)
        // Initialize the SettingsManager as soon as the fragment is attached to the activity context
        settingsManager = SettingsManager(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        auth = FirebaseAuth.getInstance()
        setupToolbar()

        binding.btnEditProfile.setOnClickListener {
            Toast.makeText(context, "Edit Profile Clicked", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            signOut()
        }

        initializeThemeCards()
        setupNotificationSpinner()
        loadCurrentSettings()
        setupColorPaletteGrid()
        setupSaveButton()
        applyThemeColors()

        displayUserData()
    }

    // Applies the currently loaded theme colors to the fragment's UI elements
    private fun applyThemeColors() {
        val currentTheme = settingsManager.loadTheme()
        val palette = currentTheme.palette
        val context = requireContext()

        // Apply color to the toolbar
        settingsManager.applyColorToView(context, binding.toolbar, palette.primaryColorRes)

        // Apply color to the save button
        settingsManager.applyColorToView(context, binding.btnSaveSettings, palette.primaryColorRes)
    }

    private fun setupToolbar() {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            // Navigate back to the previous screen
            findNavController().popBackStack()
        }
    }

    private fun setupNotificationSpinner() {
        // Get the list of labels from the TimerNotification enum
        val options = TimerNotification.entries.map { it.label }.toTypedArray()

        // Create an adapter to display the options in the Spinner
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, options)
        binding.spinnerNotificationOption.adapter = adapter

        // Listen for when the user selects an item
        binding.spinnerNotificationOption.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Store the selected TimerNotification enum value
                selectedNotificationOption = TimerNotification.entries[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }

    private fun initializeThemeCards() {
        themeCards = mapOf(
            AppTheme.PURPLE to binding.cardThemePurple,
            AppTheme.BLUE to binding.cardThemeBlue,
            AppTheme.GREEN to binding.cardThemeGreen,
            AppTheme.RED to binding.cardThemeRed,
            AppTheme.ORANGE to binding.cardThemeOrange
        )
    }

    private fun displayUserData() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            binding.tvName.text = currentUser.displayName?.takeIf { it.isNotEmpty() } ?: currentUser.email
            binding.tvEmail.text = currentUser.email ?: "Not provided"
            binding.tvPhone.text = currentUser.phoneNumber?.takeIf { it.isNotEmpty() } ?: "Not provided"
        } else {
            binding.tvName.text = "User not found"
            binding.tvEmail.text = ""
            binding.tvPhone.text = ""
        }
    }

    private fun signOut() {
        auth.signOut()

        // Also sign out from Google
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        val googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)
        googleSignInClient.signOut().addOnCompleteListener {
            val intent = Intent(activity, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }

    private fun loadCurrentSettings() {
        // Load and select the saved Color Theme
        val currentTheme = settingsManager.loadTheme()
        // This function will visually mark the correct card as selected
        updateThemeSelectionUI(currentTheme)

        // Load and select the saved Notification Option
        val currentNotification = settingsManager.loadTimerNotification()
        val spinnerIndex = TimerNotification.entries.indexOf(currentNotification)
        if (spinnerIndex >= 0) {
            binding.spinnerNotificationOption.setSelection(spinnerIndex)
        }
        selectedNotificationOption = currentNotification
    }

    private fun updateThemeSelectionUI(selectedTheme: AppTheme) {
        // This is the thickness of the border when selected (in pixels)
        val selectedStrokeWidth = 8

        themeCards.forEach { (theme, card) ->
            if (theme == selectedTheme) {
                card.strokeWidth = selectedStrokeWidth
            } else {
                card.strokeWidth = 0
            }
        }
    }

    private fun setupColorPaletteGrid() {
        // Set an OnClickListener for each card
        themeCards.forEach { (theme, card) ->
            card.setOnClickListener {
                // 1. Save the new theme
                settingsManager.saveTheme(theme)

                // 2. Update the UI to show the new selection
                updateThemeSelectionUI(theme)

                // 3. Immediately apply the new theme to the current screen
                applyThemeColors()
            }
        }
    }

    private fun setupSaveButton() {
        binding.btnSaveSettings.setOnClickListener {
            selectedNotificationOption?.let {
                // Save the final selected notification setting
                settingsManager.saveTimerNotification(it)
                Toast.makeText(requireContext(), "Settings Saved!", Toast.LENGTH_SHORT).show()
                // Navigate back to the menu
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
