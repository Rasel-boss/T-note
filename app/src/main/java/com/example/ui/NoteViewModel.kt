package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Note
import com.example.data.NoteRepository
import java.util.Locale
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTag = MutableStateFlow("All")
    val selectedTag: StateFlow<String> = _selectedTag.asStateFlow()

    private var recentlyDeletedNote: Note? = null

    val filteredNotes: StateFlow<List<Note>> = combine(
        repository.allNotes,
        _searchQuery,
        _selectedTag
    ) { notes, query, tag ->
        notes.filter { note ->
            val matchesSearch = note.title.contains(query, ignoreCase = true) ||
                    note.content.contains(query, ignoreCase = true) ||
                    note.tags.contains(query, ignoreCase = true)
            
            val matchesTag = if (tag == "All") {
                true
            } else {
                note.tagList.any { it.equals(tag, ignoreCase = true) }
            }
            
            matchesSearch && matchesTag
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val availableTags: StateFlow<List<String>> = repository.allNotes
        .map { notes ->
            val list = notes.flatMap { it.tagList }
                .map { it.lowercase().replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase(Locale.getDefault()) else char.toString() } } // Standardize casing
                .distinct()
                .sorted()
            listOf("All") + list
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf("All")
        )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTag(tag: String) {
        _selectedTag.value = tag
    }

    fun saveNote(
        id: Int = 0,
        title: String,
        content: String,
        colorIndex: Int,
        isPinned: Boolean,
        tagsString: String
    ) {
        viewModelScope.launch {
            val sanitizedTags = tagsString.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(",") { it.lowercase().replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase(Locale.getDefault()) else char.toString() } }

            val note = Note(
                id = id,
                title = title.trim(),
                content = content.trim(),
                createdAt = if (id == 0) System.currentTimeMillis() else {
                    // Fetch existing note timestamp to avoid resetting creation date
                    val existing = repository.getNoteById(id)
                    existing?.createdAt ?: System.currentTimeMillis()
                },
                colorIndex = colorIndex,
                isPinned = isPinned,
                tags = sanitizedTags
            )
            repository.insertNote(note)
        }
    }

    fun deleteNote(note: Note, onDeleted: () -> Unit) {
        viewModelScope.launch {
            recentlyDeletedNote = note
            repository.deleteNote(note)
            onDeleted()
        }
    }

    fun undoDelete() {
        val deleted = recentlyDeletedNote ?: return
        viewModelScope.launch {
            repository.insertNote(deleted)
            recentlyDeletedNote = null
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.insertNote(note.copy(isPinned = !note.isPinned))
        }
    }

    class Factory(private val repository: NoteRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NoteViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return NoteViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
