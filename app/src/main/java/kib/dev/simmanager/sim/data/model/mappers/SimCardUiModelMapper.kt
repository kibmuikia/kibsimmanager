package kib.dev.simmanager.sim.data.model.mappers

import kib.dev.simmanager.sim.data.model.SimCardInfo
import kib.dev.simmanager.sim.data.model.SimCardUiModel

/**
 * domain (SimCardInfo) -> presentation (SimCardUiModel).
 * All formatting/derived-value logic (percentFull, technical-details shape)
 * belongs here, not in the use case and not in the ViewModel.
 */
fun SimCardInfo.toUiModel(): SimCardUiModel = SimCardUiModel(
    subId = subId,
    slotIndex = slotIndex,
    carrierName = carrierName,
    isPrimary = isPrimary,
    isActive = isActive,
    contactsSaved = recordCount,
    contactsCapacity = maxRecordCount,
    supportsContacts = supportsContacts,
    unsupportedReason = unsupportedReason,
    isEsim = isEsim,
    technical = SimCardUiModel.TechnicalDetails(
        subscriptionId = subId,
        elementaryFileType = elementaryFileType,
        maxNameLength = nameMaxCharacterCount,
        maxNumberLength = phoneNumberMaxCharacterCount,
        isWritable = isWritable,
    ),
)

fun List<SimCardInfo>.toUiModels(): List<SimCardUiModel> = map { it.toUiModel() }