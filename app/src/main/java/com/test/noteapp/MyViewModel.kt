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

    init {
        _value.value = "default"

        _selectedDate.value = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).format(Date())
    }
}