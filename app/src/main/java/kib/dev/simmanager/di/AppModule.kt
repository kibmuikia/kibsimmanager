package kib.dev.simmanager.di

import android.content.Context
import android.telephony.SubscriptionManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kib.dev.simmanager.sim.data.repository.SimContactRepositoryImpl
import kib.dev.simmanager.sim.domain.repository.SimContactRepository
import javax.inject.Singleton

/**
 * Bindings module: interface -> implementation. Object graph for concrete
 * classes with @Inject constructors (SimPhonebookSource, IccProviderSource,
 * SimContactRepositoryImpl, all use cases) needs no entry here — Hilt
 * constructs those directly. Only interfaces and framework types
 * (Context-derived system services) need explicit wiring.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindsModule {

    @Binds
    @Singleton
    abstract fun bindSimContactRepository(
        impl: SimContactRepositoryImpl,
    ): SimContactRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppProvidesModule {

    @Provides
    @Singleton
    fun provideSubscriptionManager(
        @ApplicationContext context: Context,
    ): SubscriptionManager =
        context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
}
