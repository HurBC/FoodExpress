package org.example.products

enum class ProductCategory {
    Food,
    Drink
}

abstract class Product(
        name: String,
        price: Int,
        val category: ProductCategory,
        val preparationTime: Double
) {
    var price: Int = price
    set(newPrice) {
        field = if (newPrice < 0 ) 0 else newPrice
    }

    var name: String = name
    set(newName) {
        if (newName.isEmpty()){
            throw IllegalArgumentException("El nombre del producto no puede estar vacio")
        }

        field = newName
    }

    init {
        this.price = price
        this.name = name
    }

    abstract fun getProductPrice(): Double
}
