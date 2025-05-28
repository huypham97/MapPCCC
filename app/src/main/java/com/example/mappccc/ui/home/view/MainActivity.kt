package com.example.mappccc.ui.home.view

import androidx.activity.viewModels
import com.example.mappccc.R
import com.example.mappccc.databinding.ActivityMainBinding
import com.example.mappccc.ui.base.BaseActivity
import com.example.mappccc.ui.home.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {

    override fun getLayoutResId(): Int = R.layout.activity_main

    private val viewModel: MainViewModel by viewModels()
}