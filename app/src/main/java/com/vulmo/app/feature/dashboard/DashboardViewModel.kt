package com.vulmo.app.feature.dashboard

import androidx.lifecycle.ViewModel
import com.vulmo.app.data.AuthRepository
import com.vulmo.app.data.SessionManager
import com.vulmo.app.data.remote.dto.UserDto
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    session: SessionManager,
    private val repo: AuthRepository,
) : ViewModel() {

    val user: UserDto? = session.currentUser()

    fun logout() = repo.logout()
}
