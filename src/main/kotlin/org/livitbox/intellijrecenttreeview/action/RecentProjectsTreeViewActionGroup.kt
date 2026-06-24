package org.livitbox.intellijrecenttreeview.action

import com.intellij.openapi.actionSystem.ActionGroup
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.Separator
import com.intellij.openapi.project.Project
import org.livitbox.intellijrecenttreeview.builder.TreeBuilder
import org.livitbox.intellijrecenttreeview.settings.RecentProjectsTreeViewSettingsState
import org.livitbox.intellijrecenttreeview.utils.getListOfRecentProjectsPaths
import org.livitbox.intellijrecenttreeview.utils.isRecentProjectRemoved

class RecentProjectsTreeViewActionGroup : ActionGroup("Recent Projects Tree", true) {

    override fun getChildren(e: AnActionEvent?): Array<AnAction> {
        try {
            val settings = RecentProjectsTreeViewSettingsState.instance
            val treeBuilder = TreeBuilder(settings)
            val currentProject: Project? = e?.project
            var recentProjectsPaths = getListOfRecentProjectsPaths(currentProject)
            if (settings.filterRemovedProjects) {
                recentProjectsPaths = recentProjectsPaths.filter { !isRecentProjectRemoved(it) }
            }
            val tree = treeBuilder.buildTree(recentProjectsPaths)
            if (currentProject != null) {
                if (tree.isNotEmpty()) {
                    tree.add(Separator.getInstance())
                }
                tree.add(FindRemovedRecentProjectsAction(currentProject))
            }
            return tree.toTypedArray()
        } catch (ex: Throwable) {
            return arrayOf(object : AnAction("Error: ${ex.javaClass.simpleName}: ${ex.message}") {
                override fun actionPerformed(e: AnActionEvent) {}
            })
        }
    }
}
