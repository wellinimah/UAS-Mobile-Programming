package com.app.digitalwardrobe

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.app.digitalwardrobe.data.model.GoogleAuthUiClient
import com.app.digitalwardrobe.presentation.entry.EntryScreen
import com.app.digitalwardrobe.presentation.home.HomeScreen
import com.app.digitalwardrobe.presentation.sign_in.SignInScreen
import com.app.digitalwardrobe.presentation.sign_in.SignInViewModel
import com.app.digitalwardrobe.ui.theme.DigitalWardrobeTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // [PERBAIKAN] Gunakan lateinit var agar bisa di-init pakai 'this'
    private lateinit var googleAuthUiClient: GoogleAuthUiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // [PERBAIKAN] Inisialisasi di sini menggunakan Context Activity (this)
        googleAuthUiClient = GoogleAuthUiClient(this)

        setContent {
            DigitalWardrobeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    val startDestination = if (googleAuthUiClient.getSignedInUser() != null) {
                        "home"
                    } else {
                        "sign_in"
                    }

                    NavHost(navController = navController, startDestination = startDestination) {

                        // [ROUTE 1] SIGN IN
                        composable("sign_in") {
                            val viewModel = viewModel<SignInViewModel>()
                            val state by viewModel.state.collectAsState()

                            LaunchedEffect(key1 = state.isSignInSuccessfull) {
                                if(state.isSignInSuccessfull) {
                                    Toast.makeText(applicationContext, "Login Berhasil", Toast.LENGTH_SHORT).show()
                                    navController.navigate("home") {
                                        popUpTo("sign_in") { inclusive = true }
                                    }
                                    viewModel.resetState()
                                }
                            }

                            SignInScreen(
                                state = state,
                                onSignInClick = {
                                    lifecycleScope.launch {
                                        val result = googleAuthUiClient.signIn()
                                        viewModel.onSignInResult(result)
                                    }
                                }
                            )
                        }

                        // [ROUTE 2] HOME
                        composable("home") {
                            HomeScreen(
                                userData = googleAuthUiClient.getSignedInUser(),
                                onFabClick = { outfitId ->
                                    if (outfitId != null) navController.navigate("entry?id=$outfitId")
                                    else navController.navigate("entry")
                                },
                                onSignOut = {
                                    lifecycleScope.launch {
                                        googleAuthUiClient.signOut()
                                        Toast.makeText(applicationContext, "Berhasil Logout", Toast.LENGTH_SHORT).show()
                                        navController.navigate("sign_in") {
                                            popUpTo("home") { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        // [ROUTE 3] ENTRY
                        composable(
                            route = "entry?id={id}",
                            arguments = listOf(
                                navArgument("id") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { backStackEntry ->
                            val outfitId = backStackEntry.arguments?.getString("id")
                            EntryScreen(
                                userData = googleAuthUiClient.getSignedInUser(),
                                outfitId = outfitId,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}