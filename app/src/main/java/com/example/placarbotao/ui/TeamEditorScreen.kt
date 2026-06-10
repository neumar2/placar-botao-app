package com.example.placarbotao.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.model.Team
import com.example.placarbotao.theme.*
import java.util.UUID

@Composable
fun TeamEditorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { AppRepository(context) }

    var customTeams by remember { mutableStateOf(repository.getCustomTeams()) }
    val defaultTeams = remember { repository.getAllTeams().filter { it.category != "Personalizado" } }

    // Campos do formulário
    var name by remember { mutableStateOf("") }
    var emblem by remember { mutableStateOf("⚽") }
    var selectedPrimaryColor by remember { mutableStateOf("#CCFF00") }
    var selectedSecondaryColor by remember { mutableStateOf("#000000") }

    val presetColors = listOf(
        "#FF0000", "#00FF00", "#0000FF", "#FFFF00", 
        "#FF00FF", "#00FFFF", "#CCFF00", "#00E676", 
        "#FF9100", "#FFFFFF", "#000000", "#795548"
    )

    fun refreshTeams() {
        customTeams = repository.getCustomTeams()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StadiumDarkBg)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "⬅ Voltar",
                color = NeonBlue,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(8.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "EDITOR DE TIMES",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = NeonLime,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.weight(1.3f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // FORMULÁRIO DE NOVO TIME
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(containerColor = StadiumDarkCard),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, StadiumDarkOutline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Criar Novo Time",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonLime,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Pré-visualização
                val parsedColor = remember(selectedPrimaryColor) {
                    try { Color(android.graphics.Color.parseColor(selectedPrimaryColor)) } catch(e: Exception) { NeonLime }
                }
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(parsedColor.copy(alpha = 0.2f))
                        .border(2.dp, parsedColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emblem, fontSize = 40.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Nome
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Time") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime,
                        focusedLabelColor = NeonLime
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Escudo / Emoji
                OutlinedTextField(
                    value = emblem,
                    onValueChange = { emblem = it.take(2) }, // Permite apenas 1 ou 2 caracteres (ex: emojis)
                    label = { Text("Símbolo (Emoji ou Iniciais)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime,
                        focusedLabelColor = NeonLime
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Cor Primária
                Text(
                    text = "Cor Primária",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = StadiumWhite,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetColors.take(6).forEach { colorHex ->
                        ColorCircle(
                            colorHex = colorHex,
                            isSelected = selectedPrimaryColor == colorHex,
                            onClick = { selectedPrimaryColor = colorHex }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetColors.drop(6).forEach { colorHex ->
                        ColorCircle(
                            colorHex = colorHex,
                            isSelected = selectedPrimaryColor == colorHex,
                            onClick = { selectedPrimaryColor = colorHex }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cor Secundária
                Text(
                    text = "Cor Secundária",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = StadiumWhite,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetColors.take(6).forEach { colorHex ->
                        ColorCircle(
                            colorHex = colorHex,
                            isSelected = selectedSecondaryColor == colorHex,
                            onClick = { selectedSecondaryColor = colorHex }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetColors.drop(6).forEach { colorHex ->
                        ColorCircle(
                            colorHex = colorHex,
                            isSelected = selectedSecondaryColor == colorHex,
                            onClick = { selectedSecondaryColor = colorHex }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isBlank()) {
                            Toast.makeText(context, "Insira um nome para o time!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val newTeam = Team(
                            id = "custom-${UUID.randomUUID()}",
                            name = name.trim(),
                            category = "Personalizado",
                            primaryColor = selectedPrimaryColor,
                            secondaryColor = selectedSecondaryColor,
                            emblem = emblem.trim()
                        )
                        repository.saveCustomTeam(newTeam)
                        Toast.makeText(context, "Time salvo com sucesso!", Toast.LENGTH_SHORT).show()
                        name = ""
                        emblem = "⚽"
                        refreshTeams()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "SALVAR TIME 💾", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // LISTAGEM DOS TIMES CUSTOMIZADOS
        Text(
            text = "Seus Times Customizados (${customTeams.size})",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = NeonLime,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            textAlign = TextAlign.Start
        )

        if (customTeams.isEmpty()) {
            Text(
                text = "Nenhum time cadastrado por você ainda.",
                color = StadiumGray,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            customTeams.forEach { team ->
                val primaryColorParsed = Color(android.graphics.Color.parseColor(team.primaryColor))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .background(StadiumDarkCard, shape = RoundedCornerShape(12.dp))
                        .border(1.dp, StadiumDarkOutline, shape = RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = team.emblem, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = team.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = StadiumWhite)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).background(primaryColorParsed, CircleShape))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Cores do Time", fontSize = 11.sp, color = StadiumGray)
                        }
                    }
                    Button(
                        onClick = {
                            repository.deleteCustomTeam(team.id)
                            refreshTeams()
                            Toast.makeText(context, "Time excluído", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRed.copy(alpha = 0.2f), contentColor = NeonRed),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("Excluir", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // TIMES PRÉ-CADASTRADOS (APENAS PARA VISUALIZAR)
        Text(
            text = "Times Oficiais Pré-cadastrados (${defaultTeams.size})",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = NeonBlue,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            textAlign = TextAlign.Start
        )

        defaultTeams.chunked(3).forEach { rowTeams ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rowTeams.forEach { team ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .padding(2.dp),
                        colors = CardDefaults.cardColors(containerColor = StadiumDarkCard.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = team.emblem, fontSize = 22.sp)
                            Text(text = team.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = StadiumWhite)
                        }
                    }
                }
                if (rowTeams.size < 3) {
                    repeat(3 - rowTeams.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun ColorCircle(
    colorHex: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = remember(colorHex) {
        try { Color(android.graphics.Color.parseColor(colorHex)) } catch(e: Exception) { Color.Gray }
    }
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) NeonLime else Color.Transparent,
                shape = CircleShape
            )
            .clickable { onClick() }
    )
}
