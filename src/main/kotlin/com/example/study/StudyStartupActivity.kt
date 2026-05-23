package com.example.study

import com.intellij.notification.Notification
import com.intellij.notification.NotificationType
import com.intellij.notification.Notifications
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.StartupActivity
import java.util.Timer
import java.util.TimerTask

class StudyStartupActivity : StartupActivity {

    override fun runActivity(project: Project) {

        val service =
            project.getService(StudyTrackerService::class.java)

        Timer(true).scheduleAtFixedRate(object : TimerTask() {

            override fun run() {

                service.addMinute()

                val minutes = service.getTodayMinutes()
                val streak = service.getStreak()
                val goal = service.getDailyGoal()
                val history = service.getHistory()
                val quote = service.getMotivationQuote()

                Notifications.Bus.notify(
                    Notification(
                        "Study Timer",
                        "Study Progress",
                        """
Today: $minutes / $goal min
🔥 Streak: $streak days

📈 Last 7 days:
$history

💡 $quote
                        """.trimIndent(),
                        NotificationType.INFORMATION
                    ),
                    project
                )

                // achievement
                if (service.isGoalCompleted()
                    && !service.wasGoalNotificationShown()
                ) {

                    Notifications.Bus.notify(
                        Notification(
                            "Study Timer",
                            "🏆 Achievement unlocked!",
                            "Daily goal completed!",
                            NotificationType.INFORMATION
                        ),
                        project
                    )

                    service.setGoalNotificationShown()
                }
            }

        }, 10_000, 60_000)
    }
}