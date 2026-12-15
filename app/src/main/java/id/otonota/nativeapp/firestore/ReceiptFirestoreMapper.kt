package id.otonota.nativeapp.firestore

import id.otonota.nativeapp.domain.Receipt
import id.otonota.nativeapp.domain.ReceiptItem
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * Maps between [Receipt] domain models and the shared Flutter Firestore
 * document shape (`receipts` collection, ADR-0003).
 */
internal object ReceiptFirestoreMapper {
    const val COLLECTION_RECEIPTS = "receipts"
    const val FIELD_ID = "id"
    const val FIELD_CREATED_AT = "createdAt"
    const val FIELD_CUSTOMER_NAME = "customerName"
    const val FIELD_PLATE_NUMBER = "plateNumber"
    const val FIELD_VEHICLE_MODEL = "vehicleModel"
    const val FIELD_ITEMS = "items"
    const val FIELD_ITEM_NAME = "name"
    const val FIELD_ITEM_PRICE = "price"
    const val FIELD_ITEM_QTY = "qty"
    const val FIELD_TOTAL_AMOUNT = "totalAmount"
    const val FIELD_PAID_AMOUNT = "paidAmount"
    const val FIELD_CHANGE_AMOUNT = "changeAmount"

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    fun toDocumentMap(receipt: Receipt): Map<String, Any?> = linkedMapOf(
        FIELD_ID to receipt.id,
        FIELD_CREATED_AT to isoFormatter.format(receipt.createdAt),
        FIELD_CUSTOMER_NAME to receipt.customerName,
        FIELD_PLATE_NUMBER to receipt.plateNumber,
        FIELD_VEHICLE_MODEL to receipt.vehicleModel,
        FIELD_ITEMS to receipt.items.map { item ->
            mapOf(
                FIELD_ITEM_NAME to item.name,
                FIELD_ITEM_PRICE to item.price,
                FIELD_ITEM_QTY to item.qty,
            )
        },
        FIELD_TOTAL_AMOUNT to receipt.totalAmount,
        FIELD_PAID_AMOUNT to null,
        FIELD_CHANGE_AMOUNT to null,
    )

    fun fromDocumentMap(documentId: String, data: Map<String, Any?>): Receipt? {
        val createdAtRaw = (data[FIELD_CREATED_AT] as? String)?.trim().orEmpty()
        if (createdAtRaw.isEmpty()) return null
        val createdAt = parseIsoDateTime(createdAtRaw) ?: return null

        val rawItems = data[FIELD_ITEMS] as? List<*> ?: emptyList<Any?>()
        val items = rawItems.mapNotNull(::parseItem)
        val totalAmount = (data[FIELD_TOTAL_AMOUNT] as? Number)?.toLong()
            ?: items.sumOf { it.subtotal }
        val id = (data[FIELD_ID] as? String)?.takeIf { it.isNotBlank() } ?: documentId

        return Receipt(
            id = id,
            createdAt = createdAt,
            items = items,
            totalAmount = totalAmount,
            customerName = (data[FIELD_CUSTOMER_NAME] as? String)?.trim()?.ifEmpty { null },
            plateNumber = (data[FIELD_PLATE_NUMBER] as? String)?.trim()?.ifEmpty { null },
            vehicleModel = (data[FIELD_VEHICLE_MODEL] as? String)?.trim()?.ifEmpty { null },
        )
    }

    fun monthBounds(month: YearMonth): Pair<String, String> {
        val start = isoFormatter.format(month.atDay(1).atStartOfDay())
        val end = isoFormatter.format(month.plusMonths(1).atDay(1).atStartOfDay())
        return start to end
    }

    private fun parseItem(raw: Any?): ReceiptItem? {
        val map = raw as? Map<*, *> ?: return null
        val name = map[FIELD_ITEM_NAME] as? String ?: return null
        val price = (map[FIELD_ITEM_PRICE] as? Number)?.toLong() ?: return null
        val qty = (map[FIELD_ITEM_QTY] as? Number)?.toInt() ?: return null
        return ReceiptItem(name = name, price = price, qty = qty)
    }

    private fun parseIsoDateTime(raw: String): LocalDateTime? = try {
        LocalDateTime.parse(raw, isoFormatter)
    } catch (_: DateTimeParseException) {
        try {
            OffsetDateTime.parse(raw).toLocalDateTime()
        } catch (_: DateTimeParseException) {
            null
        }
    }
}
