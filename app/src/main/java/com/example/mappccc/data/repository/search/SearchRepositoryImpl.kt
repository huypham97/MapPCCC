package com.example.mappccc.data.repository.search

import com.example.mappccc.data.network.service.HomeService
import com.example.mappccc.domain.entities.SearchLocationDomainEntity
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
    private val homeService: HomeService,
) : SearchRepository {
    override suspend fun getSearchLocationSuggestions(input: String): SearchLocationDomainEntity {
        return homeService.getSearchLocationSuggestions(input).toDomain()
    }
}