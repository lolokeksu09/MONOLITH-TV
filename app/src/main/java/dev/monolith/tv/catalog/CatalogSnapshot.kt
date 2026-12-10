package dev.monolith.tv.catalog

/** A failed enumeration is not an authoritative empty catalog. */
internal data class CatalogSnapshot<T>(
    val apps: List<T> = emptyList(),
    val loading: Boolean = true,
    val failed: Boolean = false
) {
    fun refreshing(): CatalogSnapshot<T> = copy(loading = apps.isEmpty())

    fun completed(result: List<T>?): CatalogSnapshot<T> =
        if (result == null) copy(loading = false, failed = true)
        else CatalogSnapshot(apps = result, loading = false, failed = false)
}
