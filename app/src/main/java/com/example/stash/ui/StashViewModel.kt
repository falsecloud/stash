package com.example.stash.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stash.StashApp
import com.example.stash.data.Save
import com.example.stash.data.Status
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** One ViewModel for the whole app. */
class StashViewModel(app: Application) : AndroidViewModel(app) {

    private val stash = app as StashApp
    private val repo = stash.repository

    val settings = stash.settings

    val saves = repo.saves()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val resurface = repo.resurface(3)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** null = All. */
    var filter by mutableStateOf<String?>(null)
        private set

    fun selectCategory(category: String?) {
        filter = category
    }

    fun open(save: Save) {
        if (save.status != Status.NEW) return
        viewModelScope.launch { repo.setStatus(save.id, Status.SEEN) }
    }

    fun markDone(save: Save) {
        viewModelScope.launch {
            repo.setStatus(save.id, if (save.status == Status.DONE) Status.NEW else Status.DONE)
        }
    }

    fun changeCategory(save: Save, category: String) {
        viewModelScope.launch { repo.setCategory(save.id, category) }
    }

    fun delete(save: Save) {
        viewModelScope.launch { repo.delete(save.id) }
    }
}
