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
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.example.placarbotao.data.AppRepository
import com.example.placarbotao.model.Team
import com.example.placarbotao.theme.*
import com.example.placarbotao.ui.components.TeamCrest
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

    // Track hidden (deleted) default teams
    var hiddenDefaultTeamIds by remember { mutableStateOf(repository.getHiddenTeamIds().toSet()) }
    
    // Team being edited (null = creating new)
    var editingTeam by remember { mutableStateOf<Team?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf<Team?>(null) }

    // Campos do formulário
    var name by remember { mutableStateOf("") }
    var emblem by remember { mutableStateOf("⚽") }
    var logoUrl by remember { mutableStateOf("") }
    var selectedPrimaryColor by remember { mutableStateOf("#CCFF00") }
    var selectedSecondaryColor by remember { mutableStateOf("#000000") }

    val presetColors = listOf(
        "#FF0000", "#00FF00", "#0000FF", "#FFFF00", 
        "#FF00FF", "#00FFFF", "#CCFF00", "#00E676", 
        "#FF9100", "#FFFFFF", "#000000", "#795548"
    )

    var logoUri by remember { mutableStateOf<Uri?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, flag)
                logoUri = uri
                logoUrl = uri.toString()
            }
        }
    )

    fun refreshTeams() {
        customTeams = repository.getCustomTeams()
        hiddenDefaultTeamIds = repository.getHiddenTeamIds().toSet()
    }
    
    fun startEditingTeam(team: Team) {
        editingTeam = team
        name = team.name
        emblem = team.emblem
        logoUrl = team.logoUrl ?: ""
        selectedPrimaryColor = team.primaryColor
        selectedSecondaryColor = team.secondaryColor
    }
    
    fun cancelEditing() {
        editingTeam = null
        name = ""
        emblem = "⚽"
        logoUrl = ""
        selectedPrimaryColor = "#CCFF00"
        selectedSecondaryColor = "#000000"
    }

    // Delete confirmation dialog
    if (showDeleteConfirmDialog != null) {
        val teamToDelete = showDeleteConfirmDialog!!
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = null },
            title = { Text("Excluir Time", fontWeight = FontWeight.Bold) },
            text = { Text("Deseja ocultar \"${teamToDelete.name}\" da lista?\n\nVocê pode restaurar todos os times ocultos depois.") },
            confirmButton = {
                Button(
                    onClick = {
                        if (teamToDelete.category == "Personalizado") {
                            repository.deleteCustomTeam(teamToDelete.id)
                        } else {
                            repository.hideTeam(teamToDelete.id)
                        }
                        refreshTeams()
                        showDeleteConfirmDialog = null
                        Toast.makeText(context, "Time removido", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                color = MaterialTheme.colorScheme.secondary,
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
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.weight(1.3f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // FORMULÁRIO
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (editingTeam != null) "Editando: ${editingTeam!!.name}" else "Criar Novo Time",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (editingTeam != null) {
                        TextButton(onClick = { cancelEditing() }) {
                            Text("Cancelar", color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Pré-visualização
                val fallbackColor = MaterialTheme.colorScheme.primary
                val parsedColor = remember(selectedPrimaryColor, fallbackColor) {
                    try { Color(android.graphics.Color.parseColor(selectedPrimaryColor)) } catch(e: Exception) { fallbackColor }
                }
                val previewTeam = remember(name, emblem, logoUrl, selectedPrimaryColor, selectedSecondaryColor) {
                    Team(
                        id = "preview",
                        name = name.ifBlank { "Preview" },
                        category = "Personalizado",
                        primaryColor = selectedPrimaryColor,
                        secondaryColor = selectedSecondaryColor,
                        emblem = emblem,
                        logoUrl = logoUrl.ifBlank { null }
                    )
                }

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(parsedColor.copy(alpha = 0.2f))
                        .border(2.dp, parsedColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    TeamCrest(team = previewTeam, size = 56.dp, emojiPercent = 0.7f)
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do Time") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = emblem,
                    onValueChange = { emblem = it.take(2) },
                    label = { Text("Símbolo de Fallback (Emoji)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (logoUrl.isBlank()) "🖼️ ESCOLHER ESCUDO DA GALERIA" else "✅ ESCUDO SELECIONADO (TOCAR PARA TROCAR)", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Cor Primária
                Text("Cor Primária", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presetColors.take(6).forEach { colorHex ->
                        ColorCircle(colorHex = colorHex, isSelected = selectedPrimaryColor == colorHex, onClick = { selectedPrimaryColor = colorHex })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presetColors.drop(6).forEach { colorHex ->
                        ColorCircle(colorHex = colorHex, isSelected = selectedPrimaryColor == colorHex, onClick = { selectedPrimaryColor = colorHex })
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cor Secundária
                Text("Cor Secundária", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presetColors.take(6).forEach { colorHex ->
                        ColorCircle(colorHex = colorHex, isSelected = selectedSecondaryColor == colorHex, onClick = { selectedSecondaryColor = colorHex })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presetColors.drop(6).forEach { colorHex ->
                        ColorCircle(colorHex = colorHex, isSelected = selectedSecondaryColor == colorHex, onClick = { selectedSecondaryColor = colorHex })
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isBlank()) {
                            Toast.makeText(context, "Insira um nome para o time!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (editingTeam != null) {
                            val updatedTeam = Team(
                                id = if (editingTeam!!.category == "Personalizado") editingTeam!!.id else "custom-${UUID.randomUUID()}",
                                name = name.trim(),
                                category = "Personalizado",
                                primaryColor = selectedPrimaryColor,
                                secondaryColor = selectedSecondaryColor,
                                emblem = emblem.trim(),
                                logoUrl = logoUrl.trim().ifBlank { null },
                                drawableResName = editingTeam!!.drawableResName
                            )
                            repository.saveCustomTeam(updatedTeam)
                            if (editingTeam!!.category != "Personalizado") {
                                repository.hideTeam(editingTeam!!.id)
                            }
                            Toast.makeText(context, "Time atualizado!", Toast.LENGTH_SHORT).show()
                        } else {
                            val newTeam = Team(
                                id = "custom-${UUID.randomUUID()}",
                                name = name.trim(),
                                category = "Personalizado",
                                primaryColor = selectedPrimaryColor,
                                secondaryColor = selectedSecondaryColor,
                                emblem = emblem.trim(),
                                logoUrl = logoUrl.trim().ifBlank { null }
                            )
                            repository.saveCustomTeam(newTeam)
                            Toast.makeText(context, "Time salvo com sucesso!", Toast.LENGTH_SHORT).show()
                        }
                        cancelEditing()
                        refreshTeams()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (editingTeam != null) "SALVAR ALTERAÇÕES ✏️" else "SALVAR TIME 💾",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // LISTAGEM DOS TIMES CUSTOMIZADOS
        Text(
            text = "Seus Times Customizados (${customTeams.size})",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            textAlign = TextAlign.Start
        )

        if (customTeams.isEmpty()) {
            Text(
                text = "Nenhum time cadastrado por você ainda.",
                color = Color.Gray,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            customTeams.forEach { team ->
                val primaryColorParsed = try { Color(android.graphics.Color.parseColor(team.primaryColor)) } catch(e: Exception) { Color.Gray }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, shape = RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamCrest(team = team, size = 36.dp, emojiPercent = 0.7f)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = team.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).background(primaryColorParsed, CircleShape))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Personalizado", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                    TextButton(
                        onClick = { startEditingTeam(team) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("✏️", fontSize = 16.sp)
                    }
                    Button(
                        onClick = { showDeleteConfirmDialog = team },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.2f), contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("Excluir", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // TIMES PRÉ-CADASTRADOS
        val visibleDefaultTeams = defaultTeams.filter { it.id !in hiddenDefaultTeamIds }
        
        Text(
            text = "Times Oficiais (${visibleDefaultTeams.size})",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            textAlign = TextAlign.Start
        )

        val leagues = visibleDefaultTeams.groupBy { it.category }
        leagues.forEach { (leagueName, leagueTeams) ->
            Text(
                text = leagueName.uppercase(),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                textAlign = TextAlign.Start
            )

            leagueTeams.forEach { team ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), shape = RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamCrest(team = team, size = 32.dp, emojiPercent = 0.7f)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = team.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { startEditingTeam(team) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("✏️", fontSize = 14.sp)
                    }
                    TextButton(
                        onClick = { showDeleteConfirmDialog = team },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("🗑️", fontSize = 14.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        // Restore all button
        if (hiddenDefaultTeamIds.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    repository.restoreAllHiddenTeams()
                    refreshTeams()
                    Toast.makeText(context, "Todos os times restaurados!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("🔄 Restaurar Times Ocultos (${hiddenDefaultTeamIds.size})", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
private fun ColorCircle(
    colorHex: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = Color(android.graphics.Color.parseColor(colorHex))
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape
            )
            .clickable { onClick() }
    )
}
