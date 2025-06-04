package com.example.mappccc.ui.search.view

import android.graphics.Color
import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mappccc.R
import com.example.mappccc.databinding.FragmentSearchBinding
import com.example.mappccc.ui.base.BaseFragment
import com.example.mappccc.ui.search.viewmodel.SearchViewModel
import com.example.tachiyomi_clone.utils.view.getQueryTextChangeStateFlow
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchFragment : BaseFragment<FragmentSearchBinding>() {

    private val viewModel: SearchViewModel by viewModels()

    private val searchQueryFlow = MutableSharedFlow<String>()

    private val searchResultAdapter: SearchResultAdapter by lazy {
        SearchResultAdapter()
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

        setupSearchFlow()
    }

    private fun setupSearchFlow() {
        lifecycleScope.launch {
            binding.etSearchInput
                .getQueryTextChangeStateFlow()
                .map { it.trim() } // Trim whitespace
                .distinctUntilChanged() // Only emit when text actually changes
                .collect { query ->
                    // Show/hide clear icon
                    binding.ivRightIcon.isVisible = query.isNotEmpty()

                    if (query.isEmpty()) {
                        // Clear search immediately when query is empty
//                        viewModel.clearSearch()
                    }
                }
        }

        // Separate flow for actual search with debounce
        lifecycleScope.launch {
            binding.etSearchInput
                .getQueryTextChangeStateFlow()
                .map { it.trim() }
                .debounce(SEARCH_DELAY) // Wait 300ms after user stops typing
                .distinctUntilChanged()
                .filter { it.isNotEmpty() } // Only search for non-empty queries
                .collect { query ->
//                    viewModel.searchQuery(query)
                }
        }
    }

    override fun initActions() {
        super.initActions()

        binding.ivBackIcon.setOnSafeClickListener {
            onBackPressed()
        }

        binding.ivRightIcon.setOnSafeClickListener {
            // Clear search input
            binding.etSearchInput.setText("")

            // Hide clear icon (will be handled by StateFlow)
            // Clear search results (will be handled by StateFlow)
        }
    }

    override fun initObserver() {
        super.initObserver()

    }

    companion object {
        const val SEARCH_DELAY = 300L
    }
}