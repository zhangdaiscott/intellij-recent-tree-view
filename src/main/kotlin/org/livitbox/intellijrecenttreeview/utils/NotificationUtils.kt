package org.livitbox.intellijrecenttreeview.utils

import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationDisplayType
import com.intellij.notification.NotificationGroup
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project

private val NOTIFICATION_GROUP = NotificationGroup("RecentProjectsTreeNotifications", NotificationDisplayType.BALLOON, true)

fun showNotification(project: Project, message: String, action: NotificationAction? = null) {
    val notification = NOTIFICATION_GROUP.createNotification(message, NotificationType.INFORMATION)
    if (action != null) {
        notification.addAction(action)
    }
    notification.notify(project)
}
