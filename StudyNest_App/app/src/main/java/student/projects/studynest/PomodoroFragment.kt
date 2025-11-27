package student.projects.studynest

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import student.projects.studynest.databinding.FragmentPomodoroBinding
import java.util.concurrent.TimeUnit


class PomodoroFragment : Fragment() {

    // View binding instance for this fragment.
    private var _binding: FragmentPomodoroBinding? = null
    // This property is only valid between onCreateView and onDestroyView.
    private val binding get() = _binding!!
    // Manages user settings, particularly for applying themes.
    private lateinit var settingsManager: SettingsManager


    private var currentDurationInMillis = TimeUnit.MINUTES.toMillis(25)

    // Activity result launcher for requesting notification permissions on Android 13+.
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            sendTimerCommand(TimerService.ACTION_START_OR_PAUSE)
        } else {
            Toast.makeText(context, "Notification permission denied.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        // Initialize the SettingsManager when the fragment is attached
        settingsManager = SettingsManager(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPomodoroBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupClickListeners()
        observeTimer()
        // Apply the saved theme colors here when the fragment loads
        applyTheme()

        val initialTime = TimerService.timeLeftInMillis.value ?: currentDurationInMillis
        updateUI(initialTime)
    }


    private fun applyTheme() {
        // Load the saved theme and apply colors to all relevant Pomodoro UI elements
        val palette = settingsManager.loadTheme().palette
        val context = requireContext()

        // Apply Primary Color to the progress indicator
        val primaryColor = ContextCompat.getColor(context, palette.primaryColorRes)
        binding.progressCircular.setIndicatorColor(primaryColor)

        // Apply color to the mode buttons
        settingsManager.applyColorToView(context, binding.btnPomodoro, palette.primaryColorRes)
        settingsManager.applyColorToView(context, binding.btnShortBreak, palette.primaryColorRes)
        settingsManager.applyColorToView(context, binding.btnLongBreak, palette.primaryColorRes)

        // Set the text color on the mode buttons to ensure readability
        binding.btnPomodoro.setTextColor(Color.WHITE)
        binding.btnShortBreak.setTextColor(Color.WHITE)
        binding.btnLongBreak.setTextColor(Color.WHITE)

        // Apply color to the main toolbar
        settingsManager.applyColorToView(context, binding.toolbar, palette.primaryColorRes)
    }


    private fun setupClickListeners() {
        binding.btnPlayPause.setOnClickListener {
            handlePlayPauseClick()
        }

        binding.btnStop.setOnClickListener {
            sendTimerCommand(TimerService.ACTION_STOP)
            updateUI(currentDurationInMillis)
        }

        binding.btnPomodoro.setOnClickListener {
            setNewDuration(25)
        }

        binding.btnShortBreak.setOnClickListener {
            setNewDuration(5)
        }

        binding.btnLongBreak.setOnClickListener {
            setNewDuration(30)
        }
    }


    private fun setNewDuration(minutes: Long) {
        if (TimerService.isTimerRunning.value == true) {
            Toast.makeText(context, "Stop the current timer before setting a new one.", Toast.LENGTH_SHORT).show()
            return
        }
        currentDurationInMillis = TimeUnit.MINUTES.toMillis(minutes)

        val intent = Intent(requireContext(), TimerService::class.java).apply {
            action = TimerService.ACTION_SET_TIME
            putExtra(TimerService.EXTRA_TIMER_DURATION, currentDurationInMillis)
        }
        requireContext().startService(intent)

        Toast.makeText(context, "Timer set to $minutes minutes.", Toast.LENGTH_SHORT).show()
    }


    private fun handlePlayPauseClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    sendTimerCommand(TimerService.ACTION_START_OR_PAUSE)
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            sendTimerCommand(TimerService.ACTION_START_OR_PAUSE)
        }
    }


    private fun sendTimerCommand(action: String) {
        val intent = Intent(requireContext(), TimerService::class.java).apply {
            this.action = action
        }
        requireContext().startService(intent)
    }


    private fun observeTimer() {
        TimerService.timeLeftInMillis.observe(viewLifecycleOwner) { timeLeft ->
            updateUI(timeLeft)
        }
        TimerService.isTimerRunning.observe(viewLifecycleOwner) { isRunning ->
            binding.btnPlayPause.setImageResource(
                if (isRunning) R.drawable.ic_pause else R.drawable.ic_play_arrow
            )
        }
    }


    private fun updateUI(timeLeft: Long) {
        val totalDuration = currentDurationInMillis

        val minutes = TimeUnit.MILLISECONDS.toMinutes(timeLeft)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(timeLeft) - TimeUnit.MINUTES.toSeconds(minutes)
        binding.tvCountdown.text = String.format("%02d:%02d", minutes, seconds)

        val progress = if (totalDuration > 0) (timeLeft * 100 / totalDuration).toInt() else 100
        binding.progressCircular.progress = progress
    }


    private fun setupToolbar() {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
