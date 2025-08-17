package com.example.shoppinglist

object OfferExtractor {

    // This is a very basic regex and will likely need to be improved.
    // It looks for a sequence of characters followed by a price in the format €X.XX or €X,XX
    private val productRegex = """(.+?)\s*€?\s*(\d+[,.]\d{2})\s*€?""".toRegex(RegexOption.IGNORE_CASE)

    fun extractProducts(text: String): List<Product> {
        val products = mutableListOf<Product>()
        val lines = text.split('\n')

        for (line in lines) {
            val matchResult = productRegex.find(line)
            if (matchResult != null) {
                val name = matchResult.groupValues[1].trim()
                // Replace comma with dot for Double conversion
                val priceString = matchResult.groupValues[2].replace(',', '.')
                val price = priceString.toDoubleOrNull()

                if (name.isNotEmpty() && price != null) {
                    products.add(Product(name, price))
                }
            }
        }
        return products
    }
}
