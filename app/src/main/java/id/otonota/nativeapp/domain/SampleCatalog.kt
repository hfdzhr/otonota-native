package id.otonota.nativeapp.domain

/**
 * Temporary in-memory catalog so the cashier screen can be built and reviewed
 * before the DataStore-backed catalog lands. Replaced by CatalogRepository in
 * the persistence ticket; do not reference this from other features.
 */
object SampleCatalog {

    val items: List<CatalogItem> = listOf(
        CatalogItem("oil-engine", "Ganti Oli Mesin", 55_000, ServiceCategory.OIL),
        CatalogItem("oil-gear", "Ganti Oli Gardan", 20_000, ServiceCategory.OIL),
        CatalogItem("service-light", "Servis Ringan", 50_000, ServiceCategory.SERVICE),
        CatalogItem("service-heavy", "Servis Besar", 150_000, ServiceCategory.SERVICE),
        CatalogItem("chain-set", "Set Rantai dan Gir", 95_000, ServiceCategory.SERVICE),
        CatalogItem("tire-patch", "Tambal Ban Tubeless", 25_000, ServiceCategory.TIRE),
        CatalogItem("tire-rear", "Ganti Ban Belakang", 180_000, ServiceCategory.TIRE),
        CatalogItem("battery", "Ganti Aki Kering", 250_000, ServiceCategory.BATTERY),
        CatalogItem("wash", "Cuci Motor", 15_000, ServiceCategory.WASH),
        CatalogItem("on-site", "Servis Panggilan", 35_000, ServiceCategory.ON_SITE),
    )
}
