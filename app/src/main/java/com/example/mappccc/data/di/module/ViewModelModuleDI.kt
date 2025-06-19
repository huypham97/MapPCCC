package com.example.mappccc.data.di.module

import com.example.mappccc.data.repository.auth.AuthRepository
import com.example.mappccc.data.repository.auth.AuthRepositoryImpl
import com.example.mappccc.data.repository.home.HomeRepository
import com.example.mappccc.data.repository.home.HomeRepositoryImpl
import com.example.mappccc.data.repository.search.SearchRepository
import com.example.mappccc.data.repository.search.SearchRepositoryImpl
import com.example.mappccc.domain.usecase.FetchNearbyFacilitiesUseCase
import com.example.mappccc.domain.usecase.FetchNearbyFacilitiesUseCaseImpl
import com.example.mappccc.domain.usecase.GetAllLayerMapUseCase
import com.example.mappccc.domain.usecase.GetAllLayerMapUseCaseImpl
import com.example.mappccc.domain.usecase.GetCurrentLocationUseCase
import com.example.mappccc.domain.usecase.GetCurrentLocationUseCaseImpl
import com.example.mappccc.domain.usecase.GetDirectionsUseCase
import com.example.mappccc.domain.usecase.GetDirectionsUseCaseImpl
import com.example.mappccc.domain.usecase.GetSearchLocationSuggestionsUseCase
import com.example.mappccc.domain.usecase.GetSearchLocationSuggestionsUseCaseImpl
import com.example.mappccc.domain.usecase.InitNavigationSdkUseCase
import com.example.mappccc.domain.usecase.InitNavigationSdkUseCaseImpl
import com.example.mappccc.domain.usecase.IsLoggedInUseCase
import com.example.mappccc.domain.usecase.IsLoggedInUseCaseImpl
import com.example.mappccc.domain.usecase.LoginUseCase
import com.example.mappccc.domain.usecase.LoginUseCaseImpl
import com.example.mappccc.domain.usecase.RemoveAccessTokenUseCase
import com.example.mappccc.domain.usecase.RemoveAccessTokenUseCaseImpl
import com.example.mappccc.domain.usecase.RequestGeoJsonUseCase
import com.example.mappccc.domain.usecase.RequestGeoJsonUseCaseImpl
import com.example.mappccc.domain.usecase.StartLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.StartLocationUpdatesUseCaseImpl
import com.example.mappccc.domain.usecase.StartNavigationUseCase
import com.example.mappccc.domain.usecase.StartNavigationUseCaseImpl
import com.example.mappccc.domain.usecase.StopLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.StopLocationUpdatesUseCaseImpl
import com.example.mappccc.domain.usecase.StopNavigationUseCase
import com.example.mappccc.domain.usecase.StopNavigationUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class ViewModelModuleDI {

    @Binds
    abstract fun bindHomeRepository(
        homeRepositoryImpl: HomeRepositoryImpl
    ): HomeRepository

    @Binds
    abstract fun bindSearchRepository(
        searchRepositoryImpl: SearchRepositoryImpl
    ): SearchRepository

    @Binds
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    abstract fun bindGetAllLayerMapUseCase(
        getAllLayerMapUseCaseImpl: GetAllLayerMapUseCaseImpl
    ): GetAllLayerMapUseCase

    @Binds
    abstract fun bindRequestGeoJsonUseCase(
        requestGeoJsonUseCaseImpl: RequestGeoJsonUseCaseImpl
    ): RequestGeoJsonUseCase

    @Binds
    abstract fun bindGetSearchLocationSuggestionsUseCase(
        getSearchLocationSuggestionsUseCaseImpl: GetSearchLocationSuggestionsUseCaseImpl
    ): GetSearchLocationSuggestionsUseCase

    @Binds
    abstract fun bindFetchNearbyFacilitiesUseCase(
        fetchNearbyFacilitiesUseCaseImpl: FetchNearbyFacilitiesUseCaseImpl
    ): FetchNearbyFacilitiesUseCase

    @Binds
    abstract fun bindGetDirectionsUseCase(
        getDirectionsUseCaseImpl: GetDirectionsUseCaseImpl
    ): GetDirectionsUseCase

    @Binds
    abstract fun bindGetCurrentLocationUseCase(
        getCurrentLocationUseCaseImpl: GetCurrentLocationUseCaseImpl
    ): GetCurrentLocationUseCase

    @Binds
    abstract fun bindStartLocationUpdatesUseCase(
        startLocationUpdatesUseCaseImpl: StartLocationUpdatesUseCaseImpl
    ): StartLocationUpdatesUseCase

    @Binds
    abstract fun bindStopLocationUpdatesUseCase(
        stopLocationUpdatesUseCaseImpl: StopLocationUpdatesUseCaseImpl
    ): StopLocationUpdatesUseCase

    @Binds
    abstract fun bindStartNavigationUseCase(
        startNavigationUseCaseImpl: StartNavigationUseCaseImpl
    ): StartNavigationUseCase

    @Binds
    abstract fun bindStopNavigationUseCase(
        stopNavigationUseCaseImpl: StopNavigationUseCaseImpl
    ): StopNavigationUseCase

    @Binds
    abstract fun bindInitNavigationSdkUseCase(
        initNavigationSdkUseCaseImpl: InitNavigationSdkUseCaseImpl
    ): InitNavigationSdkUseCase

    @Binds
    abstract fun bindLoginUseCase(
        loginUseCaseImpl: LoginUseCaseImpl
    ): LoginUseCase

    @Binds
    abstract fun bindIsLoggedInUseCase(
        isLoggedInUseCaseImpl: IsLoggedInUseCaseImpl
    ): IsLoggedInUseCase

    @Binds
    abstract fun bindRemoveAccessTokenUseCase(
        removeAccessTokenUseCaseImpl: RemoveAccessTokenUseCaseImpl
    ): RemoveAccessTokenUseCase
}