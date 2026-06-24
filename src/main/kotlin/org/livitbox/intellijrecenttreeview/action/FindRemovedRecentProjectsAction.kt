package org.livitbox.intellijrecenttreeview.action

import com.intellij.ide.RecentProjectsManager
import com.intellij.notification.Notification
import com.intellij.notification.NotificationAction
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.command.CommandProcessor
import com.intellij.openapi.command.undo.UndoManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import org.livitbox.intellijrecenttreeview.utils.getListOfRecentProjectsPaths
import org.livitbox.intellijrecenttreeview.utils.isRecentProjectRemoved
import org.livitbox.intellijrecenttreeview.utils.showNotification
import java.nio.file.Path

class FindRemovedRecentProjectsAction(val project: Project) : AnAction("Find Removed Recent Projects") {

    override fun actionPerformed(e: AnActionEvent) {
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Searching for removed recent projects", true) {
            override fun run(indicator: ProgressIndicator) {
                var removedProjectsCounter = 0
                val removedProjectsPaths = mutableSetOf<String>()

                indicator.isIndeterminate = true
                indicator.text = "Fetching recent projects..."
                val recentProjectsPaths: List<Path> = getListOfRecentProjectsPaths(e.project)

                indicator.isIndeterminate = false
                for ((i, path) in recentProjectsPaths.withIndex()) {
                    indicator.fraction = i.toDouble() / recentProjectsPaths.size
                    indicator.text = path.toString()
                    if (isRecentProjectRemoved(path)) {
                        removedProjectsCounter++
                        removedProjectsPaths.add(path.toString())
                    }
                }
                indicator.fraction = 1.0

                val message =
                    if (removedProjectsCounter == 0) {
                        "No removed recent projects found."
                    } else {
                        """$removedProjectsCounter removed recent projects found.<br> Projects paths:
${removedProjectsPaths.joinToString("<br>") { it }}"""
                    }
                showNotification(project, message, createRemoveRecentProjectsNotificationAction(removedProjectsPaths))
            }
        })
    }

    fun createRemoveRecentProjectsNotificationAction(removedProjectsPaths: Set<String>): NotificationAction? {
        if (removedProjectsPaths.isEmpty()) {
            return null
        }

        return object : NotificationAction("Clear removed recent projects") {
            override fun actionPerformed(e: AnActionEvent, notification: Notification) {
                CommandProcessor.getInstance().executeCommand(project, {
                    val recentProjectsManager = RecentProjectsManager.getInstance()
                    for (path in removedProjectsPaths) {
                        recentProjectsManager.removePath(path)
                    }
                }, "Clear Removed Recent Projects", null)
                notification.expire()
                showNotification(
                    project,
                    "${removedProjectsPaths.size} removed recent projects successfully cleared.",
                    createUndoAction()
                )
            }
        }
    }

    fun createUndoAction(): NotificationAction? {
        val manager = UndoManager.getInstance(project)
        if (!manager.isUndoAvailable(null)) {
            return null
        }

        return object : NotificationAction("Undo") {
            override fun actionPerformed(e: AnActionEvent, notification: Notification) {
                manager.undo(null)
                notification.expire()
            }
        }
    }
}
