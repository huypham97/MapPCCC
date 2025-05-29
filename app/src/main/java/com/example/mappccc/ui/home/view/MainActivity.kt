package com.example.mappccc.ui.home.view

import android.os.Bundle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import com.example.mappccc.R
import com.example.mappccc.databinding.ActivityMainBinding
import com.example.mappccc.ui.base.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {

    override fun getLayoutResId(): Int = R.layout.activity_main

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)
        supportFragmentManager.fragments.find { it is NavHostFragment }?.findNavController()
            ?.let { navController ->
                val navGraph = navController.navInflater.inflate(R.navigation.main_nav_graph)
                navGraph.setStartDestination(R.id.MainFragment)
                navController.graph = navGraph
            }
    }
}