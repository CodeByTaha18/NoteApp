package com.test.noteapp

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class NoteStorage(context: Context) {

    private val preferences = context.getSharedPreferences(
        "NoteAppPreferences",
        Context.MODE_PRIVATE
    )

    fun saveNotes(notes: List<Note>) {

        val jsonArray = JSONArray()

        for (note in notes) {

            val jsonObject = JSONObject()

            jsonObject.put("id", note.id)
            jsonObject.put("date", note.date)
            jsonObject.put("text", note.text)

            jsonArray.put(jsonObject)
        }

        preferences.edit()
            .putString("saved_notes", jsonArray.toString())
            .apply()
    }

    fun loadNotes(): List<Note> {

        val notes = mutableListOf<Note>()

        val savedNotes = preferences.getString(
            "saved_notes", "[]"
        ) ?: "[]"

        val jsonArray = JSONArray(savedNotes)

        var needsMigration = false

        for (i in 0 until jsonArray.length()) {

            val jsonObject = jsonArray.getJSONObject(i)

            val date = jsonObject.getString("date")
            val text = jsonObject.getString("text")

            var id = jsonObject.optString("id")

            if (id.isBlank()) {
                id = UUID.randomUUID().toString()
                needsMigration = true
            }

            notes.add(Note(date, text, id))
        }

        if (needsMigration) {
            saveNotes(notes)
        }

        return notes
    }
}