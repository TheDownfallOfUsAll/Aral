package com.it342g02.groupname.thedownfallofusall.arallink

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.it342g02.groupname.thedownfallofusall.arallink.ui.AralLinkTheme
import com.it342g02.groupname.thedownfallofusall.arallink.ui.LoginScreen
import com.it342g02.groupname.thedownfallofusall.arallink.ui.MainScreen
import com.it342g02.groupname.thedownfallofusall.arallink.viewmodel.AuthViewModel
import com.it342g02.groupname.thedownfallofusall.arallink.viewmodel.SessionState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always light, so keep the system bar icons dark.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            AralLinkTheme {
                AralLinkRoot()
            }
        }
    }
}

@Composable
private fun AralLinkRoot(auth: AuthViewModel = viewModel()) {
    val session by auth.session.collectAsState()
    when (val current = session) {
        SessionState.Checking -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        SessionState.SignedOut -> LoginScreen(auth)
        is SessionState.SignedIn -> MainScreen(
            student = current.student,
            classroom = current.classroom,
            onSignOut = auth::signOut,
            onSessionExpired = auth::expireSession,
        )
    }
}
