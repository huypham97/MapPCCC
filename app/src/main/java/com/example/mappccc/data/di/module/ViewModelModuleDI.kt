package com.example.mappccc.data.di.module

import com.example.mappccc.data.repository.auth.AuthRepository
import com.example.mappccc.data.repository.auth.AuthRepositoryImpl
import com.example.mappccc.data.repository.firepoint.FirePointRepository
import com.example.mappccc.data.repository.firepoint.FirePointRepositoryImpl
import com.example.mappccc.data.repository.home.HomeRepository
import com.example.mappccc.data.repository.home.HomeRepositoryImpl
import com.example.mappccc.data.repository.layer.LayerRepository
import com.example.mappccc.data.repository.layer.LayerRepositoryImpl
import com.example.mappccc.data.repository.search.SearchRepository
import com.example.mappccc.data.repository.search.SearchRepositoryImpl
import com.example.mappccc.domain.usecase.AddFirePointAtCurrentLocationUseCase
import com.example.mappccc.domain.usecase.AddFirePointAtCurrentLocationUseCaseImpl
import com.example.mappccc.domain.usecase.AddFirePointUseCase
import com.example.mappccc.domain.usecase.AddFirePointUseCaseImpl
import com.example.mappccc.domain.usecase.AddPointToLayerUseCase
import com.example.mappccc.domain.usecase.AddPointToLayerUseCaseImpl
import com.example.mappccc.domain.usecase.ClearAllLayersUseCase
import com.example.mappccc.domain.usecase.ClearAllLayersUseCaseImpl
import com.example.mappccc.domain.usecase.FetchNearbyFacilitiesUseCase
import com.example.mappccc.domain.usecase.FetchNearbyFacilitiesUseCaseImpl
import com.example.mappccc.domain.usecase.GetAllLayerMapUseCase
import com.example.mappccc.domain.usecase.GetAllLayerMapUseCaseImpl
import com.example.mappccc.domain.usecase.GetCurrentLocationUseCase
import com.example.mappccc.domain.usecase.GetCurrentLocationUseCaseImpl
import com.example.mappccc.domain.usecase.GetDirectionsUseCase
import com.example.mappccc.domain.usecase.GetDirectionsUseCaseImpl
import com.example.mappccc.domain.usecase.GetFirePointUseCase
import com.example.mappccc.domain.usecase.GetFirePointUseCaseImpl
import com.example.mappccc.domain.usecase.GetSearchLocationSuggestionsUseCase
import com.example.mappccc.domain.usecase.GetSearchLocationSuggestionsUseCaseImpl
import com.example.mappccc.domain.usecase.HasFirePointNearLocationUseCase
import com.example.mappccc.domain.usecase.HasFirePointNearLocationUseCaseImpl
import com.example.mappccc.domain.usecase.HasFirePointUseCase
import com.example.mappccc.domain.usecase.HasFirePointUseCaseImpl
import com.example.mappccc.domain.usecase.HasLocationPermissionsUseCase
import com.example.mappccc.domain.usecase.HasLocationPermissionsUseCaseImpl
import com.example.mappccc.domain.usecase.InitNavigationSdkUseCase
import com.example.mappccc.domain.usecase.InitNavigationSdkUseCaseImpl
import com.example.mappccc.domain.usecase.IsLayerEnabledUseCase
import com.example.mappccc.domain.usecase.IsLayerEnabledUseCaseImpl
import com.example.mappccc.domain.usecase.IsLocationServicesEnabledUseCase
import com.example.mappccc.domain.usecase.IsLocationServicesEnabledUseCaseImpl
import com.example.mappccc.domain.usecase.IsLoggedInUseCase
import com.example.mappccc.domain.usecase.IsLoggedInUseCaseImpl
import com.example.mappccc.domain.usecase.LoginUseCase
import com.example.mappccc.domain.usecase.LoginUseCaseImpl
import com.example.mappccc.domain.usecase.ObserveFirePointUseCase
import com.example.mappccc.domain.usecase.ObserveFirePointUseCaseImpl
import com.example.mappccc.domain.usecase.ObserveLayerStatesUseCase
import com.example.mappccc.domain.usecase.ObserveLayerStatesUseCaseImpl
import com.example.mappccc.domain.usecase.ObserveLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.ObserveLocationUpdatesUseCaseImpl
import com.example.mappccc.domain.usecase.ObserveNavigationStatusUseCase
import com.example.mappccc.domain.usecase.ObserveNavigationStatusUseCaseImpl
import com.example.mappccc.domain.usecase.RemoveAccessTokenUseCase
import com.example.mappccc.domain.usecase.RemoveAccessTokenUseCaseImpl
import com.example.mappccc.domain.usecase.RemoveFirePointUseCase
import com.example.mappccc.domain.usecase.RemoveFirePointUseCaseImpl
import com.example.mappccc.domain.usecase.RequestGeoJsonUseCase
import com.example.mappccc.domain.usecase.RequestGeoJsonUseCaseImpl
import com.example.mappccc.domain.usecase.SetNavigationModeUseCase
import com.example.mappccc.domain.usecase.SetNavigationModeUseCaseImpl
import com.example.mappccc.domain.usecase.StartLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.StartLocationUpdatesUseCaseImpl
import com.example.mappccc.domain.usecase.StartNavigationToLocationUseCase
import com.example.mappccc.domain.usecase.StartNavigationToLocationUseCaseImpl
import com.example.mappccc.domain.usecase.StartNavigationUseCase
import com.example.mappccc.domain.usecase.StartNavigationUseCaseImpl
import com.example.mappccc.domain.usecase.StopLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.StopLocationUpdatesUseCaseImpl
import com.example.mappccc.domain.usecase.StopNavigationUseCase
import com.example.mappccc.domain.usecase.StopNavigationUseCaseImpl
import com.example.mappccc.domain.usecase.ToggleLayerUseCase
import com.example.mappccc.domain.usecase.ToggleLayerUseCaseImpl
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
    abstract fun bindLayerRepository(
        layerRepositoryImpl: LayerRepositoryImpl
    ): LayerRepository

    @Binds
    abstract fun bindFirePointRepository(
        firePointRepositoryImpl: FirePointRepositoryImpl
    ): FirePointRepository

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

    @Binds
    abstract fun bindAddPointToLayerUseCase(
        addPointToLayerUseCaseImpl: AddPointToLayerUseCaseImpl
    ): AddPointToLayerUseCase

    @Binds
    abstract fun bindClearAllLayersUseCase(
        clearAllLayersUseCaseImpl: ClearAllLayersUseCaseImpl
    ): ClearAllLayersUseCase

    @Binds
    abstract fun bindIsLayerEnabledUseCase(
        isLayerEnabledUseCaseImpl: IsLayerEnabledUseCaseImpl
    ): IsLayerEnabledUseCase

    @Binds
    abstract fun bindObserveLayerStatesUseCase(
        observeLayerStatesUseCaseImpl: ObserveLayerStatesUseCaseImpl
    ): ObserveLayerStatesUseCase

    @Binds
    abstract fun bindObserveNavigationStatusUseCase(
        observeNavigationStatusUseCaseImpl: ObserveNavigationStatusUseCaseImpl
    ): ObserveNavigationStatusUseCase

    @Binds
    abstract fun bindSetNavigationModeUseCase(
        setNavigationModeUseCaseImpl: SetNavigationModeUseCaseImpl
    ): SetNavigationModeUseCase

    @Binds
    abstract fun bindStartNavigationToLocationUseCase(
        startNavigationToLocationUseCaseImpl: StartNavigationToLocationUseCaseImpl
    ): StartNavigationToLocationUseCase

    @Binds
    abstract fun bindToggleLayerUseCase(
        toggleLayerUseCaseImpl: ToggleLayerUseCaseImpl
    ): ToggleLayerUseCase

    @Binds
    abstract fun bindAddFirePointAtCurrentLocationUseCase(
        addFirePointAtCurrentLocationUseCaseImpl: AddFirePointAtCurrentLocationUseCaseImpl
    ): AddFirePointAtCurrentLocationUseCase

    @Binds
    abstract fun bindAddFirePointUseCase(
        addFirePointUseCaseImpl: AddFirePointUseCaseImpl
    ): AddFirePointUseCase

    @Binds
    abstract fun bindGetFirePointUseCase(
        getFirePointUseCaseImpl: GetFirePointUseCaseImpl
    ): GetFirePointUseCase

    @Binds
    abstract fun bindHasFirePointNearLocationUseCase(
        hasFirePointNearLocationUseCaseImpl: HasFirePointNearLocationUseCaseImpl
    ): HasFirePointNearLocationUseCase

    @Binds
    abstract fun bindHasFirePointUseCase(
        hasFirePointUseCaseImpl: HasFirePointUseCaseImpl
    ): HasFirePointUseCase

    @Binds
    abstract fun bindHasLocationPermissionsUseCase(
        hasLocationPermissionsUseCaseImpl: HasLocationPermissionsUseCaseImpl
    ): HasLocationPermissionsUseCase

    @Binds
    abstract fun bindIsLocationServicesEnabledUseCase(
        isLocationServicesEnabledUseCaseImpl: IsLocationServicesEnabledUseCaseImpl
    ): IsLocationServicesEnabledUseCase

    @Binds
    abstract fun bindObserveFirePointUseCase(
        observeFirePointUseCaseImpl: ObserveFirePointUseCaseImpl
    ): ObserveFirePointUseCase

    @Binds
    abstract fun bindObserveLocationUpdatesUseCase(
        observeLocationUpdatesUseCaseImpl: ObserveLocationUpdatesUseCaseImpl
    ): ObserveLocationUpdatesUseCase

    @Binds
    abstract fun bindRemoveFirePointUseCase(
        removeFirePointUseCaseImpl: RemoveFirePointUseCaseImpl
    ): RemoveFirePointUseCase
}