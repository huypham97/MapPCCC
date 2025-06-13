package com.example.mappccc.data.di.module

import com.example.mappccc.data.permission.PermissionManager
import com.example.mappccc.data.permission.PermissionManagerImpl
import com.example.mappccc.data.repository.location.LocationRepository
import com.example.mappccc.data.repository.location.LocationRepositoryImpl
import com.example.mappccc.data.repository.navigation.NavigationRepository
import com.example.mappccc.data.repository.navigation.NavigationRepositoryImpl
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.ui.base.RouterManagerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NavigationModule {

    @Binds
    @Singleton
    abstract fun bindRouterManager(routerManager: RouterManagerImpl): RouterManager

    @Binds
    @Singleton
    abstract fun bindPermissionManager(permissionManager: PermissionManagerImpl): PermissionManager

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        locationRepositoryImpl: LocationRepositoryImpl
    ): LocationRepository

    @Binds
    @Singleton
    abstract fun bindNavigationRepository(
        navigationRepositoryImpl: NavigationRepositoryImpl
    ): NavigationRepository
}