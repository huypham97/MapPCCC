package com.example.mappccc.data.di.module

import com.example.mappccc.ui.base.PermissionManager
import com.example.mappccc.ui.base.PermissionManagerImpl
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
}