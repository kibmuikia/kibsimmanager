package kib.dev.simmanager.sim.data.datasource

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.SimPhonebookContract
import android.telephony.SubscriptionManager
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kib.dev.simmanager.sim.data.model.SimCardInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * API 31+ path via the public SimPhonebookContract ContentProvider.
 * Reads ElementaryFiles metadata per-subscription — no probing needed.
 */
@Singleton
@RequiresApi(31)
class SimPhonebookSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val subscriptionManager: SubscriptionManager,
) {
    @RequiresPermission(Manifest.permission.READ_PHONE_STATE)
    suspend fun getSimCards(): List<SimCardInfo> = withContext(Dispatchers.IO) {
        if (!hasReadPhoneState()) {
            // Permission gate screen should prevent this, but a user can revoke
            // it from system Settings mid-session — fail soft, not with a crash.
            return@withContext emptyList()
        }

        val activeSubs = runCatching { subscriptionManager.activeSubscriptionInfoList }
            .getOrNull().orEmpty()

        activeSubs.mapIndexed { index, subInfo ->
            val efUri = SimPhonebookContract.ElementaryFiles.getContentUri(
                subInfo.subscriptionId,
                SimPhonebookContract.ElementaryFiles.EF_ADN,
            )
            context.contentResolver.query(efUri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val recordCount = cursor.getColumnIndex(SimPhonebookContract.ElementaryFiles.RECORD_COUNT)
                        .let { if (it >= 0) cursor.getInt(it) else 0 }
                    val maxRecordCount = cursor.getColumnIndex(SimPhonebookContract.ElementaryFiles.MAX_RECORD_COUNT)
                        .let { if (it >= 0) cursor.getInt(it) else 0 }
                    val nameMax = cursor.getColumnIndex(SimPhonebookContract.ElementaryFiles.NAME_MAX_LENGTH)
                        .let { if (it >= 0) cursor.getInt(it) else 20 }
                    val numberMax = cursor.getColumnIndex(SimPhonebookContract.ElementaryFiles.PHONE_NUMBER_MAX_LENGTH)
                        .let { if (it >= 0) cursor.getInt(it) else 20 }

                    SimCardInfo(
                        subId = subInfo.subscriptionId,
                        slotIndex = subInfo.simSlotIndex,
                        carrierName = subInfo.carrierName?.toString() ?: "SIM ${index + 1}",
                        isPrimary = index == 0,
                        isActive = true,
                        recordCount = recordCount,
                        maxRecordCount = maxRecordCount,
                        supportsContacts = maxRecordCount > 0,
                        unsupportedReason = if (maxRecordCount == 0)
                            "This SIM doesn't expose a phonebook elementary file." else null,
                        isEsim = subInfo.isEmbedded,
                        elementaryFileType = "ADN",
                        nameMaxCharacterCount = nameMax,
                        phoneNumberMaxCharacterCount = numberMax,
                        isWritable = maxRecordCount > 0,
                    )
                } else null
            } ?: SimCardInfo(
                subId = subInfo.subscriptionId,
                slotIndex = subInfo.simSlotIndex,
                carrierName = subInfo.carrierName?.toString() ?: "SIM ${index + 1}",
                isPrimary = index == 0,
                isActive = true,
                recordCount = 0,
                maxRecordCount = 0,
                supportsContacts = false,
                unsupportedReason = "This SIM doesn't support saved contacts.",
                isEsim = subInfo.isEmbedded,
                elementaryFileType = "—",
                nameMaxCharacterCount = 0,
                phoneNumberMaxCharacterCount = 0,
                isWritable = false,
            )
        }
    }

    private fun hasReadPhoneState(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE,
        ) == PackageManager.PERMISSION_GRANTED
}
