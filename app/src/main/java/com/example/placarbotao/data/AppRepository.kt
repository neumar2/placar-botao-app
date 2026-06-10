package com.example.placarbotao.data

import android.content.Context
import android.content.SharedPreferences
import com.example.placarbotao.model.DefaultTeams
import com.example.placarbotao.model.Match
import com.example.placarbotao.model.Team
import com.example.placarbotao.model.Tournament
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AppRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("placar_botao_prefs", Context.MODE_PRIVATE)
    private val json = Json { 
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val KEY_CUSTOM_TEAMS = "custom_teams"
    private val KEY_MATCH_HISTORY = "match_history"
    private val KEY_ACTIVE_TOURNAMENT = "active_tournament"
    private val KEY_APP_THEME = "app_theme"

    // --- APP SETTINGS ---
    fun getAppTheme(): String {
        return prefs.getString(KEY_APP_THEME, "DARK_NEON") ?: "DARK_NEON"
    }

    fun setAppTheme(theme: String) {
        prefs.edit().putString(KEY_APP_THEME, theme).apply()
    }

    // --- CUSTOM TEAMS ---
    fun getCustomTeams(): List<Team> {
        val jsonString = prefs.getString(KEY_CUSTOM_TEAMS, null) ?: return emptyList()
        return try {
            json.decodeFromString<List<Team>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveCustomTeam(team: Team) {
        val current = getCustomTeams().toMutableList()
        val index = current.indexOfFirst { it.id == team.id }
        if (index >= 0) {
            current[index] = team
        } else {
            current.add(team)
        }
        prefs.edit().putString(KEY_CUSTOM_TEAMS, json.encodeToString(current)).apply()
    }

    fun deleteCustomTeam(teamId: String) {
        val current = getCustomTeams().filter { it.id != teamId }
        prefs.edit().putString(KEY_CUSTOM_TEAMS, json.encodeToString(current)).apply()
    }

    fun getAllTeams(): List<Team> {
        return DefaultTeams.list + getCustomTeams()
    }

    // --- MATCH HISTORY ---
    fun getMatches(): List<Match> {
        val jsonString = prefs.getString(KEY_MATCH_HISTORY, null) ?: return emptyList()
        return try {
            json.decodeFromString<List<Match>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveMatch(match: Match) {
        val current = getMatches().toMutableList()
        current.add(0, match) // Adiciona no início (mais recente primeiro)
        prefs.edit().putString(KEY_MATCH_HISTORY, json.encodeToString(current)).apply()
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_MATCH_HISTORY).apply()
    }

    // --- ACTIVE TOURNAMENT ---
    fun getActiveTournament(): Tournament? {
        val jsonString = prefs.getString(KEY_ACTIVE_TOURNAMENT, null) ?: return null
        return try {
            json.decodeFromString<Tournament>(jsonString)
        } catch (e: Exception) {
            null
        }
    }

    fun saveActiveTournament(tournament: Tournament?) {
        if (tournament == null) {
            prefs.edit().remove(KEY_ACTIVE_TOURNAMENT).apply()
        } else {
            prefs.edit().putString(KEY_ACTIVE_TOURNAMENT, json.encodeToString(tournament)).apply()
        }
    }

    // --- HIDDEN TEAMS (for hiding/deleting default teams) ---
    private val KEY_HIDDEN_TEAMS = "hidden_team_ids"

    fun getHiddenTeamIds(): Set<String> {
        return prefs.getStringSet(KEY_HIDDEN_TEAMS, emptySet())?.toSet() ?: emptySet()
    }

    fun hideTeam(teamId: String) {
        val current = getHiddenTeamIds().toMutableSet()
        current.add(teamId)
        prefs.edit().putStringSet(KEY_HIDDEN_TEAMS, current).apply()
    }

    fun restoreAllHiddenTeams() {
        prefs.edit().remove(KEY_HIDDEN_TEAMS).apply()
    }

    // Override getAllTeams to exclude hidden ones
    fun getVisibleTeams(): List<Team> {
        val hidden = getHiddenTeamIds()
        return DefaultTeams.list.filter { it.id !in hidden } + getCustomTeams()
    }
}
