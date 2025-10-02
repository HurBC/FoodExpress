package org.example.products

enum class DrinkSize {
    Small,
    Medium,
    Big
}

class Drink(name: String, price: Int, preparationTime: Double, val size: DrinkSize) :
        Product(name, price, ProductCategory.Drink, preparationTime) {

    override fun getProductPrice(): Double {
        val aditionalCost = when(this.size) {
            DrinkSize.Small -> 1.0
            DrinkSize.Medium -> 1.15
            DrinkSize.Big -> 1.3
        }

        return this.price * aditionalCost
    }
}
