package com.example.placarbotao.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.example.placarbotao.*
import com.example.placarbotao.theme.NeonBlue
import com.example.placarbotao.theme.NeonLime

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Title Block
        Text(
            text = "⚽ PLACAR BOTÃO",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = NeonLime,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "FUTEBOL DE MESA PREMIUM",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = NeonBlue,
            letterSpacing = 3.sp,
            modifier = Modifier.padding(top = 4.dp),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Menu Options
        MenuCard(
            title = "⚽ Partida Rápida",
            description = "Placar, cronômetro configurável, shot clock e comandos por voz.",
            color = NeonLime,
            onClick = { onItemClick(Settings) }
        )

        MenuCard(
            title = "🏆 Modo Torneio",
            description = "Chaveamento mata-mata automático com 4, 8 ou 16 times.",
            color = NeonBlue,
            onClick = { onItemClick(Tournament) }
        )

        MenuCard(
            title = "🎨 Editor de Times",
            description = "Crie times personalizados, escolha cores exclusivas e brasões.",
            color = Color(0xFFE040FB),
            onClick = { onItemClick(TeamEditor) }
        )

        MenuCard(
            title = "📊 Histórico & Estatísticas",
            description = "Veja súmulas de jogos anteriores e estatísticas gerais dos times.",
            color = Color(0xFF00E676),
            onClick = { onItemClick(Stats) }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MenuCard(
    title: String,
    description: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(listOf(color.copy(alpha = 0.6f), color.copy(alpha = 0.1f)))
        )
    ) {
        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                lineHeight = 20.sp
            )
        }
    }
}
