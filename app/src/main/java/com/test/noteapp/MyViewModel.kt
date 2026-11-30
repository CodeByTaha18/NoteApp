package com.test.noteapp

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyViewModel : ViewModel() {

    private val _value = MutableLiveData<String>()

    val value: MutableLiveData<String>
        get() = _value

    private val _selectedDate = MutableLiveData<String>()

    val selectedDate: MutableLiveData<String>
        get() = _selectedDate

    private val _notes = MutableLiveData<List<Note>>(emptyList())

    val notes: MutableLiveData<List<Note>>
        get() = _notes

    init {
        _value.value = "default"

        _selectedDate.value = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).format(Date())
    }

    fun addNote(date: String, text: String) {

        val currentNotes = _notes.value.orEmpty()

        val newNote = Note(date, text)

        _notes.value = currentNotes + newNote
    }
}