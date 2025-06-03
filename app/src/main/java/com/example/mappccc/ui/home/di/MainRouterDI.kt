package com.example.mappccc.ui.home.di

import com.example.mappccc.ui.home.router.MainRouter
import com.example.mappccc.ui.home.router.MainRouterImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class MainRouterDI {

    @Binds
    abstract fun bindMainRouter(mainRouterImpl: MainRouterImpl): MainRouter
}