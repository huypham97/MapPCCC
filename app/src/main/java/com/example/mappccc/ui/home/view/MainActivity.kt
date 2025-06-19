package com.example.mappccc.ui.home.view

import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.PersistableBundle
import android.view.View
import android.view.ViewTreeObserver
import android.view.animation.AnticipateInterpolator
import androidx.activity.viewModels
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import com.example.mappccc.R
import com.example.mappccc.databinding.ActivityMainBinding
import com.example.mappccc.ui.base.BaseActivity
import com.example.mappccc.ui.common.LoadingManager
import com.example.mappccc.ui.home.viewmodel.MainViewModel
import com.example.mappccc.utils.extentions.observe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>(), LoadingManager {

    private val viewModel: MainViewModel by viewModels()

    private var isReady = false

    override fun getLayoutResId(): Int = R.layout.activity_main

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        setupSplashScreen(splashScreen)
        initializeApp()
    }

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)
        viewModel.checkLoggedInSession()
    }

    override fun initObserver() {
        super.initObserver()

        viewModel.uiState.observe(
            lifecycleOwner = this,
            mapper = { it.isLoggedIn }
        ) { isLoggedIn ->
            if (isLoggedIn) {
                setupNavigation()
            }
        }
    }

    private fun setupSplashScreen(splashScreen: SplashScreen) {
        splashScreen.setKeepOnScreenCondition { !isReady }

        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            val splashView = splashScreenViewProvider.view

            val fadeOut = ObjectAnimator.ofFloat(splashView, View.ALPHA, 1f, 0f)
            fadeOut.duration = 300L

            fadeOut.doOnEnd {
                splashScreenViewProvider.remove()
            }

            fadeOut.start()
        }
    }

    private fun initializeApp() {
        val content: View = findViewById(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    return if (isReady) {
                        content.viewTreeObserver.removeOnPreDrawListener(this)
                        true
                    } else {
                        false
                    }
                }
            }
        )

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            isReady = true
        }, 1500)
    }

    private fun setupNavigation() {
        supportFragmentManager.fragments.find { it is NavHostFragment }?.findNavController()
            ?.let { navController ->
                val navGraph = navController.navInflater.inflate(R.navigation.main_nav_graph)
                navGraph.setStartDestination(R.id.MainFragment)
                navController.graph = navGraph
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