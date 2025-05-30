package com.teoryul.levro.di

import com.teoryul.levro.ui.viewmodel.CameraScreenViewModel
import com.teoryul.levro.ui.viewmodel.MainViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelKoinModule = module {
    viewModel { MainViewModel() }
    viewModel { CameraScreenViewModel() }
}