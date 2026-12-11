package com.example.neza

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.neza.navigation.*
import com.example.neza.ui.screens.*
import com.example.neza.ui.theme.NezaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NezaTheme {
                NezaNavHost()
            }
        }
    }
}

@Composable
fun NezaNavHost(modifier: Modifier = Modifier) {
    val navigationState = rememberNavigationState(
        startRoute = OnboardingRoute,
        topLevelRoutes = setOf(OnboardingRoute, HomeRoute, LoginRoute)
    )
    val navigator = remember { Navigator(navigationState) }

    val entryProvider = entryProvider {
        entry<OnboardingRoute> {
            OnboardingScreen(onNavigateToLogin = {
                navigator.navigate(LoginRoute)
            })
        }
        entry<LoginRoute> {
            LoginScreen(
                onNavigateToRegister = { navigator.navigate(PersonalDataRoute) },
                onNavigateToForgotPassword = { navigator.navigate(ForgotPasswordRoute) },
                onNavigateToHome = { navigator.navigate(HomeRoute) }
            )
        }
        entry<PersonalDataRoute> {
            PersonalDataScreen(
                onNavigateToVehicleData = { navigator.navigate(VehicleDataRoute) }
            )
        }
        entry<VehicleDataRoute> {
            VehicleDataScreen(
                onNavigateToHome = { navigator.navigate(HomeRoute) }
            )
        }
        entry<HomeRoute> {
            HomeScreen(
                onSettingsClick = { navigator.navigate(SettingsRoute) }
            )
        }
        entry<RoutePlanningRoute> { RoutePlanningScreen() }
        entry<RouteMapRoute> { RouteMapScreen() }
        entry<ForgotPasswordRoute> { ForgotPasswordScreen() }
        entry<SettingsRoute> {
            SettingsScreen(
                onProfileSettingsClick = { navigator.navigate(ProfileSettingsRoute) },
                onVehicleSettingsClick = { navigator.navigate(VehicleSettingsRoute) },
                onLanguageSettingsClick = { navigator.navigate(LanguageSettingsRoute) },
                onHelpClick = { navigator.navigate(HelpRoute) },
                onAboutClick = { navigator.navigate(AboutRoute) },
                onNavigateToLogin = { navigator.navigate(LoginRoute) }
                onNavigateToRouteMap = { navigator.navigate(RouteMapRoute)}
            )
        }
        entry<RoutePlanningRoute> {
            RoutePlanningScreen(
                onNavigateToRouteMap = { navigator.navigate(RouteMapRoute)}
            )
        }
        entry<RouteMapRoute> {
            RouteMapScreen(
                onNavigateToRoutePlanningRoute = {navigator.navigate(RoutePlanningRoute)}
            )
        }

        entry<ForgotPasswordRoute> {
            ForgotPasswordScreen(
                onBack = { navigator.navigate(LoginRoute) }
            )
        }
        entry<ProfileSettingsRoute> { ProfileSettingsScreen() }
        entry<VehicleSettingsRoute> { VehicleSettingsScreen() }
        entry<LanguageSettingsRoute> { LanguageSettingsScreen() }
        entry<HelpRoute> { HelpScreen() }
        entry<AboutRoute> { AboutScreen() }
        entry<TermsRoute> { TermsScreen() }
        entry<PrivacyRoute> { PrivacyScreen() }
    }

    NavDisplay(
        modifier = modifier,
        entries = navigationState.toEntries(entryProvider),
        onBack = { navigator.goBack() }
    )
}
