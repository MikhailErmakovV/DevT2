package com.example.study

import com.intellij.ide.util.PropertiesComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import java.time.LocalDate

@Service(Service.Level.PROJECT)
class StudyTrackerService(private val project: Project) {

    private val props = PropertiesComponent.getInstance(project)

    private val motivationQuotes = listOf(
        "Small progress is still progress 🚀",
        "Consistency beats intensity 🔥",
        "One more hour makes a difference 💻",
        "Keep coding, future you will thank you 👨‍💻",
        "Practice every day, mastery will follow 🎯",
        "Discipline > Motivation 📈",
        "Tiny steps every day win the race 🏁"
    )

    // +1 минута
    fun addMinute() {
        val today = LocalDate.now().toString()
        val key = "study.time.$today"

        val current = props.getInt(key, 0)
        props.setValue(key, (current + 1).toString())
    }

    // минуты сегодня
    fun getTodayMinutes(): Int {
        val today = LocalDate.now().toString()
        return props.getInt("study.time.$today", 0)
    }

    // streak
    fun getStreak(): Int {
        var streak = 0
        var date = LocalDate.now()

        while (true) {

            val key = "study.time.$date"
            val minutes = props.getInt(key, 0)

            if (minutes > 0) {
                streak++
                date = date.minusDays(1)
            } else {
                break
            }
        }

        return streak
    }

    // daily goal
    fun getDailyGoal(): Int {
        return props.getInt("daily.goal", 120)
    }

    fun setDailyGoal(minutes: Int) {
        props.setValue("daily.goal", minutes, 120)
    }

    fun isGoalCompleted(): Boolean {
        return getTodayMinutes() >= getDailyGoal()
    }

    fun wasGoalNotificationShown(): Boolean {
        val today = LocalDate.now().toString()
        return props.getBoolean("goal.notified.$today", false)
    }

    fun setGoalNotificationShown() {
        val today = LocalDate.now().toString()
        props.setValue("goal.notified.$today", true)
    }

    // история последних 7 дней
    fun getHistory(): String {

        val builder = StringBuilder()

        for (i in 0..6) {

            val date = LocalDate.now().minusDays(i.toLong())
            val key = "study.time.$date"

            val minutes = props.getInt(key, 0)

            builder.append("$date → $minutes min\n")
        }

        return builder.toString()
    }

    // случайная мотивационная фраза
    fun getMotivationQuote(): String {
        return motivationQuotes.random()
    }
}