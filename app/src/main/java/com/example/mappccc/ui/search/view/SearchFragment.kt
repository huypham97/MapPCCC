package com.example.mappccc.ui.search.view

import android.graphics.Color
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mappccc.R
import com.example.mappccc.databinding.FragmentSearchBinding
import com.example.mappccc.ui.base.BaseFragment
import com.example.mappccc.ui.search.viewmodel.SearchViewModel
import com.example.mappccc.utils.extentions.observe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchFragment : BaseFragment<FragmentSearchBinding>() {

    private val viewModel: SearchViewModel by viewModels()

    private val searchResultAdapter: SearchResultAdapter by lazy {
        SearchResultAdapter().apply {
            onSelectItemListener = { item, _ ->
                viewModel.backToScreenWithResult(item)
            }
        }
    }

    override fun getLayoutResId(): Int = R.layout.fragment_search

    override fun getLifeCycleOwner(): LifecycleOwner = this

    override fun onResume() {
        super.onResume()
        baseActivity?.setStatusBarAppearance(
            statusBarColor = Color.WHITE,
            isLightStatusBarIcons = true,
        )
    }

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)
        binding.rvSearchResult.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = searchResultAdapter
        }

        setupSmartSearchView()
    }

    private fun setupSmartSearchView() {
        binding.smartSearchView.apply {
            // Setup with lifecycle and base activity
            setupWithLifecycle(this@SearchFragment, baseActivity)

            // Configure behavior
            setSearchDelay(SEARCH_DELAY)
            setClearFocusOnSearch(true) // Clear focus when search
            setHideKeyboardOnSearch(true) // Hide keyboard when search
            setKeepFocusOnClear(true) // Keep focus when clear

            // Set callbacks
            setSearchCallback(object : SmartSearchView.SearchCallback {
                override fun onSearchQuery(query: String) {
                    // Handle search query
                    viewModel.searchQuery(query)
                }

                override fun onSearchCleared() {
                    // Handle search cleared
                    viewModel.clearSearch()
                }

                override fun onQueryChanged(query: String) {
                    // Handle query text change (for UI updates)
                    // Update search result title visibility, etc.
                }
            })

            setBackCallback {
                onBackPressed()
            }
        }
    }

    override fun initActions() {
        super.initActions()
    }

    override fun initObserver() {
        super.initObserver()

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.locationSuggestions }
        ) {
            binding.rvSearchResult.isVisible = it.isNotEmpty()
            searchResultAdapter.refreshList(it)
        }
    }

    override fun onDestroyView() {
        binding.smartSearchView.cleanup(baseActivity)
        super.onDestroyView()
    }

    companion object {
        const val SEARCH_DELAY = 300L
        const val SEARCH_SCREEN_KEY = "SEARCH_SCREEN_KEY"
        const val SEARCH_RESULT_KEY = "SEARCH_RESULT_BUNDLE_KEY"
    }
}