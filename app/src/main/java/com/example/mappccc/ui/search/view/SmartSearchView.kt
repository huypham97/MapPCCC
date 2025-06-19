package com.example.mappccc.ui.search.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.mappccc.databinding.ViewSmartSearchBinding
import com.example.mappccc.ui.base.BaseActivity
import com.example.mappccc.utils.Constant
import com.example.mappccc.utils.extentions.getQueryTextChangeStateFlow
import com.example.mappccc.utils.extentions.setOnSafeClickListener
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SmartSearchView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding: ViewSmartSearchBinding = ViewSmartSearchBinding.inflate(
        LayoutInflater.from(context), this, true
    )

    private var lifecycleOwner: LifecycleOwner? = null
    private var searchCallback: SearchCallback? = null
    private var backCallback: (() -> Unit)? = null

    // Configuration
    private var searchDelay: Long = 300L
    private var clearFocusOnSearch: Boolean = true
    private var hideKeyboardOnSearch: Boolean = true
    private var keepFocusOnClear: Boolean = true

    interface SearchCallback {
        fun onSearchQuery(query: String)
        fun onSearchCleared()
        fun onQueryChanged(query: String)
    }

    init {
        setupViews()
    }

    private fun setupViews() {
        setupClearButton()
        setupBackButton()
        setupSearchEditText()
    }

    private fun setupClearButton() {
        binding.ivRightIcon.setOnSafeClickListener {
            clearSearch()
        }
    }

    private fun setupBackButton() {
        binding.ivBackIcon.setOnSafeClickListener {
            backCallback?.invoke()
        }
    }

    private fun setupSearchEditText() {
        // Handle IME action
        binding.etSearchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = getCurrentQuery()
                if (query.isNotEmpty()) {
                    searchCallback?.onSearchQuery(query)
                }

                if (clearFocusOnSearch) {
                    binding.etSearchInput.clearFocus()
                }

                if (hideKeyboardOnSearch) {
                    hideKeyboard()
                }

                true
            } else {
                false
            }
        }
    }

    fun setupWithLifecycle(
        lifecycleOwner: LifecycleOwner,
        baseActivity: BaseActivity<*>? = null
    ) {
        this.lifecycleOwner = lifecycleOwner

        // Add excluded views to BaseActivity
        baseActivity?.let { activity ->
            activity.addExcludedViewFromHideKeyboard(binding.ivRightIcon)
            activity.addExcludedViewFromHideKeyboard(binding.ivClearIcon)
        }

        setupSearchFlow()
    }

    private fun setupSearchFlow() {
        lifecycleOwner?.let { owner ->
            // Flow for UI updates (show/hide clear button)
            owner.lifecycleScope.launch {
                binding.etSearchInput
                    .getQueryTextChangeStateFlow()
                    .map { it.trim() }
                    .distinctUntilChanged()
                    .collect { query ->
                        // Show/hide clear icon
                        binding.ivRightIcon.isVisible = query.isNotEmpty()

                        // Notify query change
                        searchCallback?.onQueryChanged(query)

                        if (query.isEmpty()) {
                            searchCallback?.onSearchCleared()
                        }
                    }
            }

            // Flow for actual search with debounce
            owner.lifecycleScope.launch {
                binding.etSearchInput
                    .getQueryTextChangeStateFlow()
                    .map { it.trim() }
                    .debounce(searchDelay)
                    .distinctUntilChanged()
                    .filter { it.isNotEmpty() }
                    .collect { query ->
                        searchCallback?.onSearchQuery(query)
                    }
            }
        }
    }

    // Public API methods
    fun setSearchCallback(callback: SearchCallback) {
        this.searchCallback = callback
    }

    fun setBackCallback(callback: () -> Unit) {
        this.backCallback = callback
    }

    fun setHint(hint: String) {
        binding.etSearchInput.hint = hint
    }

    fun setQuery(query: String) {
        binding.etSearchInput.setText(query)
    }

    fun getCurrentQuery(): String {
        return binding.etSearchInput.text?.toString()?.trim() ?: Constant.EMPTY
    }

    fun clearSearch() {
        binding.etSearchInput.setText(Constant.EMPTY)

        if (keepFocusOnClear && binding.etSearchInput.isFocused) {
            binding.etSearchInput.requestFocus()
        }
    }

    fun requestSearchFocus() {
        binding.etSearchInput.requestFocus()
        showKeyboard()
    }

    fun clearSearchFocus() {
        binding.etSearchInput.clearFocus()
        hideKeyboard()
    }

    // Configuration methods
    fun setSearchDelay(delayMs: Long) {
        this.searchDelay = delayMs
    }

    fun setClearFocusOnSearch(clearFocus: Boolean) {
        this.clearFocusOnSearch = clearFocus
    }

    fun setHideKeyboardOnSearch(hideKeyboard: Boolean) {
        this.hideKeyboardOnSearch = hideKeyboard
    }

    fun setKeepFocusOnClear(keepFocus: Boolean) {
        this.keepFocusOnClear = keepFocus
    }

    // Helper methods
    private fun showKeyboard() {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        binding.etSearchInput.requestFocus()
        imm.showSoftInput(binding.etSearchInput, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun hideKeyboard() {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etSearchInput.windowToken, 0)
    }

    // Cleanup method
    fun cleanup(baseActivity: BaseActivity<*>? = null) {
        baseActivity?.let { activity ->
            activity.removeExcludedViewFromHideKeyboard(binding.ivRightIcon)
            activity.removeExcludedViewFromHideKeyboard(binding.ivClearIcon)
        }

        searchCallback = null
        backCallback = null
        lifecycleOwner = null
    }
}