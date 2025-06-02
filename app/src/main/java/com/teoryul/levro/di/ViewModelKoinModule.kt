package com.teoryul.levro.di

import com.teoryul.levro.ui.viewmodel.HomeScreenViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelKoinModule = module {
    viewModel { HomeScreenViewModel(get()) }
}