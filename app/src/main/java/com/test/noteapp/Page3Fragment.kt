package com.test.noteapp

import android.app.DatePickerDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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

                    val background = GradientDrawable()

                    background.setColor(
                        Color.parseColor("#EDE7F6")
                    )

                    background.cornerRadius = dp(12).toFloat()

                    noteCard.background = background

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
                        Color.parseColor("#512DA8")
                    )

                    dateText.setTypeface(null, Typeface.BOLD)

                    val contentText = TextView(requireContext())

                    contentText.text = note.text
                    contentText.textSize = 16f

                    contentText.setTextColor(
                        Color.parseColor("#333333")
                    )

                    contentText.setPadding(0, dp(8), 0, 0)

                    noteCard.addView(dateText)
                    noteCard.addView(contentText)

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

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).roundToInt()
    }
}