package com.example.mappccc.ui.setting.di

import com.example.mappccc.ui.setting.router.SettingRouter
import com.example.mappccc.ui.setting.router.SettingRouterImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class SettingRouterDI {

    @Binds
    abstract fun bindSettingRouter(settingRouterImpl: SettingRouterImpl): SettingRouter
}