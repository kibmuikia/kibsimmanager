package kib.dev.simmanager.sim.domain.usecase

import kib.dev.simmanager.sim.data.model.SimCardInfo
import kib.dev.simmanager.sim.domain.repository.SimContactRepository
import javax.inject.Inject

/**
 * Returns the device's SIM cards as-is from the repository. Deliberately
 * does nothing else: no percent-full math, no plain-English strings, no
 * sample-data fallback. Those are presentation-layer concerns — see
 * SimCardInfo.toUiModel() and DashboardViewModel's sample-data path.
 */
class GetSimCardsUseCase @Inject constructor(
    private val repository: SimContactRepository,
) {
    suspend operator fun invoke(): List<SimCardInfo> = repository.getSimCards()
}
