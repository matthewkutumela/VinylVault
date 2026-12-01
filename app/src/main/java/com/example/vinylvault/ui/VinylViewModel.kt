package com.example.vinylvault.ui

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.vinylvault.data.AppDatabase
import com.example.vinylvault.data.Category
import com.example.vinylvault.data.CategoryWithCount
import com.example.vinylvault.data.CloudSync
import com.example.vinylvault.data.VinylRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class VinylViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val photosDir = File(app.filesDir, "photos")
    private val prefs =
        app.getSharedPreferences("vinylvault_achievements", Context.MODE_PRIVATE)

    val categories = db.categoryDao().getAllWithCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val records = db.recordDao().getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Achievements the user has unlocked (saved on the phone)
    private val _unlocked = MutableStateFlow<Set<String>>(
        prefs.getStringSet("unlocked", emptySet())?.toSet() ?: emptySet()
    )
    val unlocked: StateFlow<Set<String>> = _unlocked

    // Achievements just earned, waiting to be shown in a congratulation message
    private val _celebration = MutableStateFlow<List<Achievement>>(emptyList())
    val celebration: StateFlow<List<Achievement>> = _celebration

    // Message about the online sync (for example "You are offline")
    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage

    // While true, new achievements are unlocked quietly (no pop-up).
    // This is the case while the app loads data from the cloud.
    private var silent = true

    init {
        viewModelScope.launch {
            combine(
                db.recordDao().getAll(),
                db.categoryDao().getAllWithCount()
            ) { recordList, categoryList ->
                earnedIds(
                    recordCount = recordList.size,
                    anyGoalComplete = categoryList.any { it.owned >= it.goal }
                )
            }.collect { earned ->
                val newOnes = earned - _unlocked.value
                if (newOnes.isNotEmpty()) {
                    saveUnlocked(_unlocked.value + newOnes)
                    if (!silent) {
                        _celebration.value = ALL_ACHIEVEMENTS.filter { it.id in newOnes }
                    }
                }
            }
        }
    }

    private fun saveUnlocked(all: Set<String>) {
        prefs.edit().putStringSet("unlocked", all).apply()
        _unlocked.value = all
    }

    fun dismissCelebration() {
        _celebration.value = emptyList()
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    // Loads the collection from the cloud (runs after login and when the app opens)
    fun syncFromCloud() {
        viewModelScope.launch {
            silent = true
            val message = CloudSync.syncFromCloud(db, photosDir)

            // Catch up achievements quietly from whatever is on the phone now
            val recordList = db.recordDao().getAllOnce()
            val categoryList = db.categoryDao().getAllOnce()
            val goalDone = categoryList.any { c ->
                recordList.count { it.categoryId == c.id } >= c.goal
            }
            saveUnlocked(_unlocked.value + earnedIds(recordList.size, goalDone))

            silent = false
            _syncMessage.value = message
        }
    }

    // Empties the phone's copy, then calls onDone (used when logging out)
    fun clearLocalData(onDone: () -> Unit) {
        viewModelScope.launch {
            silent = true
            CloudSync.clearLocal(db, photosDir)
            saveUnlocked(emptySet())
            onDone()
        }
    }

    // onResult gets null on success, or an error message
    fun addCategory(name: String, goal: Int, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val id = db.categoryDao().insert(Category(name = name, goal = goal))
                CloudSync.saveCategory(Category(id = id.toInt(), name = name, goal = goal))
                onResult(null)
            } catch (e: SQLiteConstraintException) {
                onResult("A category with that name already exists.")
            }
        }
    }

    fun updateCategory(id: Int, name: String, goal: Int, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val category = Category(id = id, name = name, goal = goal)
                db.categoryDao().update(category)
                CloudSync.saveCategory(category)
                onResult(null)
            } catch (e: SQLiteConstraintException) {
                onResult("A category with that name already exists.")
            }
        }
    }

    fun deleteCategory(c: CategoryWithCount, onResult: (String?) -> Unit) {
        if (c.owned > 0) {
            onResult("This category still has records. Move or delete them first.")
            return
        }
        viewModelScope.launch {
            db.categoryDao().delete(Category(id = c.id, name = c.name, goal = c.goal))
            CloudSync.deleteCategory(c.id)
            onResult(null)
        }
    }

    fun addRecord(record: VinylRecord, onDone: () -> Unit) {
        viewModelScope.launch {
            val id = db.recordDao().insert(record)
            val saved = record.copy(id = id.toInt())
            CloudSync.saveRecord(saved)
            saved.photoPath?.let { CloudSync.savePhoto(saved.id, it) }
            onDone()
        }
    }

    fun updateRecord(record: VinylRecord, onDone: () -> Unit) {
        viewModelScope.launch {
            val oldPath = records.value.firstOrNull { it.id == record.id }?.photoPath
            val newPath = record.photoPath

            db.recordDao().update(record)
            CloudSync.saveRecord(record)

            // The photo was added, replaced or removed
            if (newPath != oldPath) {
                if (newPath != null) CloudSync.savePhoto(record.id, newPath)
                else CloudSync.deletePhoto(record.id)
                oldPath?.let { File(it).delete() }
            }
            onDone()
        }
    }

    fun deleteRecord(record: VinylRecord, onDone: () -> Unit) {
        viewModelScope.launch {
            db.recordDao().delete(record)
            CloudSync.deleteRecord(record.id)
            record.photoPath?.let { File(it).delete() }
            onDone()
        }
    }
}