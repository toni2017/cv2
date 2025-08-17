package com.example.shoppinglist

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var shoppingListView: ListView
    private lateinit var addItemButton: Button
    private lateinit var selectPdfButton: Button
    private lateinit var compareButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var shoppingList: ArrayList<String>
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var dataSource: ShoppingDataSource
    private var productsAvailable = false

    companion object {
        private const val PDF_SELECTION_CODE = 99
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dataSource = ShoppingDataSource(this)
        dataSource.open()

        shoppingListView = findViewById(R.id.shopping_list_view)
        addItemButton = findViewById(R.id.add_item_button)
        selectPdfButton = findViewById(R.id.select_pdf_button)
        compareButton = findViewById(R.id.compare_button)
        progressBar = findViewById(R.id.progress_bar)

        shoppingList = ArrayList(dataSource.getAllShoppingListItems())
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, shoppingList)
        shoppingListView.adapter = adapter

        addItemButton.setOnClickListener {
            showAddItemDialog()
        }

        selectPdfButton.setOnClickListener {
            selectPdf()
        }

        compareButton.setOnClickListener {
            if (productsAvailable) {
                val intent = Intent(this, ComparisonActivity::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Please select a PDF with products first.", Toast.LENGTH_SHORT).show()
            }
        }

        shoppingListView.setOnItemLongClickListener { _, _, position, _ ->
            showDeleteItemDialog(position)
            true
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        dataSource.close()
    }

    private fun selectPdf() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "application/pdf"
        startActivityForResult(intent, PDF_SELECTION_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PDF_SELECTION_CODE && resultCode == Activity.RESULT_OK && data != null) {
            data.data?.let { uri ->
                progressBar.visibility = View.VISIBLE
                Thread {
                    val extractedText = PdfParser.getTextFromPdf(uri, contentResolver)
                    val products = OfferExtractor.extractProducts(extractedText)
                    dataSource.clearProducts()
                    products.forEach { dataSource.addProduct(it) }
                    productsAvailable = products.isNotEmpty()
                    runOnUiThread {
                        progressBar.visibility = View.GONE
                        Toast.makeText(this, "Found and saved ${products.size} products.", Toast.LENGTH_LONG).show()
                    }
                }.start()
            }
        }
    }

    private fun showAddItemDialog() {
        val editText = EditText(this)
        AlertDialog.Builder(this)
            .setTitle("Add Item")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val item = editText.text.toString()
                if (item.isNotEmpty()) {
                    dataSource.addShoppingListItem(item)
                    shoppingList.add(item)
                    adapter.notifyDataSetChanged()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteItemDialog(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Item")
            .setMessage("Are you sure you want to delete this item?")
            .setPositiveButton("Delete") { _, _ ->
                val item = shoppingList[position]
                dataSource.deleteShoppingListItem(item)
                shoppingList.removeAt(position)
                adapter.notifyDataSetChanged()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
