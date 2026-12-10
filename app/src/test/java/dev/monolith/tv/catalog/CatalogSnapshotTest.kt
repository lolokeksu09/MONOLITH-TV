package dev.monolith.tv.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogSnapshotTest {
    @Test
    fun firstFailureIsDifferentFromEmptySuccess() {
        val initial = CatalogSnapshot<String>()
        val failed = initial.completed(null)
        val empty = initial.completed(emptyList())
        assertTrue(failed.failed)
        assertFalse(failed.loading)
        assertFalse(empty.failed)
        assertFalse(empty.loading)
        assertEquals(emptyList<String>(), failed.apps)
    }

    @Test
    fun failureKeepsPreviouslyDiscoveredApps() {
        val previous = CatalogSnapshot<String>().completed(listOf("tv", "video"))
        val refreshing = previous.refreshing()
        assertFalse(refreshing.loading)
        assertEquals(previous.apps, refreshing.apps)
        val failed = refreshing.completed(null)
        assertTrue(failed.failed)
        assertEquals(previous.apps, failed.apps)
    }

    @Test
    fun successfulRetryClearsFailureAndRemovesUninstalledApps() {
        val failed = CatalogSnapshot<String>().completed(listOf("tv", "video")).completed(null)
        val recovered = failed.refreshing().completed(listOf("tv"))
        assertEquals(listOf("tv"), recovered.apps)
        assertFalse(recovered.failed)
        assertFalse(recovered.loading)
        assertTrue(recovered.completed(emptyList()).apps.isEmpty())
    }

    @Test
    fun refreshWithoutCachedAppsShowsLoading() {
        val failed = CatalogSnapshot<String>().completed(null)
        assertTrue(failed.refreshing().loading)
    }
}
