package id.otonota.nativeapp.domain

/** Category drives the colour coding of catalog tiles. See DESIGN.md. */
enum class ServiceCategory {
    OIL,
    TIRE,
    BATTERY,
    WASH,
    ON_SITE,
    SERVICE,
    OTHER,
}

/**
 * One entry in the service catalog ("Katalog Layanan"). Price is stored in
 * whole rupiah, never as a floating point number.
 */
data class CatalogItem(
    val id: String,
    val name: String,
    val price: Long,
    val category: ServiceCategory,
)
