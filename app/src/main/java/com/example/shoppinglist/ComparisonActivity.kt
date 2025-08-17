package com.example.shoppinglist

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class ComparisonActivity : AppCompatActivity() {

    private lateinit var comparisonListView: ListView
    private lateinit var dataSource: ShoppingDataSource

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comparison)

        comparisonListView = findViewById(R.id.comparison_list_view)
        dataSource = ShoppingDataSource(this)
        dataSource.open()

        val shoppingList = dataSource.getAllShoppingListItems()
        val products = dataSource.getAllProducts()
        val results = mutableListOf<String>()

        for (item in shoppingList) {
            val matchingProducts = products.filter { it.name.contains(item, ignoreCase = true) }
            if (matchingProducts.isNotEmpty()) {
                results.add("Found matches for: $item")
                for (product in matchingProducts) {
                    results.add("  - ${product.name}: €${product.price}")
                }
            }
        }

        if(results.isEmpty()){
            results.add("No matches found")
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, results)
        comparisonListView.adapter = adapter
    }

    override fun onDestroy() {
        super.onDestroy()
        dataSource.close()
    }
}
