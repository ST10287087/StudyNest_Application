package student.projects.studynest

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.lifecycle.MutableLiveData
import java.util.concurrent.TimeUnit
import kotlin.text.compareTo


class TimerService : Service() {

    // The CountDownTimer instance used for the countdown logic.
    private var countDownTimer: CountDownTimer? = null
    // The Ringtone instance for playing the alarm when the timer finishes.
    private var ringtone: Ringtone? = null
    // Stores the total duration of the current session in milliseconds. Defaults to 25 minutes.
    private var currentSessionDuration = TimeUnit.MINUTES.toMillis(25)


    companion object {
        // LiveData holding the remaining time in milliseconds. Observers can use this to update the UI.
        val timeLeftInMillis = MutableLiveData<Long>()
        // LiveData indicating whether the timer is currently running.
        val isTimerRunning = MutableLiveData<Boolean>()
        // Starts or pauses the timer.
        const val ACTION_START_OR_PAUSE = "ACTION_START_OR_PAUSE"
        // Stops the timer and removes the notification
        const val ACTION_STOP = "ACTION_STOP"
        // Stops the alarm sound after the timer has finished.
        const val ACTION_STOP_ALARM = "ACTION_STOP_ALARM"
        // Sets a new duration for the timer.
        const val ACTION_SET_TIME = "ACTION_SET_TIME"

        // Key for the extra data in the intent for setting the timer duration.
        const val EXTRA_TIMER_DURATION = "EXTRA_TIMER_DURATION"

        // Notification ID for the ongoing timer progress.
        const val NOTIFICATION_ID_TIMER = 1
        // Notification ID for the alarm when the timer finishes.
        const val NOTIFICATION_ID_ALARM = 2
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SET_TIME -> {
                val duration = intent.getLongExtra(EXTRA_TIMER_DURATION, currentSessionDuration)
                if (isTimerRunning.value != true) {
                    currentSessionDuration = duration
                    timeLeftInMillis.postValue(currentSessionDuration)
                }
            }
            ACTION_START_OR_PAUSE -> {
                if (isTimerRunning.value == true) {
                    pauseTimer()
                } else {
                    startTimer()
                }
            }
            ACTION_STOP -> {
                stopTimerAndAlarm()
            }
            ACTION_STOP_ALARM -> {
                stopAlarm()
            }
        }
        return START_STICKY
    }


    private fun startTimer() {
        isTimerRunning.postValue(true)
        val startTime = timeLeftInMillis.value ?: currentSessionDuration

        countDownTimer = object : CountDownTimer(startTime, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis.postValue(millisUntilFinished)
                startForeground(NOTIFICATION_ID_TIMER, createProgressNotification(millisUntilFinished))
            }

            override fun onFinish() {
                pauseTimer()
                timeLeftInMillis.postValue(currentSessionDuration)
                playAlarm()
                showAlarmNotification()
            }
        }.start()
    }


    private fun pauseTimer() {
        countDownTimer?.cancel()
        isTimerRunning.postValue(false)
    }


    private fun stopTimerAndAlarm() {
        pauseTimer()
        timeLeftInMillis.postValue(currentSessionDuration)
        stopAlarm()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
    }


    private fun playAlarm() {
        try {
            val notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ringtone = RingtoneManager.getRingtone(applicationContext, notificationUri)
            // Check if the device is running Android Pie (API 28) or higher
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone?.isLooping = true
            }
            ringtone?.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun stopAlarm() {
        ringtone?.stop()
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(NOTIFICATION_ID_ALARM)
    }


    private fun showAlarmNotification() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel(notificationManager, "alarm_channel", "Timer Alarms", NotificationManager.IMPORTANCE_HIGH)

        val stopIntent = Intent(this, TimerService::class.java).apply {
            action = ACTION_STOP_ALARM
        }
        val stopPendingIntent = PendingIntent.getService(this, 0, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val alarmNotification = NotificationCompat.Builder(this, "alarm_channel")
            .setContentTitle("Pomodoro Finished!")
            .setContentText("Time for a break.")
            .setSmallIcon(R.drawable.ic_pomodoro)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .addAction(R.drawable.ic_stop, "Stop", stopPendingIntent)
            .build()

        notificationManager.notify(NOTIFICATION_ID_ALARM, alarmNotification)
    }


    private fun createProgressNotification(timeLeft: Long): android.app.Notification {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel(notificationManager, "timer_channel", "Timer Progress", NotificationManager.IMPORTANCE_LOW)

        val minutes = TimeUnit.MILLISECONDS.toMinutes(timeLeft)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(timeLeft) - TimeUnit.MINUTES.toSeconds(minutes)
        val timeString = String.format("%02d:%02d", minutes, seconds)

        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, "timer_channel")
            .setContentTitle("StudyNest Timer")
            .setContentText("Time remaining: $timeString")
            .setSmallIcon(R.drawable.ic_pomodoro)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }


    private fun createNotificationChannel(manager: NotificationManager, id: String, name: String, importance: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(id, name, importance)
            manager.createNotificationChannel(channel)
        }
    }


    override fun onBind(intent: Intent?): IBinder? = null


    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
        ringtone?.stop()
    }
}