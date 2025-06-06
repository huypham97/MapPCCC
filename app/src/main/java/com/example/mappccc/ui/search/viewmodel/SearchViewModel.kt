package com.example.mappccc.ui.search.viewmodel

import android.util.Log
import androidx.lifecycle.viewModelScope
import com.example.mappccc.domain.entities.LocationSuggestionDomainEntity
import com.example.mappccc.domain.usecase.GetSearchLocationSuggestionsUseCase
import com.example.mappccc.ui.base.BaseViewModel
import com.example.mappccc.ui.search.router.SearchRouter
import com.example.mappccc.ui.search.view.SearchFragment.Companion.SEARCH_RESULT_KEY
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchViewState(
    val locationSuggestions: List<LocationSuggestionDomainEntity> = emptyList(),
)

sealed class SearchEvent

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val getSearchLocationSuggestionsUseCase: GetSearchLocationSuggestionsUseCase,
    private val router: SearchRouter,
) : BaseViewModel<SearchViewState, SearchEvent>() {

    override val initialUiState: SearchViewState
        get() = SearchViewState()

    fun searchQuery(query: String) {
        viewModelScope.launch {
            getSearchLocationSuggestionsUseCase.invoke(query).onSuccess {
                Log.d("SearchViewModel", "getSearchLocationSuggestions success size: ${it.size}")
                _uiState.update { currentState ->
                    currentState.copy(locationSuggestions = it)
                }
            }.onFailure {
                Log.e("SearchViewModel", "getSearchLocationSuggestions failed: ${it.message}")
            }
        }
    }

    fun clearSearch() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(locationSuggestions = emptyList())
            }
        }
    }

    fun backToScreenWithResult(result: LocationSuggestionDomainEntity) {
        router.backToScreenWithResult(key = SEARCH_RESULT_KEY, result = result)
    }
}