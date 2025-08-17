package com.example.shoppinglist

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "shopping.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_SHOPPING_LIST = "shopping_list"
        const val COLUMN_ID = "_id"
        const val COLUMN_ITEM_NAME = "item_name"

        const val TABLE_PRODUCTS = "products"
        const val COLUMN_PRODUCT_NAME = "product_name"
        const val COLUMN_PRODUCT_PRICE = "product_price"
        const val COLUMN_PRODUCT_OFFER = "product_offer"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createShoppingListTable = "CREATE TABLE $TABLE_SHOPPING_LIST (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_ITEM_NAME TEXT NOT NULL);"
        db?.execSQL(createShoppingListTable)

        val createProductsTable = "CREATE TABLE $TABLE_PRODUCTS (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_PRODUCT_NAME TEXT NOT NULL," +
                "$COLUMN_PRODUCT_PRICE REAL NOT NULL," +
                "$COLUMN_PRODUCT_OFFER TEXT);"
        db?.execSQL(createProductsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_SHOPPING_LIST")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        onCreate(db)
    }
}
