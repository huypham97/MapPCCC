package com.example.mappccc.ui.login.di

import com.example.mappccc.ui.login.router.LoginRouter
import com.example.mappccc.ui.login.router.LoginRouterImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class LoginRouterDI {

    @Binds
    abstract fun bindLoginRouter(loginRouterImpl: LoginRouterImpl): LoginRouter
}