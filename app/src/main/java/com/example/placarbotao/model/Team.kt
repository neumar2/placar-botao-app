package com.example.placarbotao.model

import kotlinx.serialization.Serializable

@Serializable
data class Team(
    val id: String,
    val name: String,
    val category: String, // "Brasileiro", "Europeu", "Seleção", "Personalizado"
    val primaryColor: String, // Hex string (ex: "#FF0000")
    val secondaryColor: String, // Hex string (ex: "#000000")
    val emblem: String // Emoji ou iniciais
)

object DefaultTeams {
    val list = listOf(
        // Brasileiros
        Team("br-fla", "Flamengo", "Brasileiro", "#E30613", "#000000", "🔴"),
        Team("br-pal", "Palmeiras", "Brasileiro", "#045434", "#FFFFFF", "🟢"),
        Team("br-spa", "São Paulo", "Brasileiro", "#FF0000", "#000000", "🇾🇪"),
        Team("br-cor", "Corinthians", "Brasileiro", "#FFFFFF", "#000000", "⚫"),
        Team("br-san", "Santos", "Brasileiro", "#FFFFFF", "#000000", "🐳"),
        Team("br-gre", "Grêmio", "Brasileiro", "#0D80BF", "#FFFFFF", "🔵"),
        Team("br-int", "Internacional", "Brasileiro", "#E30613", "#FFFFFF", "🔴"),
        Team("br-cam", "Atlético-MG", "Brasileiro", "#000000", "#FFFFFF", "🐔"),
        Team("br-cru", "Cruzeiro", "Brasileiro", "#0033A0", "#FFFFFF", "🦊"),
        Team("br-bot", "Botafogo", "Brasileiro", "#000000", "#FFFFFF", "⭐️"),
        Team("br-vas", "Vasco", "Brasileiro", "#000000", "#FFFFFF", "💢"),
        Team("br-flu", "Fluminense", "Brasileiro", "#800020", "#007A33", "🇭🇺"),

        // Europeus
        Team("eu-rma", "Real Madrid", "Europeu", "#FFFFFF", "#002060", "👑"),
        Team("eu-bar", "Barcelona", "Europeu", "#004D98", "#A50044", "🔵🔴"),
        Team("eu-mci", "Man City", "Europeu", "#6CABDD", "#FFFFFF", "🦈"),
        Team("eu-liv", "Liverpool", "Europeu", "#C8102E", "#F6EB61", "🔴"),
        Team("eu-bay", "Bayern", "Europeu", "#DC052D", "#0066B2", "🔴"),
        Team("eu-psg", "PSG", "Europeu", "#001C3F", "#E30613", "🗼"),
        Team("eu-juv", "Juventus", "Europeu", "#000000", "#FFFFFF", "🦓"),
        Team("eu-che", "Chelsea", "Europeu", "#034694", "#EE242C", "🦁"),
        Team("eu-ars", "Arsenal", "Europeu", "#EF0107", "#FFFFFF", "🔫"),

        // Seleções
        Team("se-bra", "Brasil", "Seleção", "#FFDF00", "#009B3A", "🇧🇷"),
        Team("se-arg", "Argentina", "Seleção", "#75AADB", "#FFFFFF", "🇦🇷"),
        Team("se-fra", "França", "Seleção", "#002395", "#FFFFFF", "🇫🇷"),
        Team("se-ale", "Alemanha", "Seleção", "#FFFFFF", "#000000", "🇩🇪"),
        Team("se-ita", "Itália", "Seleção", "#003366", "#FFFFFF", "🇮🇹"),
        Team("se-esp", "Espanha", "Seleção", "#C60B1E", "#FFC400", "🇪🇸"),
        Team("se-ing", "Inglaterra", "Seleção", "#FFFFFF", "#CE1126", "🏴󠁧󠁢󠁥󠁮󠁧󠁿"),
        Team("se-por", "Portugal", "Seleção", "#FF0000", "#006600", "🇵🇹"),
        Team("se-uru", "Uruguai", "Seleção", "#0081C6", "#FFFFFF", "🇺🇾")
    )
}
