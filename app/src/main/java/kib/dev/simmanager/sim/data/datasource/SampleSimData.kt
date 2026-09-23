package kib.dev.simmanager.sim.data.datasource

import kib.dev.simmanager.sim.data.model.SimCardUiModel

/**
 * Preview/debug-only sample data. Referenced from:
 *  - DashboardViewModel's explicit "load sample data" action (debug builds only)
 *  - @Preview composables
 * Never wired into the real repository path.
 */
internal object SampleSimData {
    val simCards = listOf(
        SimCardUiModel(
            subId = 1,
            slotIndex = 0,
            carrierName = "Safaricom",
            isPrimary = true,
            isActive = true,
            contactsSaved = 184,
            contactsCapacity = 250,
            supportsContacts = true,
            technical = SimCardUiModel.TechnicalDetails(
                subscriptionId = 1,
                elementaryFileType = "ADN",
                maxNameLength = 20,
                maxNumberLength = 20,
                isWritable = true,
            ),
        ),
        SimCardUiModel(
            subId = 2,
            slotIndex = 1,
            carrierName = "Airtel",
            isPrimary = false,
            isActive = true,
            contactsSaved = 42,
            contactsCapacity = 200,
            supportsContacts = true,
            technical = SimCardUiModel.TechnicalDetails(
                subscriptionId = 2,
                elementaryFileType = "ADN",
                maxNameLength = 25,
                maxNumberLength = 20,
                isWritable = true,
            ),
        ),
        SimCardUiModel(
            subId = 3,
            slotIndex = 2,
            carrierName = "Holafly Global",
            isPrimary = false,
            isActive = false,
            contactsSaved = 0,
            contactsCapacity = 0,
            supportsContacts = false,
            unsupportedReason = "This eSIM profile doesn't expose a phonebook elementary file.",
            isEsim = true,
            technical = SimCardUiModel.TechnicalDetails(
                subscriptionId = 3,
                elementaryFileType = "—",
                maxNameLength = 0,
                maxNumberLength = 0,
                isWritable = false,
            ),
        ),
    )
}
