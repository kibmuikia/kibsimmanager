// sim/data/model/SimCardInfo.kt
package kib.dev.simmanager.sim.data.model

/**
 * Raw SIM card facts as read from SimPhonebookContract / IccProvider.
 * No formatting, no percent/label logic — that's the mapper's job.
 */
data class SimCardInfo(
    val subId: Int,
    val slotIndex: Int,
    val carrierName: String,
    val isPrimary: Boolean,
    val isActive: Boolean,
    val recordCount: Int,
    val maxRecordCount: Int,
    val supportsContacts: Boolean,
    val unsupportedReason: String? = null,
    val isEsim: Boolean = false,
    val elementaryFileType: String,   // "ADN" | "—"
    val nameMaxCharacterCount: Int,
    val phoneNumberMaxCharacterCount: Int,
    val isWritable: Boolean,
)
