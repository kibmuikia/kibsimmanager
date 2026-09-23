package kib.dev.simmanager.sim.data.repository

import android.os.Build
import kib.dev.simmanager.sim.data.datasource.IccProviderSource
import kib.dev.simmanager.sim.data.datasource.SimPhonebookSource
import kib.dev.simmanager.sim.data.model.SimCardInfo
import kib.dev.simmanager.sim.domain.repository.SimContactRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SimContactRepositoryImpl @Inject constructor(
    private val simPhonebookSource: SimPhonebookSource,
    private val iccProviderSource: IccProviderSource,
) : SimContactRepository {

    override suspend fun getSimCards(): List<SimCardInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { simPhonebookSource.getSimCards() }
                .getOrElse { iccProviderSource.getSimCards() } // OEM breaks contract -> fallback
        } else {
            iccProviderSource.getSimCards()
        }
    }
}
