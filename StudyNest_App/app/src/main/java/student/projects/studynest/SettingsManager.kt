package student.projects.studynest

import android.content.Context
import android.view.View
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.appbar.MaterialToolbar
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import android.content.res.ColorStateList

// Data class to represent a color palette
data class ColorPalette(
    val primaryColorRes: Int, // Main theme color, for toolbars etc.
    val primaryVariantColorRes: Int, // A darker shade of the primary color, for status bar etc.
    val background: Int, // Background color for screens
    val buttonTextColor: Int, // Text color for buttons
    val bottomNavColor: Int // Background color for the bottom navigation bar

)


// Enum to define the available application themes
enum class AppTheme(val palette: ColorPalette) {
    PURPLE(
        ColorPalette(
            primaryColorRes = R.color.purple_500,
            primaryVariantColorRes = R.color.purple_700,
            background = R.color.white,
            buttonTextColor = R.color.white,
            bottomNavColor = R.color.purple_500
        )
    ),
    BLUE(
        ColorPalette(
            primaryColorRes = R.color.blue_500,
            primaryVariantColorRes = R.color.blue_700,
            background = R.color.white,
            buttonTextColor = R.color.white,
            bottomNavColor = R.color.blue_500
        )
    ),
    GREEN(
        ColorPalette(
            primaryColorRes = R.color.green_500,
            primaryVariantColorRes = R.color.green_700,
            background = R.color.white,
            buttonTextColor = R.color.white,
            bottomNavColor = R.color.green_500
        )
    ),
    RED(
        ColorPalette(
            primaryColorRes = R.color.red_theme_500,
            primaryVariantColorRes = R.color.red_theme_700,
            background = R.color.white,
            buttonTextColor = R.color.white,
            bottomNavColor = R.color.red_theme_500
        )
    ),
    ORANGE(
        ColorPalette(
            primaryColorRes = R.color.orange_500,
            primaryVariantColorRes = R.color.orange_700,
            background = R.color.white,
            buttonTextColor = R.color.white,
            bottomNavColor = R.color.orange_500
        )
    )
}

// Enum for the timer notification options
enum class TimerNotification(val label: String) {
    NONE("Nothing"),
    VIBRATE("Vibrate Only"),
    SOUND("Sound Only"),
    VIBRATE_AND_SOUND("Vibrate and Sound")
}

class SettingsManager(context: Context) {

    private val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "StudyNestSettings"
        private const val KEY_THEME = "current_theme"
        private const val KEY_NOTIFICATION = "timer_notification"
    }

    // Theme Management

    fun saveTheme(theme: AppTheme) {
        sharedPreferences.edit().putString(KEY_THEME, theme.name).apply()
    }

    fun loadTheme(): AppTheme {
        val themeName = sharedPreferences.getString(KEY_THEME, AppTheme.PURPLE.name)
        return try {
            AppTheme.valueOf(themeName ?: AppTheme.PURPLE.name)
        } catch (e: IllegalArgumentException) {
            AppTheme.PURPLE
        }
    }

    fun applyColorToView(context: Context, view: View, colorResId: Int) {
        val color = ContextCompat.getColor(context, colorResId)
        when (view) {
            is MaterialButton -> view.backgroundTintList = ColorStateList.valueOf(color)
            is MaterialToolbar -> view.setBackgroundColor(color)
            is LinearLayout -> view.setBackgroundColor(color)
            is RelativeLayout -> view.setBackgroundColor(color)
            is FrameLayout -> view.setBackgroundColor(color)
            is ConstraintLayout -> view.setBackgroundColor(color)
        }
    }

    // Notification Management

    fun saveTimerNotification(option: TimerNotification) {
        sharedPreferences.edit().putString(KEY_NOTIFICATION, option.name).apply()
    }

    fun loadTimerNotification(): TimerNotification {
        val notificationName = sharedPreferences.getString(KEY_NOTIFICATION, TimerNotification.VIBRATE_AND_SOUND.name)
        return try {
            TimerNotification.valueOf(notificationName ?: TimerNotification.VIBRATE_AND_SOUND.name)
        } catch (e: IllegalArgumentException) {
            TimerNotification.VIBRATE_AND_SOUND
        }
    }
}
