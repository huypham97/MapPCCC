package com.example.mappccc.ui.search.router

import android.os.Bundle
import com.example.mappccc.domain.entities.LocationSuggestionDomainEntity
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.ui.search.view.SearchFragment.Companion.SEARCH_SCREEN_KEY
import javax.inject.Inject

interface SearchRouter {
    fun backToScreenWithResult(key: String, result: LocationSuggestionDomainEntity)
}

class SearchRouterImpl @Inject constructor(
    private val routerManager: RouterManager,
): SearchRouter {
    override fun backToScreenWithResult(key: String, result: LocationSuggestionDomainEntity) {
        val bundle = Bundle().apply {
            putParcelable(key, result)
        }
        routerManager.setResultAndBack(SEARCH_SCREEN_KEY, bundle)
    }

}