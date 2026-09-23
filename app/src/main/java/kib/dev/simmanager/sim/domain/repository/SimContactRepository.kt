package kib.dev.simmanager.sim.domain.repository

import kib.dev.simmanager.sim.data.model.SimCardInfo

interface SimContactRepository {
    suspend fun getSimCards(): List<SimCardInfo>

    // TODO: getContacts(subId), saveContact(...), deleteContact(...), etc.
    // left out here since GetSimCardsUseCase is the only consumer right now
}
