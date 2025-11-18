package id.antasari.lunarmind.ui.navigation

// ONBOARDING

// MAIN
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import id.antasari.lunarmind.ui.AskNameScreen
import id.antasari.lunarmind.ui.EditEntryScreen
import id.antasari.lunarmind.ui.HelloScreen
import id.antasari.lunarmind.ui.HomeScreen
import id.antasari.lunarmind.ui.NewEntryScreen
import id.antasari.lunarmind.ui.NoteDetailScreen
import id.antasari.lunarmind.ui.StartJournalingScreen
import id.antasari.lunarmind.ui.WelcomeScreen
import id.antasari.lunarmind.ui.calendar.CalendarScreen
import id.antasari.lunarmind.ui.extrascreen.InsightsScreen
import id.antasari.lunarmind.ui.extrascreen.SettingsScreen


@Composable
fun AppNavHost(
    navController: NavHostController,
    storedName: String?,
    hasCompletedOnboarding: Boolean,
    onSaveUserName: (String) -> Unit,
    onSetOnboardingCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Mulai berdasarkan FLAG onboarding
    val start = if (hasCompletedOnboarding) Routes.HOME else Routes.ONBOARD_WELCOME

    NavHost(
        navController = navController,
        startDestination = start,
        modifier = modifier
    ) {
        // ===== ONBOARDING =====
        composable(Routes.ONBOARD_WELCOME) {
            WelcomeScreen(
                onGetStarted = { navController.navigate(Routes.ONBOARD_ASKNAME) },
                onLoginRestore = { navController.navigate(Routes.ONBOARD_ASKNAME) }
            )
        }

        composable(Routes.ONBOARD_ASKNAME) {
            AskNameScreen(
                onConfirm = { typed ->
                    onSaveUserName(typed)
                    navController.navigate(Routes.ONBOARD_HELLO)
                },
                onSkip = { navController.navigate(Routes.ONBOARD_HELLO) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.ONBOARD_HELLO) {
            HelloScreen(
                userName = storedName ?: "",
                onNext = { navController.navigate(Routes.ONBOARD_CTA) }
            )
        }

        composable(Routes.ONBOARD_CTA) {
            StartJournalingScreen(
                onGotIt = {
                    onSetOnboardingCompleted()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARD_WELCOME) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ===== MAIN =====
        composable(Routes.HOME) {
            HomeScreen(
                userName = storedName,
                onOpenEntry = { id -> navController.navigate("detail/$id") }
            )
        }
        composable(Routes.CALENDAR) {
            CalendarScreen(onNavigate = { id -> navController.navigate("edit/$id") })
        }
        composable("insights") {
            InsightsScreen(
                onTryTemplates = {
                    navController.navigate("templates")
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(userName = storedName)
        }

        // ===== ENTRY FLOW =====
        composable(Routes.NEW) {
            NewEntryScreen(
                onBack = { navController.popBackStack() },
                onSaved = { newId ->
                    navController.popBackStack()
                    navController.navigate("detail/$newId") { launchSingleTop = true }
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("entryId") { type = NavType.IntType })
        ) { back ->
            val id = back.arguments?.getInt("entryId") ?: -1
            NoteDetailScreen(
                entryId = id,
                onBack = { navController.popBackStack() },
                onDeleted = { navController.popBackStack() },
                onEdit = { eid -> navController.navigate("edit/$eid") }
            )
        }

        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("entryId") { type = NavType.IntType })
        ) { back ->
            val id = back.arguments?.getInt("entryId") ?: -1
            EditEntryScreen(
                entryId = id,
                onBack = { navController.popBackStack() },
                onSaved = { savedId ->
                    navController.popBackStack()
                    navController.navigate("detail/$savedId") { launchSingleTop = true }
                }
            )
        }
    }
}