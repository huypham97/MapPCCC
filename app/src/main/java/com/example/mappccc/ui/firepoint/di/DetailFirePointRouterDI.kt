package com.example.mappccc.ui.firepoint.di

import com.example.mappccc.ui.firepoint.router.DetailFirePointRouter
import com.example.mappccc.ui.firepoint.router.DetailFirePointRouterImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class DetailFirePointRouterDI {

    @Binds
    abstract fun bindDetailFirePointRouter(detailFirePointRouterImpl: DetailFirePointRouterImpl): DetailFirePointRouter
}