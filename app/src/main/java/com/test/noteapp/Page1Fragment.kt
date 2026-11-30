package com.test.noteapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.DatePicker
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import java.util.Calendar
import java.util.Locale

class Page1Fragment : Fragment() {

    lateinit var viewModel: MyViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        viewModel = activity?.run {
            ViewModelProvider(this)[MyViewModel::class.java]
        } ?: throw Exception("Invalid Activity")

        val view = inflater.inflate(
            R.layout.page1_fragment, container, false
        )

        val datePicker = view.findViewById<DatePicker>(
            R.id.datePicker
        )

        val selectedDateText = view.findViewById<TextView>(
            R.id.selectedDateText
        )

        val confirmButton = view.findViewById<Button>(
            R.id.confirmDateButton
        )

        val calendar = Calendar.getInstance()

        val previousDate = viewModel.selectedDate.value
            ?.split("/")

        if (previousDate != null && previousDate.size == 3) {
            calendar.set(
                previousDate[2].toInt(),
                previousDate[1].toInt() - 1,
                previousDate[0].toInt()
            )
        }

        var selectedDate = viewModel.selectedDate.value.orEmpty()

        selectedDateText.text = "Selected date: $selectedDate"

        datePicker.init(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ) { _, year, month, day ->

            selectedDate = String.format(
                Locale.getDefault(),
                "%02d/%02d/%04d",
                day,
                month + 1,
                year
            )

            selectedDateText.text =
                "Selected date: $selectedDate"
        }

        confirmButton.setOnClickListener {

            viewModel.selectedDate.value = selectedDate

            Toast.makeText(
                requireContext(),
                "Date confirmed",
                Toast.LENGTH_SHORT
            ).show()
        }

        return view
    }
}