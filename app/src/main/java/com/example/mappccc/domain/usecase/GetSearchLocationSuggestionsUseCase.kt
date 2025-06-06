package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.search.SearchRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.entities.LocationSuggestionDomainEntity
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

interface GetSearchLocationSuggestionsUseCase :
    BaseUseCase<List<LocationSuggestionDomainEntity>, String>

class GetSearchLocationSuggestionsUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val searchRepository: SearchRepository,
) : GetSearchLocationSuggestionsUseCase {
    override suspend fun execute(params: String): List<LocationSuggestionDomainEntity> {
        return searchRepository.getSearchLocationSuggestions(params).data ?: emptyList()
    }

}