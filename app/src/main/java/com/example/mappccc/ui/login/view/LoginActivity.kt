package com.example.mappccc.ui.login.view

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.viewModels
import com.example.mappccc.R
import com.example.mappccc.databinding.ActivityLoginBinding
import com.example.mappccc.ui.base.BaseActivity
import com.example.mappccc.ui.common.LoadingManager
import com.example.mappccc.ui.login.viewmodel.LoginViewModel
import com.example.mappccc.utils.Constant
import com.example.mappccc.utils.extentions.observe
import com.example.mappccc.utils.extentions.setOnSafeClickListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : BaseActivity<ActivityLoginBinding>(), LoadingManager {

    private val viewModel: LoginViewModel by viewModels()

    override fun getLayoutResId(): Int = R.layout.activity_login

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)
        setupTextWatchers()
    }

    private fun setupTextWatchers() {
        binding.etUsername.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.onUsernameChanged(s?.toString() ?: Constant.EMPTY)
            }
        })

        binding.etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.onPasswordChanged(s?.toString() ?: Constant.EMPTY)
            }
        })
    }

    override fun initActions() {
        super.initActions()
        binding.btnLogin.setOnSafeClickListener {
            viewModel.onLoginClicked()
        }
    }

    override fun initObserver() {
        super.initObserver()

        viewModel.uiState.observe(
            lifecycleOwner = this,
            mapper = { it.isLoginButtonValid },
        ) { isLoginButtonValid ->
            binding.btnLogin.isEnabled = isLoginButtonValid
        }

        viewModel.uiState.observe(
            lifecycleOwner = this,
            mapper = { it.isLoading },
        ) { isLoading ->
            if (isLoading) {
                showLoading()
            } else {
                hideLoading()
            }
        }
    }

    override fun showLoading() {
        runOnUiThread {
            binding.loadingContainer.visibility = android.view.View.VISIBLE
        }
    }

    override fun hideLoading() {
        runOnUiThread {
            binding.loadingContainer.visibility = android.view.View.GONE
        }
    }
}