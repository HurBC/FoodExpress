package org.example

import OrderState
import org.example.products.Product

class Order(val products: List<Pair<Product, Int>>, val clientType: ClientType) {
    var appliedIVA = 0.0
    var appliedDiscount = 0.0
    var subTotal = 0.0
    var totalPrice = 0.0
    var orderStatus: OrderState = OrderState.InPreparation

    fun getOrderState(): String {
        return when (this.orderStatus) {
            is OrderState.Error -> "Error"
            is OrderState.Pending -> "Pendiente"
            is OrderState.InPreparation -> "En preparacion"
            is OrderState.ReadyToWithdraw -> "Finalizado"
        }
    }

    init {
        this.products.forEach { subTotal += (it.first.getProductPrice() * it.second) }

        val clientTypeDiscount =
                when (this.clientType) {
                    ClientType.Vip -> 0.1
                    ClientType.Premium -> 0.15
                    ClientType.Regular -> 0.05
                }

        appliedDiscount = subTotal * clientTypeDiscount

        val subTotalWithDiscount = subTotal - appliedDiscount

        appliedIVA = subTotalWithDiscount * (IVA - 1)

        totalPrice = subTotalWithDiscount + appliedIVA
    }
}
