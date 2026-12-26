package com.amiriqbalkhan.smartshoppinglist

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditItemActivity : ComponentActivity() {

    private lateinit var editRoot: View

    private lateinit var etName: EditText
    private lateinit var etQuantity: EditText
    private lateinit var etPrice: EditText
    private lateinit var etNotes: EditText

    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerPriority: Spinner

    private lateinit var tvDate: TextView
    private lateinit var btnDate: Button
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button

    private var itemId = -1
    private var purchased = false
    private var selectedDate = ""
    private var isSaving = false

    private var originalState: ItemDraft? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_edit_item)

        connectViews()
        applySystemInsets()
        setupSpinners()
        loadItemData()
        originalState = currentDraft()
        setupButtons()
        setupBackHandling()
        setupImeActions()
        animateEntrance()
    }

    private fun connectViews() {
        editRoot = findViewById(R.id.editRoot)

        etName = findViewById(R.id.etEditName)
        etQuantity = findViewById(R.id.etEditQuantity)
        etPrice = findViewById(R.id.etEditPrice)
        etNotes = findViewById(R.id.etEditNotes)

        spinnerCategory =
            findViewById(R.id.spinnerEditCategory)

        spinnerPriority =
            findViewById(R.id.spinnerEditPriority)

        tvDate = findViewById(R.id.tvEditDate)
        btnDate = findViewById(R.id.btnEditDate)
        btnSave = findViewById(R.id.btnSaveChanges)
        btnCancel = findViewById(R.id.btnCancelEdit)
    }

    private fun applySystemInsets() {
        val horizontal = dp(18)
        val top = dp(16)
        val bottom = dp(18)

        ViewCompat.setOnApplyWindowInsetsListener(editRoot) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(
                horizontal + bars.left,
                top + bars.top,
                horizontal + bars.right,
                bottom + bars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(editRoot)
    }

    private fun setupSpinners() {
        spinnerCategory.adapter =
            createSpinnerAdapter(
                ShoppingConstants.categories
            )

        spinnerPriority.adapter =
            createSpinnerAdapter(
                ShoppingConstants.priorities
            )
    }

    private fun createSpinnerAdapter(
        values: Array<String>
    ): ArrayAdapter<String> {
        return ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            values
        ).apply {
            setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )
        }
    }

    private fun loadItemData() {
        itemId = intent.getIntExtra(
            ShoppingConstants.EXTRA_ID,
            -1
        )

        val name =
            intent.getStringExtra(
                ShoppingConstants.EXTRA_NAME
            ) ?: ""

        val quantity =
            intent.getIntExtra(
                ShoppingConstants.EXTRA_QUANTITY,
                1
            )

        val price =
            intent.getDoubleExtra(
                ShoppingConstants.EXTRA_PRICE,
                0.0
            )

        val category =
            intent.getStringExtra(
                ShoppingConstants.EXTRA_CATEGORY
            ) ?: ShoppingConstants.categories[0]

        val priority =
            intent.getStringExtra(
                ShoppingConstants.EXTRA_PRIORITY
            ) ?: ShoppingConstants.priorities[0]

        purchased =
            intent.getBooleanExtra(
                ShoppingConstants.EXTRA_PURCHASED,
                false
            )

        val notes =
            intent.getStringExtra(
                ShoppingConstants.EXTRA_NOTES
            ) ?: ""

        selectedDate =
            intent.getStringExtra(
                ShoppingConstants.EXTRA_DATE
            ) ?: ""

        etName.setText(name)
        etQuantity.setText(quantity.toString())
        etPrice.setText(formatEditableNumber(price))
        etNotes.setText(notes)

        val categoryPosition =
            ShoppingConstants.categories
                .indexOf(category)

        if (categoryPosition >= 0) {
            spinnerCategory.setSelection(
                categoryPosition
            )
        }

        val priorityPosition =
            ShoppingConstants.priorities
                .indexOf(priority)

        if (priorityPosition >= 0) {
            spinnerPriority.setSelection(
                priorityPosition
            )
        }

        updateDateText()
    }

    private fun setupButtons() {
        btnDate.setOnClickListener {
            pulse(it)
            hideKeyboard(it)
            showDatePicker()
        }

        btnSave.setOnClickListener {
            pulse(it)
            saveChanges()
        }

        btnCancel.setOnClickListener {
            pulse(it)
            confirmDiscardIfNeeded()
        }
    }

    private fun setupBackHandling() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    confirmDiscardIfNeeded()
                }
            }
        )
    }

    private fun setupImeActions() {
        etNotes.setOnEditorActionListener { view, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard(view)
                view.clearFocus()
                true
            } else {
                false
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val formatter = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        ).apply {
            isLenient = false
        }

        if (selectedDate.isNotBlank()) {
            runCatching {
                formatter.parse(selectedDate)
            }.getOrNull()?.let {
                calendar.time = it
            }
        }

        DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(
                    year,
                    month,
                    day
                )

                selectedDate =
                    formatter.format(calendar.time)

                updateDateText()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDateText() {
        tvDate.text =
            if (selectedDate.isBlank()) {
                "No shopping date"
            } else {
                "Shopping date • $selectedDate"
            }
    }

    private fun saveChanges() {
        if (isSaving) return

        val name =
            etName.text.toString().trim()

        val quantity =
            etQuantity.text.toString()
                .trim()
                .toIntOrNull()

        val price =
            etPrice.text.toString()
                .trim()
                .toDoubleOrNull()

        val notes =
            etNotes.text.toString().trim()

        if (name.isBlank()) {
            etName.error =
                "Please enter an item name"
            etName.requestFocus()
            return
        }

        if (quantity == null || quantity <= 0) {
            etQuantity.error =
                "Enter a valid quantity"
            etQuantity.requestFocus()
            return
        }

        if (price == null || price < 0) {
            etPrice.error =
                "Enter a valid price"
            etPrice.requestFocus()
            return
        }

        isSaving = true
        btnSave.isEnabled = false
        btnSave.alpha = 0.65f
        hideKeyboard(btnSave)

        val resultIntent = Intent().apply {
            putExtra(
                ShoppingConstants.EXTRA_ID,
                itemId
            )

            putExtra(
                ShoppingConstants.EXTRA_NAME,
                name
            )

            putExtra(
                ShoppingConstants.EXTRA_QUANTITY,
                quantity
            )

            putExtra(
                ShoppingConstants.EXTRA_PRICE,
                price
            )

            putExtra(
                ShoppingConstants.EXTRA_CATEGORY,
                spinnerCategory.selectedItem.toString()
            )

            putExtra(
                ShoppingConstants.EXTRA_PRIORITY,
                spinnerPriority.selectedItem.toString()
            )

            putExtra(
                ShoppingConstants.EXTRA_PURCHASED,
                purchased
            )

            putExtra(
                ShoppingConstants.EXTRA_NOTES,
                notes
            )

            putExtra(
                ShoppingConstants.EXTRA_DATE,
                selectedDate
            )
        }

        setResult(
            Activity.RESULT_OK,
            resultIntent
        )

        Toast.makeText(
            this,
            "Changes saved",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }

    private fun confirmDiscardIfNeeded() {
        hideKeyboard(editRoot)

        if (!hasUnsavedChanges()) {
            finish()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Discard changes?")
            .setMessage(
                "You have unsaved changes to this item."
            )
            .setNegativeButton("Keep editing", null)
            .setPositiveButton("Discard") { _, _ ->
                finish()
            }
            .show()
    }

    private fun hasUnsavedChanges(): Boolean {
        val original = originalState ?: return false
        return currentDraft() != original
    }

    private fun currentDraft(): ItemDraft {
        return ItemDraft(
            name = etName.text.toString().trim(),
            quantity = etQuantity.text.toString().trim(),
            price = etPrice.text.toString().trim(),
            category = spinnerCategory.selectedItem?.toString().orEmpty(),
            priority = spinnerPriority.selectedItem?.toString().orEmpty(),
            notes = etNotes.text.toString().trim(),
            date = selectedDate
        )
    }

    private fun animateEntrance() {
        editRoot.alpha = 0f
        editRoot.translationY =
            16f * resources.displayMetrics.density

        editRoot.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(300)
            .start()
    }

    private fun pulse(view: View) {
        view.animate()
            .scaleX(0.965f)
            .scaleY(0.965f)
            .setDuration(55)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(95)
                    .start()
            }
            .start()
    }

    private fun hideKeyboard(view: View) {
        val manager =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        manager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun formatEditableNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(
                Locale.US,
                "%.2f",
                value
            )
        }
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    private data class ItemDraft(
        val name: String,
        val quantity: String,
        val price: String,
        val category: String,
        val priority: String,
        val notes: String,
        val date: String
    )
}
