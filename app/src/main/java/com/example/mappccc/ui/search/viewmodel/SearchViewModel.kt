package com.example.mappccc.ui.search.viewmodel

import com.example.mappccc.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

class SearchViewState

sealed class SearchEvent

@HiltViewModel
class SearchViewModel @Inject constructor() : BaseViewModel<SearchViewState, SearchEvent>() {

    override val initialUiState: SearchViewState
        get() = SearchViewState()
}