package com.it342g02.groupname.thedownfallofusall.arallink.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.it342g02.groupname.thedownfallofusall.arallink.AralLinkApp
import com.it342g02.groupname.thedownfallofusall.arallink.data.ApiException
import com.it342g02.groupname.thedownfallofusall.arallink.data.ClassroomDto
import com.it342g02.groupname.thedownfallofusall.arallink.data.StudentDto
import com.it342g02.groupname.thedownfallofusall.arallink.domain.validateSignIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

sealed interface SessionState {
    data object Checking : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val student: StudentDto, val classroom: ClassroomDto) : SessionState
}

data class LoginUiState(val busy: Boolean = false, val error: String? = null)

/** Owns "who is signed in": restores the session on launch, signs in and signs out. */
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val api = (application as AralLinkApp).api

    private val _session = MutableStateFlow<SessionState>(SessionState.Checking)
    val session: StateFlow<SessionState> = _session.asStateFlow()

    private val _login = MutableStateFlow(LoginUiState())
    val login: StateFlow<LoginUiState> = _login.asStateFlow()

    private val _server = MutableStateFlow(api.baseUrl)
    val server: StateFlow<String> = _server.asStateFlow()

    init {
        restoreSession()
    }

    /** If the phone still holds a valid website session, go straight to the lessons. */
    private fun restoreSession() {
        viewModelScope.launch {
            _session.value = try {
                val current = api.me()
                SessionState.SignedIn(current.student, current.classroom)
            } catch (e: ApiException) {
                // status 0 means the website could not be reached at all: say so on the sign-in screen
                if (e.status == 0) _login.value = LoginUiState(error = e.message)
                SessionState.SignedOut
            }
        }
    }

    fun signIn(joinCode: String, name: String, pin: String) {
        val problem = validateSignIn(joinCode, name, pin)
        if (problem != null) {
            _login.value = LoginUiState(error = problem)
            return
        }
        if (_login.value.busy) return
        viewModelScope.launch {
            _login.value = LoginUiState(busy = true)
            try {
                val signedIn = api.login(joinCode, name, pin)
                _session.value = SessionState.SignedIn(signedIn.student, signedIn.classroom)
                _login.value = LoginUiState()
            } catch (e: ApiException) {
                _login.value = LoginUiState(error = e.message)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                api.logout()
            } catch (e: ApiException) {
                // Even if the website cannot be reached, the phone forgets the session below.
            }
            api.clearSession()
            _session.value = SessionState.SignedOut
            _login.value = LoginUiState()
        }
    }

    /** The website no longer accepts our session (for example it timed out). */
    fun expireSession() {
        api.clearSession()
        _session.value = SessionState.SignedOut
        _login.value = LoginUiState(error = "Your session ended. Please sign in again.")
    }

    fun changeServer(address: String) {
        val trimmed = address.trim().trimEnd('/')
        if (trimmed.toHttpUrlOrNull() == null) {
            _login.update { it.copy(error = "That server address is not valid. It looks like https://your-site.vercel.app") }
            return
        }
        api.changeServer(trimmed)
        _server.value = trimmed
        _login.value = LoginUiState()
    }
}
