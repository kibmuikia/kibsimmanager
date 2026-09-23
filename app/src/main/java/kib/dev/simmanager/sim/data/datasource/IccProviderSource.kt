package kib.dev.simmanager.sim.data.datasource

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kib.dev.simmanager.sim.data.model.SimCardInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fallback for API < 31 or OEMs that break SimPhonebookContract.
 * content://icc/adn is single-SIM (no subId), hidden but functional.
 * Limits aren't exposed — probe-and-cache (insert/delete test) is the
 * known approach; stubbed here pending that probing logic.
 */
@Singleton
class IccProviderSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun getSimCards(): List<SimCardInfo> = withContext(Dispatchers.IO) {
        val uri = android.net.Uri.parse("content://icc/adn")
        val count = runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { it.count } ?: 0
        }.getOrDefault(0)

        if (count == 0 && !uriExists(uri)) return@withContext emptyList()

        listOf(
            SimCardInfo(
                subId = -1, // legacy path has no subId
                slotIndex = 0,
                carrierName = "SIM card",
                isPrimary = true,
                isActive = true,
                recordCount = count,
                maxRecordCount = LEGACY_ASSUMED_CAPACITY, // TODO: replace with cached probe result
                supportsContacts = true,
                elementaryFileType = "ADN",
                nameMaxCharacterCount = LEGACY_ASSUMED_NAME_MAX, // TODO: probe
                phoneNumberMaxCharacterCount = LEGACY_ASSUMED_NUMBER_MAX, // TODO: probe
                isWritable = true,
            )
        )
    }

    private fun uriExists(uri: android.net.Uri): Boolean =
        runCatching { context.contentResolver.query(uri, null, null, null, null)?.use { true } ?: false }
            .getOrDefault(false)

    private companion object {
        const val LEGACY_ASSUMED_CAPACITY = 250
        const val LEGACY_ASSUMED_NAME_MAX = 20
        const val LEGACY_ASSUMED_NUMBER_MAX = 20
    }
}
