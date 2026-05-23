package com.example.study

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory
import java.awt.BorderLayout
import java.awt.GridLayout
import javax.swing.*

class StudyToolWindowFactory : ToolWindowFactory {

    override fun createToolWindowContent(
        project: Project,
        toolWindow: ToolWindow
    ) {

        val service =
            project.getService(StudyTrackerService::class.java)

        val panel = JPanel(BorderLayout())

        // верхняя панель с goal
        val topPanel = JPanel()

        val goalField =
            JTextField(service.getDailyGoal().toString(), 5)

        val saveButton = JButton("Save Goal")

        topPanel.add(JLabel("Daily Goal (min):"))
        topPanel.add(goalField)
        topPanel.add(saveButton)

        // основная статистика
        val statsArea = JTextArea()
        statsArea.isEditable = false

        fun refreshStats() {
            statsArea.text =
                """
Study Dashboard

Today: ${service.getTodayMinutes()} / ${service.getDailyGoal()} min

🔥 Streak: ${service.getStreak()} days

📈 Last 7 days:
${service.getHistory()}

💡 ${service.getMotivationQuote()}
                """.trimIndent()
        }

        refreshStats()

        saveButton.addActionListener {

            val goal =
                goalField.text.toIntOrNull()

            if (goal != null && goal > 0) {

                service.setDailyGoal(goal)

                JOptionPane.showMessageDialog(
                    panel,
                    "Daily goal saved: $goal min"
                )

                refreshStats()
            } else {

                JOptionPane.showMessageDialog(
                    panel,
                    "Enter a valid number"
                )
            }
        }

        panel.add(topPanel, BorderLayout.NORTH)
        panel.add(JScrollPane(statsArea), BorderLayout.CENTER)

        val content =
            ContentFactory.getInstance()
                .createContent(panel, "", false)

        toolWindow.contentManager.addContent(content)
    }
}