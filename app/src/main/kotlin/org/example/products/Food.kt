package org.example.products;

class Food(
    name: String, 
    price: Int,
    preparationTime: Double,
    val isPremium: Boolean
) : Product(name, price, ProductCategory.Food, preparationTime) {

    override fun getProductPrice(): Double { 
        return this.price.toDouble()
     }
    
}
