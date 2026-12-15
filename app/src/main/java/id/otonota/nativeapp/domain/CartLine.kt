package id.otonota.nativeapp.domain

/**
 * One row of "Rincian Layanan" on the receipt being built. A line always has a
 * positive quantity; decrementing to zero removes it from the cart.
 */
data class CartLine(
    val item: CatalogItem,
    val quantity: Int,
    val unitPrice: Long = item.price,
) {
    val subtotal: Long get() = unitPrice * quantity

    fun withQuantity(newQuantity: Int): CartLine = copy(quantity = newQuantity)
}
