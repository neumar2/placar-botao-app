package com.example.placarbotao

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.placarbotao.ui.*
import com.example.placarbotao.ui.main.MainScreen

@Composable
fun MainNavigation() {
    val backStack = rememberNavBackStack(Main)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Main> {
                MainScreen(
                    onNavigateToSetup = { backStack.add(Setup) },
                    onNavigateToTournament = { backStack.add(Tournament) },
                    onNavigateToTeamEditor = { backStack.add(TeamEditor) },
                    onNavigateToSettings = { backStack.add(AppSettings) },
                    modifier = Modifier.safeDrawingPadding().padding(16.dp)
                )
            }
            entry<Setup> {
                SetupScreen(
                    onNavigate = { navKey -> backStack.add(navKey) },
                    onBack = { backStack.removeLastOrNull() },
                    modifier = Modifier.safeDrawingPadding().padding(16.dp)
                )
            }
            entry<AppSettings> {
                SettingsScreen(
                    onBack = { backStack.removeLastOrNull() },
                    modifier = Modifier.safeDrawingPadding().padding(16.dp)
                )
            }
            entry<Game> { key ->
                GameScreen(
                    args = key,
                    onBack = { backStack.removeLastOrNull() },
                    modifier = Modifier.safeDrawingPadding().padding(16.dp)
                )
            }
            entry<TeamEditor> {
                TeamEditorScreen(
                    onBack = { backStack.removeLastOrNull() },
                    modifier = Modifier.safeDrawingPadding().padding(16.dp)
                )
            }
            entry<Tournament> {
                TournamentScreen(
                    onNavigate = { navKey -> backStack.add(navKey) },
                    onBack = { backStack.removeLastOrNull() },
                    modifier = Modifier.safeDrawingPadding().padding(16.dp)
                )
            }
            entry<Stats> {
                StatsScreen(
                    onBack = { backStack.removeLastOrNull() },
                    modifier = Modifier.safeDrawingPadding().padding(16.dp)
                )
            }
        }
    )
}
