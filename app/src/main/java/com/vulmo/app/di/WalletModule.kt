package com.vulmo.app.di

import com.vulmo.app.data.wallet.ComingSoonWalletProvider
import com.vulmo.app.data.wallet.WalletProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds the wallet seam to the not-yet-live default. Swap to a licensed-partner adapter here. */
@Module
@InstallIn(SingletonComponent::class)
abstract class WalletModule {
    @Binds
    @Singleton
    abstract fun bindWalletProvider(impl: ComingSoonWalletProvider): WalletProvider
}
