package com.test.noteapp

import android.app.DatePickerDialog
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
class Page3Fragment : Fragment() {

    lateinit var viewModel: MyViewModel

    private var selectedFilterDate: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        viewModel = activity?.run {
            ViewModelProvider(this)[MyViewModel::class.java]
        } ?: throw Exception("Invalid Activity")

        val view = inflater.inflate(
            R.layout.page3_fragment, container, false
        )

        val notesContainer = view.findViewById<LinearLayout>(
            R.id.notesContainer
        )

        val noteCount = view.findViewById<TextView>(
            R.id.noteCount
        )

        val emptyNotesText = view.findViewById<TextView>(
            R.id.emptyNotesText
        )

        val searchInput = view.findViewById<EditText>(
            R.id.searchInput
        )

        val filterDateButton = view.findViewById<Button>(
            R.id.filterDateButton
        )

        val resetDateButton = view.findViewById<Button>(
            R.id.resetDateButton
        )

        val filterDateText = view.findViewById<TextView>(
            R.id.filterDateText
        )

        fun displayNotes() {

            val allNotes = viewModel.notes.value.orEmpty()

            val query = searchInput.text.toString().trim()

            val filteredNotes = allNotes.filter { note ->

                val matchesSearch = note.text.contains(
                    query,
                    ignoreCase = true
                )

                val matchesDate =
                    selectedFilterDate == null ||
                            note.date == selectedFilterDate

                matchesSearch && matchesDate
            }

            notesContainer.removeAllViews()

            noteCount.text =
                "Showing ${filteredNotes.size} of ${allNotes.size} notes"

            filterDateText.text = if (selectedFilterDate == null) {
                "Showing all dates"
            } else {
                "Filtered date: $selectedFilterDate"
            }

            if (filteredNotes.isEmpty()) {

                emptyNotesText.visibility = View.VISIBLE

                emptyNotesText.text = if (allNotes.isEmpty()) {
                    "No saved notes yet"
                } else {
                    "No matching notes found"
                }

            } else {

                emptyNotesText.visibility = View.GONE

                for (note in filteredNotes.asReversed()) {

                    val noteCard = LinearLayout(requireContext())

                    noteCard.orientation = LinearLayout.VERTICAL

                    noteCard.setPadding(
                        dp(16), dp(16), dp(16), dp(16)
                    )

                    noteCard.setBackgroundResource(R.drawable.bg_card)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )

                    params.bottomMargin = dp(12)

                    noteCard.layoutParams = params

                    val dateText = TextView(requireContext())

                    dateText.text = note.date
                    dateText.textSize = 16f

                    dateText.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.primary
                        )
                    )

                    dateText.setTypeface(null, Typeface.BOLD)

                    val contentText = TextView(requireContext())

                    contentText.text = note.text
                    contentText.textSize = 16f

                    contentText.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.text_primary
                        )
                    )

                    contentText.setPadding(0, dp(8), 0, 0)

                    noteCard.addView(dateText)
                    noteCard.addView(contentText)

                    val buttonLayout = LinearLayout(requireContext())

                    buttonLayout.orientation = LinearLayout.HORIZONTAL

                    buttonLayout.setPadding(0, dp(12), 0, 0)

                    val editButton = Button(requireContext())

                    editButton.text = "Edit"
                    editButton.isAllCaps = false
                    editButton.textSize = 14f

                    editButton.backgroundTintList = null

                    editButton.setBackgroundResource(
                        R.drawable.bg_secondary_button
                    )

                    editButton.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.primary
                        )
                    )

                    editButton.elevation = 0f
                    editButton.stateListAnimator = null

                    val editParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )

                    editParams.marginEnd = dp(8)

                    editButton.layoutParams = editParams

                    val deleteButton = Button(requireContext())

                    deleteButton.text = "Delete"
                    deleteButton.isAllCaps = false
                    deleteButton.textSize = 14f

                    deleteButton.backgroundTintList = null

                    deleteButton.setBackgroundResource(
                        R.drawable.bg_delete_button
                    )

                    deleteButton.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.danger
                        )
                    )

                    deleteButton.elevation = 0f
                    deleteButton.stateListAnimator = null

                    deleteButton.layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )

                    editButton.setOnClickListener {
                        showEditDialog(note)
                    }

                    deleteButton.setOnClickListener {
                        showDeleteDialog(note)
                    }

                    buttonLayout.addView(editButton)
                    buttonLayout.addView(deleteButton)

                    noteCard.addView(buttonLayout)

                    notesContainer.addView(noteCard)
                }
            }
        }

        filterDateButton.setOnClickListener {

            val calendar = Calendar.getInstance()

            val previousDate = selectedFilterDate?.split("/")

            if (previousDate != null && previousDate.size == 3) {
                calendar.set(
                    previousDate[2].toInt(),
                    previousDate[1].toInt() - 1,
                    previousDate[0].toInt()
                )
            }

            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _, year, month, day ->

                    selectedFilterDate = String.format(
                        Locale.getDefault(),
                        "%02d/%02d/%04d",
                        day,
                        month + 1,
                        year
                    )

                    displayNotes()

                    Toast.makeText(
                        requireContext(),
                        "Date filter applied",
                        Toast.LENGTH_SHORT
                    ).show()
                },

                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )

            datePickerDialog.show()
        }

        resetDateButton.setOnClickListener {

            if (selectedFilterDate == null) {

                Toast.makeText(
                    requireContext(),
                    "No date filter applied",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                selectedFilterDate = null

                displayNotes()

                Toast.makeText(
                    requireContext(),
                    "Date filter cleared",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        viewModel.notes.observe(viewLifecycleOwner) {
            displayNotes()
        }

        searchInput.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                displayNotes()
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        return view
    }

    private fun showEditDialog(note: Note) {

        val input = EditText(requireContext())

        input.setText(note.text)

        input.setSelection(input.text.length)

        input.gravity = android.view.Gravity.TOP or
                android.view.Gravity.START

        input.inputType =
            android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE

        input.minLines = 4

        val container = LinearLayout(requireContext())

        container.orientation = LinearLayout.VERTICAL

        container.setPadding(
            dp(24), dp(8), dp(24), 0
        )

        container.addView(
            input,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Edit Note")
            .setMessage("Date: ${note.date}")
            .setView(container)
            .setPositiveButton("Save Changes", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener {

                val updatedText = input.text.toString().trim()

                if (updatedText.isEmpty()) {

                    input.error = "Please enter a note"

                } else if (updatedText == note.text) {

                    Toast.makeText(
                        requireContext(),
                        "No changes made",
                        Toast.LENGTH_SHORT
                    ).show()

                    dialog.dismiss()

                } else {

                    viewModel.editNote(note.id, updatedText)

                    Toast.makeText(
                        requireContext(),
                        "Note updated successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    dialog.dismiss()
                }
            }
    }
    private fun showDeleteDialog(note: Note) {

        AlertDialog.Builder(requireContext())
            .setTitle("Delete Note")
            .setMessage(
                "Are you sure you want to delete this note? " +
                        "This action cannot be undone."
            )
            .setPositiveButton("Delete") { _, _ ->

                viewModel.deleteNote(note.id)

                Toast.makeText(
                    requireContext(),
                    "Note deleted successfully",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).roundToInt()
    }
}