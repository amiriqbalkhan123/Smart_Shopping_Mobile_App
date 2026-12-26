package com.amiriqbalkhan.smartshoppinglist

import android.content.res.ColorStateList
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class ShoppingAdapter(
    private val items: MutableList<ShoppingItem>,
    private val onDelete: (ShoppingItem) -> Unit,
    private val onEdit: (ShoppingItem) -> Unit,
    private val onPurchasedChanged: (ShoppingItem) -> Unit
) : BaseAdapter() {

    private data class ViewHolder(
        val root: View,
        val content: LinearLayout,
        val categoryIcon: ImageView,
        val checkPurchased: CheckBox,
        val name: TextView,
        val details: TextView,
        val subtotal: TextView,
        val notes: TextView,
        val date: TextView,
        val priorityBadge: TextView,
        val edit: ImageButton,
        val delete: ImageButton
    )

    private val moneyFormat =
        DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): ShoppingItem = items[position]

    override fun getItemId(position: Int): Long = items[position].id.toLong()

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        val holder: ViewHolder
        val view: View

        if (convertView == null) {
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_shopping, parent, false)

            holder = ViewHolder(
                root = view.findViewById(R.id.itemRoot),
                content = view.findViewById(R.id.itemContent),
                categoryIcon = view.findViewById(R.id.ivCategory),
                checkPurchased = view.findViewById(R.id.checkPurchased),
                name = view.findViewById(R.id.tvItemName),
                details = view.findViewById(R.id.tvItemDetails),
                subtotal = view.findViewById(R.id.tvItemSubtotal),
                notes = view.findViewById(R.id.tvItemNotes),
                date = view.findViewById(R.id.tvItemDate),
                priorityBadge = view.findViewById(R.id.tvPriorityBadge),
                edit = view.findViewById(R.id.btnEdit),
                delete = view.findViewById(R.id.btnDelete)
            )

            view.tag = holder

            view.alpha = 0f
            view.translationY =
                12f * parent.resources.displayMetrics.density
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(220)
                .start()
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val item = items[position]

        holder.name.text = item.name

        holder.details.text =
            "${item.category} • Qty ${item.quantity} • ${formatMoney(item.price)} AFN each"

        holder.subtotal.text =
            "${formatMoney(item.price * item.quantity)} AFN subtotal"

        holder.notes.visibility =
            if (item.notes.isBlank()) View.GONE else View.VISIBLE
        holder.notes.text =
            "Note • ${item.notes}"

        holder.date.visibility =
            if (item.shoppingDate.isBlank()) View.GONE else View.VISIBLE
        holder.date.text =
            "Shopping date • ${item.shoppingDate}"

        holder.categoryIcon.setImageResource(
            categoryIconFor(item.category)
        )
        holder.categoryIcon.imageTintList =
            ColorStateList.valueOf(
                parent.context.getColor(R.color.primary)
            )

        stylePriorityBadge(
            holder.priorityBadge,
            item.priority
        )

        holder.checkPurchased.setOnCheckedChangeListener(null)
        holder.checkPurchased.isChecked = item.purchased
        holder.checkPurchased.contentDescription =
            if (item.purchased) {
                "Mark ${item.name} as not purchased"
            } else {
                "Mark ${item.name} as purchased"
            }

        updatePurchasedStyle(
            holder,
            item.purchased
        )

        holder.checkPurchased.setOnCheckedChangeListener { button, isChecked ->
            item.purchased = isChecked
            button.contentDescription =
                if (isChecked) {
                    "Mark ${item.name} as not purchased"
                } else {
                    "Mark ${item.name} as purchased"
                }

            updatePurchasedStyle(
                holder,
                isChecked
            )

            button.animate()
                .scaleX(1.12f)
                .scaleY(1.12f)
                .setDuration(70)
                .withEndAction {
                    button.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start()
                }
                .start()

            onPurchasedChanged(item)
        }

        holder.edit.contentDescription =
            "Edit ${item.name}"
        holder.delete.contentDescription =
            "Delete ${item.name}"

        holder.edit.setOnClickListener {
            pressThen(it) {
                onEdit(item)
            }
        }

        holder.delete.setOnClickListener {
            pressThen(it) {
                onDelete(item)
            }
        }

        return view
    }

    private fun updatePurchasedStyle(
        holder: ViewHolder,
        purchased: Boolean
    ) {
        if (purchased) {
            holder.name.paintFlags =
                holder.name.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.content.alpha = 0.52f
            holder.categoryIcon.alpha = 0.48f
            holder.priorityBadge.alpha = 0.62f
        } else {
            holder.name.paintFlags =
                holder.name.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.content.alpha = 1f
            holder.categoryIcon.alpha = 1f
            holder.priorityBadge.alpha = 1f
        }
    }

    private fun stylePriorityBadge(
        badge: TextView,
        priority: String
    ) {
        val context = badge.context

        val backgroundColor: Int
        val textColor: Int

        when (priority) {
            "High" -> {
                backgroundColor =
                    context.getColor(R.color.danger_soft)
                textColor =
                    context.getColor(R.color.danger)
            }

            "Medium" -> {
                backgroundColor =
                    context.getColor(R.color.warning_soft)
                textColor =
                    context.getColor(R.color.warning)
            }

            else -> {
                backgroundColor =
                    context.getColor(R.color.primary_container)
                textColor =
                    context.getColor(R.color.primary)
            }
        }

        badge.text = priority.uppercase(Locale.getDefault())
        badge.setTextColor(textColor)

        badge.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius =
                999f
            setColor(backgroundColor)
        }
    }

    private fun categoryIconFor(category: String): Int {
        return when (category) {
            "Grocery" -> android.R.drawable.ic_menu_agenda
            "Fruits" -> android.R.drawable.ic_menu_gallery
            "Vegetables" -> android.R.drawable.ic_menu_crop
            "Drinks" -> android.R.drawable.ic_menu_today
            "Household" -> android.R.drawable.ic_menu_manage
            "Electronics" -> android.R.drawable.ic_menu_preferences
            else -> android.R.drawable.ic_menu_more
        }
    }

    private fun pressThen(
        view: View,
        action: () -> Unit
    ) {
        view.animate()
            .scaleX(0.88f)
            .scaleY(0.88f)
            .setDuration(65)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(95)
                    .withEndAction(action)
                    .start()
            }
            .start()
    }

    private fun formatMoney(value: Double): String {
        return moneyFormat.format(value)
    }
}
