package com.test.noteapp

import java.util.UUID

data class Note(
    val date: String,
    val text: String,
    val id: String = UUID.randomUUID().toString()
)