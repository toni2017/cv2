package com.example.shoppinglist

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase

class ShoppingDataSource(context: Context) {

    private val dbHelper = DatabaseHelper(context)
    private lateinit var database: SQLiteDatabase

    fun open() {
        database = dbHelper.writableDatabase
    }

    fun close() {
        dbHelper.close()
    }

    fun addShoppingListItem(item: String) {
        val values = ContentValues()
        values.put(DatabaseHelper.COLUMN_ITEM_NAME, item)
        database.insert(DatabaseHelper.TABLE_SHOPPING_LIST, null, values)
    }

    fun deleteShoppingListItem(item: String) {
        database.delete(DatabaseHelper.TABLE_SHOPPING_LIST, "${DatabaseHelper.COLUMN_ITEM_NAME} = ?", arrayOf(item))
    }

    fun getAllShoppingListItems(): List<String> {
        val items = mutableListOf<String>()
        val cursor = database.query(DatabaseHelper.TABLE_SHOPPING_LIST,
            arrayOf(DatabaseHelper.COLUMN_ITEM_NAME), null, null, null, null, null)
        cursor.use {
            while (it.moveToNext()) {
                items.add(it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ITEM_NAME)))
            }
        }
        return items
    }

    fun addProduct(product: Product) {
        val values = ContentValues()
        values.put(DatabaseHelper.COLUMN_PRODUCT_NAME, product.name)
        values.put(DatabaseHelper.COLUMN_PRODUCT_PRICE, product.price)
        values.put(DatabaseHelper.COLUMN_PRODUCT_OFFER, product.offer)
        database.insert(DatabaseHelper.TABLE_PRODUCTS, null, values)
    }

    fun clearProducts() {
        database.delete(DatabaseHelper.TABLE_PRODUCTS, null, null)
    }

    fun getAllProducts(): List<Product> {
        val products = mutableListOf<Product>()
        val cursor = database.query(DatabaseHelper.TABLE_PRODUCTS,
            arrayOf(DatabaseHelper.COLUMN_PRODUCT_NAME, DatabaseHelper.COLUMN_PRODUCT_PRICE, DatabaseHelper.COLUMN_PRODUCT_OFFER),
            null, null, null, null, null)
        cursor.use {
            while (it.moveToNext()) {
                val name = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_NAME))
                val price = it.getDouble(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_PRICE))
                val offer = it.getString(it.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRODUCT_OFFER))
                products.add(Product(name, price, offer))
            }
        }
        return products
    }
}
