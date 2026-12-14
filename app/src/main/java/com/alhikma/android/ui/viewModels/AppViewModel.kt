package com.alhikma.android.ui.viewModels

import androidx.lifecycle.ViewModel
import com.alhikma.android.repository.hadith.HadithRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    val repo: HadithRepository,
) : ViewModel()
