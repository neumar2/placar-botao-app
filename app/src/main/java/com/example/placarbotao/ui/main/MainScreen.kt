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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.placarbotao.theme.*

@Composable
fun MainScreen(
    onNavigateToSetup: () -> Unit,
    onNavigateToTournament: () -> Unit,
    onNavigateToTeamEditor: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(64.dp))
        
        // Logo Limpa
        Text(
            text = "PLACAR BOTÃO",
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
            letterSpacing = 2.sp
        )
        Text(
            text = "PRO EDITION",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 4.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 48.dp)
        )

        // Menu Itens Premium
        PremiumMenuCard(
            title = "Partida Rápida",
            subtitle = "Configurar times e tempo",
            icon = "⚽",
            onClick = onNavigateToSetup
        )

        PremiumMenuCard(
            title = "Torneio",
            subtitle = "Mata-mata automático",
            icon = "🏆",
            onClick = onNavigateToTournament
        )

        PremiumMenuCard(
            title = "Clubes",
            subtitle = "Personalizar e gerenciar",
            icon = "🛡️",
            onClick = onNavigateToTeamEditor
        )

        PremiumMenuCard(
            title = "Configurações",
            subtitle = "Ajustes do aplicativo",
            icon = "⚙️",
            onClick = onNavigateToSettings
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun PremiumMenuCard(
    title: String,
    subtitle: String,
    icon: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 24.sp)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = PremiumTextMuted
                )
            }
        }
    }
}
