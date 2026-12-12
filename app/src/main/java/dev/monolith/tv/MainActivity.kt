package dev.monolith.tv

import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.lifecycleScope
import androidx.tv.material3.MaterialTheme
import dev.monolith.tv.catalog.AppCatalog
import dev.monolith.tv.catalog.CatalogSnapshot
import dev.monolith.tv.catalog.LauncherOptions
import dev.monolith.tv.catalog.TvApp
import dev.monolith.tv.storage.FavoritesStore
import dev.monolith.tv.storage.LauncherOptionsStore
import dev.monolith.tv.ui.LauncherScreen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private lateinit var catalog: AppCatalog
    private lateinit var favoritesStore: FavoritesStore
    private lateinit var optionsStore: LauncherOptionsStore
    private var catalogJob: Job? = null

    private val snapshot = mutableStateOf(CatalogSnapshot<TvApp>())
    private var observingPackages = false
    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (!observingPackages || intent.data?.scheme != "package") return
            // An update has a final PACKAGE_REPLACED event; avoid transient removal.
            if (intent.action == Intent.ACTION_PACKAGE_REMOVED &&
                intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return
            if (intent.action == Intent.ACTION_PACKAGE_ADDED ||
                intent.action == Intent.ACTION_PACKAGE_REMOVED ||
                intent.action == Intent.ACTION_PACKAGE_CHANGED ||
                intent.action == Intent.ACTION_PACKAGE_REPLACED) {
                refreshCatalog(debounce = true)
            }
        }
    }
    private val favorites = mutableStateOf<Set<String>>(emptySet())
    private val options = mutableStateOf(LauncherOptions())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        catalog = AppCatalog(this)
        favoritesStore = FavoritesStore(this)
        optionsStore = LauncherOptionsStore(this)
        favorites.value = favoritesStore.load()
        options.value = optionsStore.load()

        setContent {
            MaterialTheme {
                LauncherScreen(
                    apps = snapshot.value.apps,
                    favoritePackages = favorites.value,
                    loading = snapshot.value.loading,
                    catalogError = snapshot.value.failed,
                    options = options.value,
                    onLaunch = ::launchApp,
                    onToggleFavorite = { pkg ->
                        favorites.value = favoritesStore.toggle(pkg)
                    },
                    onOptionsChange = { updated ->
                        optionsStore.save(updated)
                        options.value = updated
                    },
                    onOpenAndroidSettings = ::openAndroidSettings,
                    onOpenHomeSettings = ::openHomeSettings
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        observePackageChanges()
        refreshCatalog()
    }

    override fun onPause() {
        observingPackages = false
        // A failed registration is not paired with an unregister call.
        if (receiverRegistered) {
            unregisterReceiver(packageReceiver)
            receiverRegistered = false
        }
        catalogJob?.cancel()
        super.onPause()
    }

    private var receiverRegistered = false

    @Suppress("DEPRECATION")
    private fun observePackageChanges() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(packageReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(packageReceiver, filter)
            }
            receiverRegistered = true
            observingPackages = true
        } catch (_: SecurityException) {
            // OEM registration restrictions must not prevent the resume refresh.
        }
    }

    private fun refreshCatalog(debounce: Boolean = false) {
        catalogJob?.cancel()
        snapshot.value = snapshot.value.refreshing()
        catalogJob = lifecycleScope.launch {
            if (debounce) delay(250)
            val result = try {
                withContext(Dispatchers.IO) { catalog.list() }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: RuntimeException) {
                null
            }

            snapshot.value = snapshot.value.completed(result)
        }
    }

    private fun launchApp(app: TvApp) {
        try {
            startActivity(
                Intent(Intent.ACTION_MAIN)
                    .setComponent(app.component)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            )
        } catch (_: ActivityNotFoundException) {
            notifyUnavailable()
        } catch (_: SecurityException) {
            notifyUnavailable()
        }
    }

    private fun notifyUnavailable() {
        Toast.makeText(this, R.string.app_unavailable, Toast.LENGTH_SHORT).show()
        refreshCatalog()
    }

    private fun openAndroidSettings() {
        if (!tryOpenSettings(Settings.ACTION_SETTINGS)) {
            Toast.makeText(this, R.string.settings_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    private fun openHomeSettings() {
        if (!openHomeSelection(::tryOpenSettings)) {
            Toast.makeText(this, R.string.settings_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    private fun tryOpenSettings(action: String): Boolean = try {
        startActivity(Intent(action))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
