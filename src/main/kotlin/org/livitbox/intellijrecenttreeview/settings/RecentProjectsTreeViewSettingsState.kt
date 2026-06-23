package org.livitbox.intellijrecenttreeview.settings

import com.intellij.openapi.components.*

@Service(Service.Level.APP)
@State(
    name = "RecentProjectsTreeViewSettingsState",
    storages = [Storage("RecentProjectsTreeViewSettings.xml")]
)
class RecentProjectsTreeViewSettingsState : PersistentStateComponent<RecentProjectsTreeViewSettingsState> {

    var filterRemovedProjects: Boolean = true
    var sortTreeBranches: Boolean = false
    var hideWindowsDriveLetter: Boolean = true

    override fun getState(): RecentProjectsTreeViewSettingsState = this

    override fun loadState(state: RecentProjectsTreeViewSettingsState) {
        this.filterRemovedProjects = state.filterRemovedProjects
        this.sortTreeBranches = state.sortTreeBranches
        this.hideWindowsDriveLetter = state.hideWindowsDriveLetter
    }

    companion object {
        val instance: RecentProjectsTreeViewSettingsState
            get() = service()
    }
}
