package com.example.mappccc.data.di.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthorizedHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GoogleApiHttpClient