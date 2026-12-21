package com.noctisoft.layoutmeasurement

import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.util.Size
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.roundToInt

internal fun showPropertiesSizeDialog(context: Context, current: Size, applySize: (Size) -> Unit): AlertDialog {
    val padding = (20 * context.resources.displayMetrics.density).roundToInt()
    val form = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, 0, padding, 0)
    }
    fun dimension(value: Int) = EditText(context).apply {
        id = View.generateViewId()
        inputType = InputType.TYPE_CLASS_NUMBER
        setText(value.toString())
        setSelectAllOnFocus(true)
    }
    val width = dimension(current.width)
    val height = dimension(current.height)
    val presets = listOf("Compact" to ColorDetailsPanel.DEFAULT_SIZE_DP, "Medium" to Size(300, 360), "Large" to Size(360, 480))
    for ((name, size) in presets) {
        form.addView(Button(context).apply {
            isAllCaps = false
            text = "$name · ${size.width} × ${size.height} dp"
            setOnClickListener {
                width.setText(size.width.toString())
                height.setText(size.height.toString())
            }
        })
    }
    for ((title, field) in listOf("Custom width (dp)" to width, "Custom height (dp)" to height)) {
        form.addView(TextView(context).apply { text = title; labelFor = field.id })
        form.addView(field)
    }
    val dialog = AlertDialog.Builder(context)
        .setTitle("Properties window size")
        .setView(ScrollView(context).apply { addView(form) })
        .setNegativeButton(android.R.string.cancel, null)
        .setPositiveButton("Apply", null)
        .create()
    // Keep the inspector on the app window while editing its own settings.
    dialog.window!!.decorView.tag = InspectorOverlay.TAG
    fun read(field: EditText, minimum: Int): Int? {
        val value = field.text.toString().toIntOrNull()
        if (value != null && value >= minimum) return value
        field.requestFocus()
        field.error = "Enter at least $minimum dp"
        return null
    }
    dialog.show()
    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        val w = read(width, 180) ?: return@setOnClickListener
        val h = read(height, 140) ?: return@setOnClickListener
        applySize(Size(w, h))
        dialog.dismiss()
    }
    return dialog
}
