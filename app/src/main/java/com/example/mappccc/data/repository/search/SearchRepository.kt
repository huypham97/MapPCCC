package com.example.mappccc.data.repository.search

import com.example.mappccc.domain.entities.SearchLocationDomainEntity

interface SearchRepository {

    suspend fun getSearchLocationSuggestions(input: String): SearchLocationDomainEntity
}