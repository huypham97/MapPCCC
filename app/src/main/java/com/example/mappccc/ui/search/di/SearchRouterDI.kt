package com.example.mappccc.ui.search.di

import com.example.mappccc.ui.search.router.SearchRouter
import com.example.mappccc.ui.search.router.SearchRouterImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class SearchRouterDI {

    @Binds
    abstract fun bindSearchRouter(searchRouterImpl: SearchRouterImpl): SearchRouter
}