package com.amiriqbalkhan.smartshoppinglist

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ShoppingDatabaseHelper(
    context: Context
) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {
        private const val DATABASE_NAME = "shopping_list.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_ITEMS = "shopping_items"

        private const val COL_ID = "id"
        private const val COL_NAME = "name"
        private const val COL_QUANTITY = "quantity"
        private const val COL_PRICE = "price"
        private const val COL_CATEGORY = "category"
        private const val COL_PRIORITY = "priority"
        private const val COL_PURCHASED = "purchased"
        private const val COL_NOTES = "notes"
        private const val COL_SHOPPING_DATE = "shopping_date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_ITEMS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_QUANTITY INTEGER NOT NULL,
                $COL_PRICE REAL NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_PRIORITY TEXT NOT NULL,
                $COL_PURCHASED INTEGER NOT NULL DEFAULT 0,
                $COL_NOTES TEXT NOT NULL DEFAULT '',
                $COL_SHOPPING_DATE TEXT NOT NULL DEFAULT ''
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            db.execSQL(
                "ALTER TABLE $TABLE_ITEMS ADD COLUMN $COL_NOTES TEXT NOT NULL DEFAULT ''"
            )
            db.execSQL(
                "ALTER TABLE $TABLE_ITEMS ADD COLUMN $COL_SHOPPING_DATE TEXT NOT NULL DEFAULT ''"
            )
        }
    }

    fun insertItem(
        name: String,
        quantity: Int,
        price: Double,
        category: String,
        priority: String,
        notes: String,
        shoppingDate: String
    ): Int {
        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_QUANTITY, quantity)
            put(COL_PRICE, price)
            put(COL_CATEGORY, category)
            put(COL_PRIORITY, priority)
            put(COL_PURCHASED, 0)
            put(COL_NOTES, notes)
            put(COL_SHOPPING_DATE, shoppingDate)
        }

        return writableDatabase.insert(
            TABLE_ITEMS,
            null,
            values
        ).toInt()
    }

    fun getAllItems(): MutableList<ShoppingItem> {
        val items = mutableListOf<ShoppingItem>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_ITEMS ORDER BY $COL_ID DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                items.add(
                    ShoppingItem(
                        id = it.getInt(it.getColumnIndexOrThrow(COL_ID)),
                        name = it.getString(it.getColumnIndexOrThrow(COL_NAME)),
                        quantity = it.getInt(it.getColumnIndexOrThrow(COL_QUANTITY)),
                        price = it.getDouble(it.getColumnIndexOrThrow(COL_PRICE)),
                        category = it.getString(it.getColumnIndexOrThrow(COL_CATEGORY)),
                        priority = it.getString(it.getColumnIndexOrThrow(COL_PRIORITY)),
                        purchased = it.getInt(
                            it.getColumnIndexOrThrow(COL_PURCHASED)
                        ) == 1,
                        notes = it.getString(
                            it.getColumnIndexOrThrow(COL_NOTES)
                        ) ?: "",
                        shoppingDate = it.getString(
                            it.getColumnIndexOrThrow(COL_SHOPPING_DATE)
                        ) ?: ""
                    )
                )
            }
        }

        return items
    }

    fun updateItem(item: ShoppingItem) {
        val values = ContentValues().apply {
            put(COL_NAME, item.name)
            put(COL_QUANTITY, item.quantity)
            put(COL_PRICE, item.price)
            put(COL_CATEGORY, item.category)
            put(COL_PRIORITY, item.priority)
            put(COL_PURCHASED, if (item.purchased) 1 else 0)
            put(COL_NOTES, item.notes)
            put(COL_SHOPPING_DATE, item.shoppingDate)
        }

        writableDatabase.update(
            TABLE_ITEMS,
            values,
            "$COL_ID = ?",
            arrayOf(item.id.toString())
        )
    }

    fun updatePurchased(
        id: Int,
        purchased: Boolean
    ) {
        val values = ContentValues().apply {
            put(COL_PURCHASED, if (purchased) 1 else 0)
        }

        writableDatabase.update(
            TABLE_ITEMS,
            values,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun deleteItem(id: Int) {
        writableDatabase.delete(
            TABLE_ITEMS,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun deletePurchasedItems() {
        writableDatabase.delete(
            TABLE_ITEMS,
            "$COL_PURCHASED = ?",
            arrayOf("1")
        )
    }

    fun deleteAllItems() {
        writableDatabase.delete(
            TABLE_ITEMS,
            null,
            null
        )
    }
}
