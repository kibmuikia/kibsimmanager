package kib.dev.simmanager.sim.data.model

data class SimCardUiModel(
    val subId: Int,
    val slotIndex: Int,
    val carrierName: String,
    val isPrimary: Boolean,
    val isActive: Boolean,
    val contactsSaved: Int,
    val contactsCapacity: Int,
    val supportsContacts: Boolean,
    val unsupportedReason: String? = null,
    val isEsim: Boolean = false,
    // Geek Mode / technical details — never shown by default
    val technical: TechnicalDetails,
) {
    val percentFull: Int
        get() = if (contactsCapacity == 0) 0
        else ((contactsSaved.toFloat() / contactsCapacity) * 100).toInt()

    data class TechnicalDetails(
        val subscriptionId: Int,
        val elementaryFileType: String, // "ADN"
        val maxNameLength: Int,
        val maxNumberLength: Int,
        val isWritable: Boolean,
    )
}