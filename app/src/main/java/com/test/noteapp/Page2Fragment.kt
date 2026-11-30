package com.test.noteapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider

class Page2Fragment : Fragment() {

    lateinit var viewModel: MyViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        viewModel = activity?.run {
            ViewModelProvider(this)[MyViewModel::class.java]
        } ?: throw Exception("Invalid Activity")

        val v = inflater.inflate(
            R.layout.page2_fragment, container, false
        )

        val valueView = v.findViewById<TextView>(
            R.id.textView
        )

        val noteInput = v.findViewById<EditText>(
            R.id.noteInput
        )

        val clearButton = v.findViewById<Button>(
            R.id.clearButton
        )

        val saveButton = v.findViewById<Button>(
            R.id.saveButton
        )

        val valueObserver = Observer<String> { newValue ->
            valueView.text = "Selected date: $newValue"
        }

        viewModel.selectedDate.observe(
            viewLifecycleOwner,
            valueObserver
        )

        clearButton.setOnClickListener {

            if (noteInput.text.toString().isEmpty()) {

                Toast.makeText(
                    requireContext(),
                    "Please enter a note first",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                noteInput.text.clear()
                noteInput.error = null

                Toast.makeText(
                    requireContext(),
                    "Note cleared successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        saveButton.setOnClickListener {

            val noteText = noteInput.text.toString().trim()

            val selectedDate =
                viewModel.selectedDate.value.orEmpty()

            if (noteText.isEmpty()) {

                noteInput.error = "Please enter a note"

            } else if (selectedDate.isEmpty()) {

                Toast.makeText(
                    requireContext(),
                    "Please select a date",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                viewModel.addNote(selectedDate, noteText)

                Toast.makeText(
                    requireContext(),
                    "Note saved successfully",
                    Toast.LENGTH_SHORT
                ).show()

                noteInput.text.clear()
            }
        }

        return v
    }
}