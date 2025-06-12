package com.example.mappccc.data.di.module

import com.example.mappccc.data.repository.home.HomeRepository
import com.example.mappccc.data.repository.home.HomeRepositoryImpl
import com.example.mappccc.data.repository.search.SearchRepository
import com.example.mappccc.data.repository.search.SearchRepositoryImpl
import com.example.mappccc.domain.usecase.FetchNearbyFacilitiesUseCase
import com.example.mappccc.domain.usecase.FetchNearbyFacilitiesUseCaseImpl
import com.example.mappccc.domain.usecase.GetAllLayerMapUseCase
import com.example.mappccc.domain.usecase.GetAllLayerMapUseCaseImpl
import com.example.mappccc.domain.usecase.GetDirectionsUseCase
import com.example.mappccc.domain.usecase.GetDirectionsUseCaseImpl
import com.example.mappccc.domain.usecase.GetSearchLocationSuggestionsUseCase
import com.example.mappccc.domain.usecase.GetSearchLocationSuggestionsUseCaseImpl
import com.example.mappccc.domain.usecase.RequestGeoJsonUseCase
import com.example.mappccc.domain.usecase.RequestGeoJsonUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
abstract class HomeModuleDI {

    @Binds
    abstract fun bindHomeRepository(
        homeRepositoryImpl: HomeRepositoryImpl
    ): HomeRepository

    @Binds
    abstract fun bindSearchRepository(
        searchRepositoryImpl: SearchRepositoryImpl
    ): SearchRepository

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
}