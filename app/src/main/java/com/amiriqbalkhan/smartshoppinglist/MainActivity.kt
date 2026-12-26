package com.amiriqbalkhan.smartshoppinglist

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class MainActivity : ComponentActivity() {

    private lateinit var rootContent: View
    private lateinit var dashboardCard: View
    private lateinit var addPanel: LinearLayout
    private lateinit var emptyState: LinearLayout

    private lateinit var etSearch: EditText
    private lateinit var etItemName: EditText
    private lateinit var etQuantity: EditText
    private lateinit var etPrice: EditText
    private lateinit var etNotes: EditText

    private lateinit var spinnerCategory: Spinner
    private lateinit var spinnerPriority: Spinner
    private lateinit var spinnerFilter: Spinner
    private lateinit var spinnerSort: Spinner

    private lateinit var btnAddItem: Button
    private lateinit var btnToggleAdd: Button
    private lateinit var btnClearPurchased: Button
    private lateinit var btnPickDate: Button
    private lateinit var btnSetBudget: Button
    private lateinit var btnMore: TextView

    private lateinit var tvSelectedDate: TextView
    private lateinit var tvTotalItems: TextView
    private lateinit var tvPurchasedItems: TextView
    private lateinit var tvRemainingItems: TextView
    private lateinit var tvTotalCost: TextView
    private lateinit var tvBudget: TextView
    private lateinit var tvBudgetStatus: TextView
    private lateinit var tvProgress: TextView
    private lateinit var tvEmptyMessage: TextView
    private lateinit var tvListTitle: TextView

    private lateinit var progressShopping: ProgressBar
    private lateinit var listViewShopping: ListView

    private lateinit var databaseHelper: ShoppingDatabaseHelper
    private lateinit var shoppingAdapter: ShoppingAdapter

    private val shoppingItems = mutableListOf<ShoppingItem>()
    private val displayedItems = mutableListOf<ShoppingItem>()

    private var selectedAddDate = ""
    private var budget = 0.0
    private var isAddingItem = false

    private val moneyFormat by lazy {
        DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))
    }

    private val editItemLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode != Activity.RESULT_OK) {
                return@registerForActivityResult
            }

            val data = result.data
                ?: return@registerForActivityResult

            val itemId = data.getIntExtra(
                ShoppingConstants.EXTRA_ID,
                -1
            )

            val item = shoppingItems.find {
                it.id == itemId
            } ?: return@registerForActivityResult

            item.name =
                data.getStringExtra(
                    ShoppingConstants.EXTRA_NAME
                ) ?: item.name

            item.quantity =
                data.getIntExtra(
                    ShoppingConstants.EXTRA_QUANTITY,
                    item.quantity
                )

            item.price =
                data.getDoubleExtra(
                    ShoppingConstants.EXTRA_PRICE,
                    item.price
                )

            item.category =
                data.getStringExtra(
                    ShoppingConstants.EXTRA_CATEGORY
                ) ?: item.category

            item.priority =
                data.getStringExtra(
                    ShoppingConstants.EXTRA_PRIORITY
                ) ?: item.priority

            item.notes =
                data.getStringExtra(
                    ShoppingConstants.EXTRA_NOTES
                ) ?: item.notes

            item.shoppingDate =
                data.getStringExtra(
                    ShoppingConstants.EXTRA_DATE
                ) ?: item.shoppingDate

            databaseHelper.updateItem(item)

            updateDashboard()
            applyFiltersAndSort()

            Toast.makeText(
                this,
                "Item updated successfully",
                Toast.LENGTH_SHORT
            ).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)

        databaseHelper = ShoppingDatabaseHelper(this)

        budget = getSharedPreferences(
            ShoppingConstants.PREFS_NAME,
            MODE_PRIVATE
        ).getString(
            ShoppingConstants.KEY_BUDGET,
            "0"
        )?.toDoubleOrNull() ?: 0.0

        shoppingItems.addAll(
            databaseHelper.getAllItems()
        )

        connectViews()
        applySystemInsets()
        setupSpinners()
        setupListView()
        setupSearch()
        setupButtons()
        setupImeActions()
        restoreUiState(savedInstanceState)

        updateDashboard()
        applyFiltersAndSort()
        animateEntrance()
    }

    private fun connectViews() {
        rootContent = findViewById(R.id.rootContent)
        dashboardCard = findViewById(R.id.dashboardCard)
        addPanel = findViewById(R.id.addPanel)
        emptyState = findViewById(R.id.emptyState)

        etSearch = findViewById(R.id.etSearch)
        etItemName = findViewById(R.id.etItemName)
        etQuantity = findViewById(R.id.etQuantity)
        etPrice = findViewById(R.id.etPrice)
        etNotes = findViewById(R.id.etNotes)

        spinnerCategory = findViewById(R.id.spinnerCategory)
        spinnerPriority = findViewById(R.id.spinnerPriority)
        spinnerFilter = findViewById(R.id.spinnerFilter)
        spinnerSort = findViewById(R.id.spinnerSort)

        btnAddItem = findViewById(R.id.btnAddItem)
        btnToggleAdd = findViewById(R.id.btnToggleAdd)
        btnClearPurchased = findViewById(R.id.btnClearPurchased)
        btnPickDate = findViewById(R.id.btnPickDate)
        btnSetBudget = findViewById(R.id.btnSetBudget)
        btnMore = findViewById(R.id.btnMore)

        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        tvTotalItems = findViewById(R.id.tvTotalItems)
        tvPurchasedItems = findViewById(R.id.tvPurchasedItems)
        tvRemainingItems = findViewById(R.id.tvRemainingItems)
        tvTotalCost = findViewById(R.id.tvTotalCost)
        tvBudget = findViewById(R.id.tvBudget)
        tvBudgetStatus = findViewById(R.id.tvBudgetStatus)
        tvProgress = findViewById(R.id.tvProgress)
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage)
        tvListTitle = findViewById(R.id.tvListTitle)

        progressShopping = findViewById(R.id.progressShopping)
        listViewShopping = findViewById(R.id.listViewShopping)
    }

    /**
     * Keeps all important content below the status bar / camera cutout and above
     * gesture navigation. This also handles Android 15 edge-to-edge behavior.
     */
    private fun applySystemInsets() {
        val horizontal = dp(18)
        val top = dp(16)
        val bottom = dp(12)

        ViewCompat.setOnApplyWindowInsetsListener(rootContent) { view, insets ->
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

        ViewCompat.requestApplyInsets(rootContent)
    }

    private fun setupSpinners() {
        spinnerCategory.adapter = createSpinnerAdapter(
            ShoppingConstants.categories
        )

        spinnerPriority.adapter = createSpinnerAdapter(
            ShoppingConstants.priorities
        )

        spinnerFilter.adapter = createSpinnerAdapter(
            ShoppingConstants.filters
        )

        spinnerSort.adapter = createSpinnerAdapter(
            ShoppingConstants.sortOptions
        )

        spinnerFilter.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    applyFiltersAndSort()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }

        spinnerSort.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    applyFiltersAndSort()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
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

    private fun setupListView() {
        shoppingAdapter = ShoppingAdapter(
            items = displayedItems,

            onDelete = { item ->
                AlertDialog.Builder(this)
                    .setTitle("Delete item?")
                    .setMessage(
                        "Remove \"${item.name}\" from your shopping list?"
                    )
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete") { _, _ ->
                        databaseHelper.deleteItem(item.id)
                        shoppingItems.remove(item)

                        updateDashboard()
                        applyFiltersAndSort()

                        Toast.makeText(
                            this,
                            "${item.name} deleted",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .show()
            },

            onEdit = { item ->
                val intent = Intent(
                    this,
                    EditItemActivity::class.java
                ).apply {
                    putExtra(
                        ShoppingConstants.EXTRA_ID,
                        item.id
                    )
                    putExtra(
                        ShoppingConstants.EXTRA_NAME,
                        item.name
                    )
                    putExtra(
                        ShoppingConstants.EXTRA_QUANTITY,
                        item.quantity
                    )
                    putExtra(
                        ShoppingConstants.EXTRA_PRICE,
                        item.price
                    )
                    putExtra(
                        ShoppingConstants.EXTRA_CATEGORY,
                        item.category
                    )
                    putExtra(
                        ShoppingConstants.EXTRA_PRIORITY,
                        item.priority
                    )
                    putExtra(
                        ShoppingConstants.EXTRA_PURCHASED,
                        item.purchased
                    )
                    putExtra(
                        ShoppingConstants.EXTRA_NOTES,
                        item.notes
                    )
                    putExtra(
                        ShoppingConstants.EXTRA_DATE,
                        item.shoppingDate
                    )
                }

                editItemLauncher.launch(intent)
            },

            onPurchasedChanged = { item ->
                databaseHelper.updatePurchased(
                    item.id,
                    item.purchased
                )

                updateDashboard()
                applyFiltersAndSort()
            }
        )

        listViewShopping.adapter = shoppingAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) = Unit

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    applyFiltersAndSort()
                }

                override fun afterTextChanged(s: Editable?) = Unit
            }
        )
    }

    private fun setupButtons() {
        btnToggleAdd.setOnClickListener {
            pulse(it)
            toggleAddPanel()
        }

        btnAddItem.setOnClickListener {
            pulse(it)
            addShoppingItem()
        }

        btnPickDate.setOnClickListener {
            pulse(it)
            hideKeyboard(it)
            showDatePicker()
        }

        btnSetBudget.setOnClickListener {
            pulse(it)
            showBudgetDialog()
        }

        btnClearPurchased.setOnClickListener {
            pulse(it)
            confirmClearPurchased()
        }

        btnMore.setOnClickListener {
            pulse(it)
            showMoreMenu(it)
        }
    }

    private fun setupImeActions() {
        etSearch.setOnEditorActionListener { view, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                actionId == EditorInfo.IME_ACTION_DONE
            ) {
                hideKeyboard(view)
                view.clearFocus()
                true
            } else {
                false
            }
        }

        etNotes.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addShoppingItem()
                true
            } else {
                false
            }
        }
    }

    private fun addShoppingItem() {
        if (isAddingItem) return

        val name = etItemName.text.toString().trim()
        val quantity =
            etQuantity.text.toString().trim().toIntOrNull()
        val price =
            etPrice.text.toString().trim().toDoubleOrNull()
        val notes =
            etNotes.text.toString().trim()

        if (name.isBlank()) {
            etItemName.error = "Please enter an item name"
            etItemName.requestFocus()
            return
        }

        if (quantity == null || quantity <= 0) {
            etQuantity.error = "Enter a valid quantity"
            etQuantity.requestFocus()
            return
        }

        if (price == null || price < 0) {
            etPrice.error = "Enter a valid price"
            etPrice.requestFocus()
            return
        }

        isAddingItem = true
        btnAddItem.isEnabled = false
        btnAddItem.alpha = 0.65f

        try {
            val category =
                spinnerCategory.selectedItem.toString()

            val priority =
                spinnerPriority.selectedItem.toString()

            val newId = databaseHelper.insertItem(
                name = name,
                quantity = quantity,
                price = price,
                category = category,
                priority = priority,
                notes = notes,
                shoppingDate = selectedAddDate
            )

            if (newId == -1) {
                Toast.makeText(
                    this,
                    "Unable to save item",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            shoppingItems.add(
                0,
                ShoppingItem(
                    id = newId,
                    name = name,
                    quantity = quantity,
                    price = price,
                    category = category,
                    priority = priority,
                    purchased = false,
                    notes = notes,
                    shoppingDate = selectedAddDate
                )
            )

            hideKeyboard(btnAddItem)
            clearInputFields()
            updateDashboard()
            applyFiltersAndSort()
            hideAddPanel()

            Toast.makeText(
                this,
                "$name added to your list",
                Toast.LENGTH_SHORT
            ).show()
        } finally {
            btnAddItem.postDelayed({
                isAddingItem = false
                btnAddItem.isEnabled = true
                btnAddItem.alpha = 1f
            }, 350)
        }
    }

    private fun clearInputFields() {
        etItemName.text.clear()
        etQuantity.text.clear()
        etPrice.text.clear()
        etNotes.text.clear()

        spinnerCategory.setSelection(0)
        spinnerPriority.setSelection(0)

        selectedAddDate = ""
        tvSelectedDate.text = "No shopping date"
    }

    private fun applyFiltersAndSort() {
        if (!::shoppingAdapter.isInitialized) {
            return
        }

        val query =
            etSearch.text.toString()
                .trim()
                .lowercase(Locale.getDefault())

        val filter =
            spinnerFilter.selectedItem?.toString()
                ?: ShoppingConstants.filters[0]

        val sort =
            spinnerSort.selectedItem?.toString()
                ?: ShoppingConstants.sortOptions[0]

        var result = shoppingItems.filter { item ->
            val matchesStatus =
                when (filter) {
                    "Remaining" -> !item.purchased
                    "Purchased" -> item.purchased
                    else -> true
                }

            val matchesSearch =
                query.isBlank() ||
                        item.name.lowercase(Locale.getDefault())
                            .contains(query) ||
                        item.category.lowercase(Locale.getDefault())
                            .contains(query) ||
                        item.priority.lowercase(Locale.getDefault())
                            .contains(query) ||
                        item.notes.lowercase(Locale.getDefault())
                            .contains(query) ||
                        item.shoppingDate.lowercase(Locale.getDefault())
                            .contains(query)

            matchesStatus && matchesSearch
        }

        result = when (sort) {
            "Name A-Z" ->
                result.sortedBy {
                    it.name.lowercase(Locale.getDefault())
                }

            "Price Low-High" ->
                result.sortedBy {
                    it.price * it.quantity
                }

            "Price High-Low" ->
                result.sortedByDescending {
                    it.price * it.quantity
                }

            "Priority High-Low" ->
                result.sortedWith(
                    compareByDescending<ShoppingItem> {
                        priorityRank(it.priority)
                    }.thenByDescending {
                        it.id
                    }
                )

            else ->
                result.sortedByDescending {
                    it.id
                }
        }

        displayedItems.clear()
        displayedItems.addAll(result)

        shoppingAdapter.notifyDataSetChanged()

        tvListTitle.text =
            "Shopping List • ${displayedItems.size}"

        updateEmptyState(query, filter)
    }

    private fun updateEmptyState(
        query: String,
        filter: String
    ) {
        val hasVisibleItems =
            displayedItems.isNotEmpty()

        listViewShopping.visibility =
            if (hasVisibleItems) View.VISIBLE else View.GONE

        emptyState.visibility =
            if (hasVisibleItems) View.GONE else View.VISIBLE

        tvEmptyMessage.text =
            when {
                shoppingItems.isEmpty() ->
                    "Your shopping list is empty.\nTap + ADD to create your first item."

                query.isNotBlank() ->
                    "No results for \"$query\".\nTry another search term."

                filter == "Purchased" ->
                    "No purchased items yet.\nCompleted items will appear here."

                filter == "Remaining" ->
                    "Everything is purchased.\nNice work — your list is complete."

                else ->
                    "No items match your current view."
            }
    }

    private fun updateDashboard() {
        val totalItems = shoppingItems.size

        val purchased =
            shoppingItems.count {
                it.purchased
            }

        val remaining =
            totalItems - purchased

        val totalCost =
            shoppingItems.sumOf {
                it.price * it.quantity
            }

        val progress =
            if (totalItems == 0) {
                0
            } else {
                ((purchased.toDouble() / totalItems) * 100)
                    .toInt()
            }

        tvTotalItems.text =
            "$totalItems\nItems"

        tvPurchasedItems.text =
            "$purchased\nBought"

        tvRemainingItems.text =
            "$remaining\nLeft"

        tvTotalCost.text =
            "${formatMoney(totalCost)}\nAFN"

        progressShopping.setProgress(
            progress,
            true
        )

        tvProgress.text =
            when {
                totalItems == 0 -> "Ready when you are"
                progress == 100 -> "Shopping complete • 100%"
                else -> "Shopping progress • $progress%"
            }

        if (budget <= 0) {
            tvBudget.text =
                "Budget not set"

            tvBudgetStatus.text =
                "Add a budget to keep spending on track"

            tvBudgetStatus.setTextColor(
                getColor(R.color.text_secondary)
            )
        } else {
            val difference =
                budget - totalCost

            tvBudget.text =
                "${formatMoney(budget)} AFN budget"

            if (difference >= 0) {
                tvBudgetStatus.text =
                    "${formatMoney(difference)} AFN remaining • ${formatMoney(totalCost)} AFN planned"

                tvBudgetStatus.setTextColor(
                    getColor(R.color.success)
                )
            } else {
                tvBudgetStatus.text =
                    "${formatMoney(abs(difference))} AFN over budget • ${formatMoney(totalCost)} AFN planned"

                tvBudgetStatus.setTextColor(
                    getColor(R.color.danger)
                )
            }
        }
    }

    private fun showBudgetDialog() {
        val input = EditText(this).apply {
            hint = "Budget in AFN"
            inputType =
                android.text.InputType.TYPE_CLASS_NUMBER or
                        android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            background = getDrawable(R.drawable.bg_input)
            setTextColor(getColor(R.color.text_primary))
            setHintTextColor(getColor(R.color.text_hint))
            setPadding(
                dp(16),
                dp(12),
                dp(16),
                dp(12)
            )

            if (budget > 0) {
                setText(formatMoney(budget))
                setSelection(text.length)
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Shopping budget")
            .setMessage(
                "Choose the maximum amount you plan to spend."
            )
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Remove") { _, _ ->
                budget = 0.0

                getSharedPreferences(
                    ShoppingConstants.PREFS_NAME,
                    MODE_PRIVATE
                ).edit()
                    .remove(ShoppingConstants.KEY_BUDGET)
                    .apply()

                updateDashboard()
            }
            .setPositiveButton("Save", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    val value =
                        input.text.toString()
                            .replace(",", "")
                            .trim()
                            .toDoubleOrNull()

                    if (value == null || value <= 0) {
                        input.error = "Enter a valid budget"
                        input.requestFocus()
                    } else {
                        budget = value

                        getSharedPreferences(
                            ShoppingConstants.PREFS_NAME,
                            MODE_PRIVATE
                        ).edit()
                            .putString(
                                ShoppingConstants.KEY_BUDGET,
                                budget.toString()
                            )
                            .apply()

                        updateDashboard()
                        hideKeyboard(input)
                        dialog.dismiss()
                    }
                }
        }

        dialog.window?.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
        )

        dialog.show()
        input.requestFocus()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(
                    year,
                    month,
                    day
                )

                selectedAddDate =
                    SimpleDateFormat(
                        "dd MMM yyyy",
                        Locale.getDefault()
                    ).format(calendar.time)

                tvSelectedDate.text =
                    "Shopping date • $selectedAddDate"
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun confirmClearPurchased() {
        val purchasedCount =
            shoppingItems.count {
                it.purchased
            }

        if (purchasedCount == 0) {
            Toast.makeText(
                this,
                "No purchased items to clear",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Clear purchased items?")
            .setMessage(
                "This permanently removes $purchasedCount purchased item(s)."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Clear") { _, _ ->
                databaseHelper.deletePurchasedItems()

                shoppingItems.removeAll {
                    it.purchased
                }

                updateDashboard()
                applyFiltersAndSort()

                Toast.makeText(
                    this,
                    "Purchased items cleared",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun confirmClearAll() {
        if (shoppingItems.isEmpty()) {
            Toast.makeText(
                this,
                "Your shopping list is already empty",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Clear the entire list?")
            .setMessage(
                "All shopping items will be permanently deleted. This cannot be undone."
            )
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Clear all") { _, _ ->
                databaseHelper.deleteAllItems()
                shoppingItems.clear()

                updateDashboard()
                applyFiltersAndSort()

                Toast.makeText(
                    this,
                    "Shopping list cleared",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun showMoreMenu(
        anchor: View
    ) {

        val popup =
            PopupMenu(
                this,
                anchor
            )

        popup.menu.add(
            0,
            1,
            0,
            "Share list"
        )

        popup.menu.add(
            0,
            2,
            1,
            "Shopping summary"
        )

        popup.menu.add(
            0,
            5,
            2,
            "About Developer"
        )

        popup.menu.add(
            0,
            4,
            3,
            "Reset search & filters"
        )

        popup.menu.add(
            0,
            3,
            4,
            "Clear all"
        )


        popup.setOnMenuItemClickListener {

            when (it.itemId) {

                1 -> {

                    shareShoppingList()

                    true
                }


                2 -> {

                    startActivity(
                        Intent(
                            this,
                            SummaryActivity::class.java
                        )
                    )

                    true
                }


                5 -> {

                    startActivity(
                        Intent(
                            this,
                            AboutDeveloperActivity::class.java
                        )
                    )

                    true
                }


                4 -> {

                    etSearch.text.clear()

                    spinnerFilter.setSelection(0)

                    spinnerSort.setSelection(0)

                    hideKeyboard(
                        etSearch
                    )

                    applyFiltersAndSort()

                    true
                }


                3 -> {

                    confirmClearAll()

                    true
                }


                else -> false
            }
        }


        popup.show()
    }

    private fun shareShoppingList() {
        if (shoppingItems.isEmpty()) {
            Toast.makeText(
                this,
                "Add some items before sharing",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val totalCost =
            shoppingItems.sumOf {
                it.price * it.quantity
            }

        val text = buildString {
            appendLine("SMART SHOPPING LIST")
            appendLine()

            shoppingItems.forEachIndexed { index, item ->
                val status =
                    if (item.purchased) "✓" else "○"

                appendLine(
                    "${index + 1}. $status ${item.name} — Qty ${item.quantity} — ${formatMoney(item.price * item.quantity)} AFN"
                )

                if (item.notes.isNotBlank()) {
                    appendLine(
                        "   Note: ${item.notes}"
                    )
                }

                if (item.shoppingDate.isNotBlank()) {
                    appendLine(
                        "   Date: ${item.shoppingDate}"
                    )
                }
            }

            appendLine()
            appendLine(
                "Estimated total: ${formatMoney(totalCost)} AFN"
            )

            if (budget > 0) {
                appendLine(
                    "Budget: ${formatMoney(budget)} AFN"
                )
            }
        }

        val shareIntent = Intent(
            Intent.ACTION_SEND
        ).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_SUBJECT,
                "My Shopping List"
            )
            putExtra(
                Intent.EXTRA_TEXT,
                text
            )
        }

        startActivity(
            Intent.createChooser(
                shareIntent,
                "Share shopping list"
            )
        )
    }

    private fun toggleAddPanel() {
        if (addPanel.visibility == View.VISIBLE) {
            hideAddPanel()
        } else {
            addPanel.visibility = View.VISIBLE
            addPanel.alpha = 0f
            addPanel.translationY = -dp(8).toFloat()

            addPanel.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(200)
                .start()

            btnToggleAdd.text = "CLOSE"
            etItemName.requestFocus()

            etItemName.postDelayed({
                showKeyboard(etItemName)
            }, 180)
        }
    }

    private fun hideAddPanel() {
        if (addPanel.visibility != View.VISIBLE) {
            return
        }

        hideKeyboard(addPanel)
        addPanel.clearFocus()

        addPanel.animate()
            .alpha(0f)
            .translationY(-dp(8).toFloat())
            .setDuration(150)
            .withEndAction {
                addPanel.visibility = View.GONE
                addPanel.alpha = 1f
                addPanel.translationY = 0f
            }
            .start()

        btnToggleAdd.text = "+ ADD"
    }

    private fun animateEntrance() {
        rootContent.alpha = 0f
        rootContent.translationY = dp(10).toFloat()

        rootContent.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(320)
            .start()

        dashboardCard.alpha = 0f
        dashboardCard.scaleX = 0.985f
        dashboardCard.scaleY = 0.985f
        dashboardCard.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(70)
            .setDuration(340)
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

    private fun priorityRank(priority: String): Int {
        return when (priority) {
            "High" -> 3
            "Medium" -> 2
            else -> 1
        }
    }

    private fun formatMoney(value: Double): String {
        return moneyFormat.format(value)
    }

    private fun hideKeyboard(view: View) {
        val manager =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        manager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private fun showKeyboard(view: View) {
        val manager =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        manager.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun restoreUiState(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) return

        selectedAddDate =
            savedInstanceState.getString(KEY_SELECTED_DATE, "")

        tvSelectedDate.text =
            if (selectedAddDate.isBlank()) {
                "No shopping date"
            } else {
                "Shopping date • $selectedAddDate"
            }

        etSearch.setText(
            savedInstanceState.getString(KEY_SEARCH, "")
        )

        spinnerFilter.setSelection(
            savedInstanceState.getInt(KEY_FILTER_POSITION, 0)
                .coerceIn(0, ShoppingConstants.filters.lastIndex)
        )

        spinnerSort.setSelection(
            savedInstanceState.getInt(KEY_SORT_POSITION, 0)
                .coerceIn(0, ShoppingConstants.sortOptions.lastIndex)
        )

        val addOpen =
            savedInstanceState.getBoolean(KEY_ADD_OPEN, false)

        addPanel.visibility =
            if (addOpen) View.VISIBLE else View.GONE

        btnToggleAdd.text =
            if (addOpen) "CLOSE" else "+ ADD"
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putString(
            KEY_SEARCH,
            etSearch.text.toString()
        )
        outState.putInt(
            KEY_FILTER_POSITION,
            spinnerFilter.selectedItemPosition
        )
        outState.putInt(
            KEY_SORT_POSITION,
            spinnerSort.selectedItemPosition
        )
        outState.putBoolean(
            KEY_ADD_OPEN,
            addPanel.visibility == View.VISIBLE
        )
        outState.putString(
            KEY_SELECTED_DATE,
            selectedAddDate
        )
    }

    override fun onDestroy() {
        if (::databaseHelper.isInitialized) {
            databaseHelper.close()
        }
        super.onDestroy()
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    companion object {
        private const val KEY_SEARCH = "ui_search"
        private const val KEY_FILTER_POSITION = "ui_filter_position"
        private const val KEY_SORT_POSITION = "ui_sort_position"
        private const val KEY_ADD_OPEN = "ui_add_open"
        private const val KEY_SELECTED_DATE = "ui_selected_date"
    }
}
