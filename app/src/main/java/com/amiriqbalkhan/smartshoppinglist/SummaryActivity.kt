package com.amiriqbalkhan.smartshoppinglist

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class SummaryActivity : ComponentActivity() {

    private lateinit var databaseHelper: ShoppingDatabaseHelper

    private lateinit var summaryRoot: View
    private lateinit var tvSummaryProgress: TextView
    private lateinit var progressSummary: ProgressBar
    private lateinit var tvSummaryTotal: TextView
    private lateinit var tvSummaryPurchased: TextView
    private lateinit var tvSummaryRemaining: TextView
    private lateinit var tvSummaryCost: TextView
    private lateinit var tvSummaryBudget: TextView
    private lateinit var tvTopCategory: TextView
    private lateinit var tvHighPriority: TextView
    private lateinit var btnCloseSummary: Button

    private val moneyFormat by lazy {
        DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_summary)

        databaseHelper =
            ShoppingDatabaseHelper(this)

        connectViews()
        applySystemInsets()
        setupButtons()
        animateEntrance()
    }

    override fun onResume() {
        super.onResume()
        loadSummary()
    }

    private fun connectViews() {
        summaryRoot = findViewById(R.id.summaryRoot)
        tvSummaryProgress = findViewById(R.id.tvSummaryProgress)
        progressSummary = findViewById(R.id.progressSummary)
        tvSummaryTotal = findViewById(R.id.tvSummaryTotal)
        tvSummaryPurchased = findViewById(R.id.tvSummaryPurchased)
        tvSummaryRemaining = findViewById(R.id.tvSummaryRemaining)
        tvSummaryCost = findViewById(R.id.tvSummaryCost)
        tvSummaryBudget = findViewById(R.id.tvSummaryBudget)
        tvTopCategory = findViewById(R.id.tvTopCategory)
        tvHighPriority = findViewById(R.id.tvHighPriority)
        btnCloseSummary = findViewById(R.id.btnCloseSummary)
    }

    private fun applySystemInsets() {
        val horizontal = dp(18)
        val top = dp(16)
        val bottom = dp(18)

        ViewCompat.setOnApplyWindowInsetsListener(summaryRoot) { view, insets ->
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

        ViewCompat.requestApplyInsets(summaryRoot)
    }

    private fun setupButtons() {
        btnCloseSummary.setOnClickListener {
            pulse(it)
            it.postDelayed({ finish() }, 90)
        }
    }

    private fun loadSummary() {
        val items =
            databaseHelper.getAllItems()

        val total =
            items.size

        val purchased =
            items.count {
                it.purchased
            }

        val remaining =
            total - purchased

        val totalCost =
            items.sumOf {
                it.price * it.quantity
            }

        val progress =
            if (total == 0) {
                0
            } else {
                ((purchased.toDouble() / total) * 100)
                    .toInt()
            }

        val budget =
            getSharedPreferences(
                ShoppingConstants.PREFS_NAME,
                MODE_PRIVATE
            ).getString(
                ShoppingConstants.KEY_BUDGET,
                "0"
            )?.toDoubleOrNull() ?: 0.0

        val topCategory =
            items.groupingBy {
                it.category
            }.eachCount()
                .maxByOrNull {
                    it.value
                }?.key ?: "—"

        val highPriority =
            items.count {
                it.priority == "High" && !it.purchased
            }

        tvSummaryProgress.text =
            when {
                total == 0 -> "No items yet"
                progress == 100 -> "100% complete • Excellent"
                else -> "$progress% complete"
            }

        progressSummary.setProgress(
            progress,
            true
        )

        tvSummaryTotal.text =
            total.toString()

        tvSummaryPurchased.text =
            purchased.toString()

        tvSummaryRemaining.text =
            remaining.toString()

        tvSummaryCost.text =
            "${formatMoney(totalCost)} AFN"

        tvSummaryBudget.text =
            if (budget > 0) {
                "${formatMoney(budget)} AFN"
            } else {
                "Not set"
            }

        tvTopCategory.text =
            topCategory

        tvHighPriority.text =
            highPriority.toString()
    }

    private fun animateEntrance() {
        summaryRoot.alpha = 0f
        summaryRoot.translationY =
            16f * resources.displayMetrics.density

        summaryRoot.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(320)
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

    private fun formatMoney(value: Double): String {
        return moneyFormat.format(value)
    }

    private fun dp(value: Int): Int {
        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    override fun onDestroy() {
        databaseHelper.close()
        super.onDestroy()
    }
}
