package id.otonota.nativeapp.store

import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.ServiceCategory

/** First-run default catalog, used only when the persisted catalog key is absent. */
internal object DefaultCatalog {
    const val MAX_CASHIER_PICKS = 6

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

    val defaultCashierPickIds: List<String> = listOf(
        "oil-engine",
        "oil-gear",
        "service-light",
        "service-heavy",
        "chain-set",
        "battery",
    )
}
