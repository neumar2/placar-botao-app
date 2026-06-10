package com.example.placarbotao.model

import com.example.placarbotao.R
import kotlinx.serialization.Serializable

@Serializable
data class Team(
    val id: String,
    val name: String,
    val category: String, // "Brasileirão", "Premier League", "La Liga", "Champions League", "Seleções", "Personalizado"
    val primaryColor: String, // Hex string (ex: "#FF0000")
    val secondaryColor: String, // Hex string (ex: "#000000")
    val emblem: String = "⚽", // Emoji ou iniciais
    val logoUrl: String? = null, // URL ou URI local (da galeria)
    val drawableResName: String? = null, // Nome do Resource local embarcado (persistido)
    @kotlinx.serialization.Transient val drawableRes: Int? = null // ID do Resource local embarcado
)

object DefaultTeams {
    val list = listOf(
        // Brasileirão
        Team("br-fla", "Flamengo", "Brasileirão", "#E30613", "#000000", "🔴", drawableResName = "br_fla", drawableRes = R.drawable.br_fla),
        Team("br-pal", "Palmeiras", "Brasileirão", "#045434", "#FFFFFF", "🟢", drawableResName = "br_pal", drawableRes = R.drawable.br_pal),
        Team("br-spa", "São Paulo", "Brasileirão", "#FF0000", "#000000", "🇾🇪", drawableResName = "br_spa", drawableRes = R.drawable.br_spa),
        Team("br-cor", "Corinthians", "Brasileirão", "#FFFFFF", "#000000", "⚫", drawableResName = "br_cor", drawableRes = R.drawable.br_cor),
        Team("br-san", "Santos", "Brasileirão", "#FFFFFF", "#000000", "🐳", drawableResName = "br_san", drawableRes = R.drawable.br_san),
        Team("br-gre", "Grêmio", "Brasileirão", "#0D80BF", "#FFFFFF", "🔵", drawableResName = "br_gre", drawableRes = R.drawable.br_gre),
        Team("br-int", "Internacional", "Brasileirão", "#E30613", "#FFFFFF", "🔴", drawableResName = "br_int", drawableRes = R.drawable.br_int),
        Team("br-cam", "Atlético-MG", "Brasileirão", "#000000", "#FFFFFF", "🐔", drawableResName = "br_cam", drawableRes = R.drawable.br_cam),
        Team("br-cru", "Cruzeiro", "Brasileirão", "#0033A0", "#FFFFFF", "🦊", drawableResName = "br_cru", drawableRes = R.drawable.br_cru),
        Team("br-bot", "Botafogo", "Brasileirão", "#000000", "#FFFFFF", "⭐️", drawableResName = "br_bot", drawableRes = R.drawable.br_bot),
        Team("br-vas", "Vasco", "Brasileirão", "#000000", "#FFFFFF", "💢", drawableResName = "br_vas", drawableRes = R.drawable.br_vas),
        Team("br-flu", "Fluminense", "Brasileirão", "#800020", "#007A33", "🇭🇺", drawableResName = "br_flu", drawableRes = R.drawable.br_flu),
        Team("br-bah", "Bahia", "Brasileirão", "#005BA3", "#E30613", "🔵", drawableResName = "br_bah", drawableRes = R.drawable.br_bah),
        Team("br-for", "Fortaleza", "Brasileirão", "#10499C", "#E30613", "🦁", drawableResName = "br_for", drawableRes = R.drawable.br_for),
        Team("br-cap", "Athletico-PR", "Brasileirão", "#E30613", "#000000", "🌪️", drawableResName = "br_cap", drawableRes = R.drawable.br_cap),
        Team("br-vit", "Vitória", "Brasileirão", "#E30613", "#000000", "🦁", drawableResName = "br_vit", drawableRes = R.drawable.br_vit),
        Team("br-cui", "Cuiabá", "Brasileirão", "#008000", "#FFDF00", "🔰", drawableResName = "br_cui", drawableRes = R.drawable.br_cui),
        
        // Premier League
        Team("eu-mci", "Man City", "Premier League", "#6CABDD", "#FFFFFF", "🦈", drawableResName = "eu_mci", drawableRes = R.drawable.eu_mci),
        Team("eu-liv", "Liverpool", "Premier League", "#C8102E", "#F6EB61", "🔴", drawableResName = "eu_liv", drawableRes = R.drawable.eu_liv),
        Team("eu-ars", "Arsenal", "Premier League", "#EF0107", "#FFFFFF", "🔫", drawableResName = "eu_ars", drawableRes = R.drawable.eu_ars),
        Team("eu-che", "Chelsea", "Premier League", "#034694", "#EE242C", "🦁", drawableResName = "eu_che", drawableRes = R.drawable.eu_che),
        Team("eu-mun", "Man United", "Premier League", "#DA291C", "#FBE122", "😈", drawableResName = "eu_mun", drawableRes = R.drawable.eu_mun),
        
        // La Liga
        Team("eu-rma", "Real Madrid", "La Liga", "#FFFFFF", "#002060", "👑", drawableResName = "eu_rma", drawableRes = R.drawable.eu_rma),
        Team("eu-bar", "Barcelona", "La Liga", "#004D98", "#A50044", "🔵", drawableResName = "eu_bar", drawableRes = R.drawable.eu_bar),
        Team("eu-atm", "Atlético Madrid", "La Liga", "#CB3524", "#004D98", "🔴", drawableResName = "eu_atm", drawableRes = R.drawable.eu_atm),

        // Champions League & Resto do Mundo
        Team("eu-bay", "Bayern", "Champions League", "#DC052D", "#0066B2", "🔴", drawableResName = "eu_bay", drawableRes = R.drawable.eu_bay),
        Team("eu-bvb", "Dortmund", "Champions League", "#FDE100", "#000000", "🐝", drawableResName = "eu_bvb", drawableRes = R.drawable.eu_bvb),
        Team("eu-psg", "PSG", "Champions League", "#001C3F", "#E30613", "🗼", drawableResName = "eu_psg", drawableRes = R.drawable.eu_psg),
        Team("eu-juv", "Juventus", "Champions League", "#000000", "#FFFFFF", "🦓", drawableResName = "eu_juv", drawableRes = R.drawable.eu_juv),
        Team("eu-mil", "AC Milan", "Champions League", "#E30613", "#000000", "🔴", drawableResName = "eu_mil", drawableRes = R.drawable.eu_mil),
        Team("eu-int", "Inter de Milão", "Champions League", "#00539B", "#000000", "🔵", drawableResName = "eu_int", drawableRes = R.drawable.eu_int),

        // Seleções
        Team("se-bra", "Brasil", "Seleções", "#FFDF00", "#009B3A", "🇧🇷", drawableResName = "se_bra", drawableRes = R.drawable.se_bra),
        Team("se-arg", "Argentina", "Seleções", "#75AADB", "#FFFFFF", "🇦🇷", drawableResName = null, drawableRes = null),
        Team("se-fra", "França", "Seleções", "#002395", "#FFFFFF", "🇫🇷", drawableResName = "se_fra", drawableRes = R.drawable.se_fra),
        Team("se-ale", "Alemanha", "Seleções", "#FFFFFF", "#000000", "🇩🇪", drawableResName = "se_ale", drawableRes = R.drawable.se_ale),
        Team("se-ita", "Itália", "Seleções", "#003366", "#FFFFFF", "🇮🇹", drawableResName = null, drawableRes = null),
        Team("se-esp", "Espanha", "Seleções", "#C60B1E", "#FFC400", "🇪🇸", drawableResName = "se_esp", drawableRes = R.drawable.se_esp),
        Team("se-ing", "Inglaterra", "Seleções", "#FFFFFF", "#CE1126", "🏴", drawableResName = null, drawableRes = null)
    )
}
