package org.example

import java.text.DecimalFormat
import kotlin.collections.slice
import kotlin.text.lowercase
import org.example.products.*
import kotlinx.coroutines.*
import OrderState

const val IVA = 1.19

enum class ClientType {
    Vip,
    Regular,
    Premium
}

fun getExtraData(product: Product): String {
    return when (product) {
        is Drink ->
                when (product.size) {
                    DrinkSize.Small -> "Pequeño"
                    DrinkSize.Medium -> "Mediano"
                    DrinkSize.Big -> "Grande"
                }
        is Food -> if (product.isPremium) "Premiun" else ""
        else -> ""
    }
}

fun main() = runBlocking {
    val products =
            listOf(
                    Food("Hamburguesa Clásica", 8990, 16.0, false),
                    Food("Salmón Grillado", 15990, 9.0, true),
                    Drink("Coca Cola", 1990, 3.0, DrinkSize.Medium),
                    Drink("Jugo Natural", 2990, 3.0, DrinkSize.Big),
            )

    println("===SISTEMA FOODEXPRESS===")

    val formatter = DecimalFormat("\$#,###")

    products.withIndex().forEach { (index, product) ->
        val extraData = getExtraData(product)

        var message = StringBuilder()

        message.append("${index.inc()}. ${product.name}")

        if (!extraData.isEmpty()) {
            message.append(" ($extraData)")
        }

        message.append(" - ${formatter.format(product.getProductPrice())}")

        println(message)
    }

    var productSelection: List<Int>? = null

    var isValid = true

    while (isValid) {
        print("Seleccione productos (Los numeros se deben separar por coma Ej: 1,2,3)")

        val productsResponse = readLine()

        println()

        try {
            productSelection =
                    productsResponse?.split(",")?.map { it.trim().toInt().dec() }?.sorted()

            val isAnySelectionOutOfIndex = productSelection!!.any { it > (products.size - 1) }

            if (isAnySelectionOutOfIndex) {
                throw IndexOutOfBoundsException(
                        "Por favor, elige una opcion valida (Solo de 1 a 4)"
                )
            }

            isValid = false
        } catch (e: NumberFormatException) {
            println("Por favor, ingrese un valor valido")
        } catch (e: IndexOutOfBoundsException) {
            println(e.message)
        }
    }

    var selectedProducts = mutableListOf<Pair<Product, Int>>()

    productSelection?.toSet()?.forEach {
        val firstIndex = productSelection.indexOf(it)
        val lastIndex = productSelection.lastIndexOf(it)

        val productCount = productSelection.slice(firstIndex..lastIndex).size

        val productCountPair = Pair(products.get(it), productCount)

        selectedProducts.add(productCountPair)
    }

    isValid = true

    var clientType = ClientType.Regular

    while (isValid) {
        print("Seleccione tipo de cliente (regular/vip/premiun)")

        var clientTypeResponse = readLine()

        println()

        try {
            if (clientTypeResponse == null) {
                throw NullPointerException("El cliente no puede ser nulo")
            }

            if (clientTypeResponse.isEmpty()) {
                throw IllegalArgumentException("Por favor, ingrese un valor valido")
            }

            clientTypeResponse = clientTypeResponse.lowercase()

            clientType =
                    when (clientTypeResponse) {
                        "vip" -> ClientType.Vip
                        "regular" -> ClientType.Regular
                        "premium" -> ClientType.Premium
                        else ->
                                throw IllegalArgumentException(
                                        "El cliente debe ser una opcion valida (vip/regular/premium)"
                                )
                    }

            isValid = false
        } catch (e: Exception) {
            println(e.message)
        }
    }

    val order = Order(selectedProducts, clientType)

    println("Procesando pedido...")

    val job = launch {
        println("Estado: ${order.getOrderState()}")

        delay(3000L)

        order.orderStatus = OrderState.ReadyToWithdraw
    }

    job.join()

    println("===RESUMEN DEL PEDIDO===")

    selectedProducts.forEach {
        val extraData = getExtraData(it.first)

        var message = StringBuilder()

        message.append("- ${it.first.name}")

        if (it.second > 1) {
            message.append(" X${it.second}")
        }

        if (!extraData.isEmpty()) {
            message.append(" ($extraData)")
        }

        message.append(": ${formatter.format(it.first.getProductPrice() * it.second)}")

        println(message)
    }

    println("Subtotal: ${formatter.format(order.subTotal)}")
    println("Descuento $clientType: ${formatter.format(order.appliedDiscount)}")
    println("IVA (19%): ${formatter.format(order.appliedIVA)}")
    println("TOTAL: ${formatter.format(order.totalPrice)}")

    println("Estado: ${order.getOrderState()}")
}
