package com.example.placarbotao.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.placarbotao.model.Team

import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource

@Composable
fun TeamCrest(
    team: Team,
    size: Dp,
    modifier: Modifier = Modifier,
    emojiPercent: Float = 0.8f
) {
    val context = LocalContext.current
    val finalDrawableRes = team.drawableRes ?: remember(team.drawableResName) {
        if (!team.drawableResName.isNullOrEmpty()) {
            val resId = context.resources.getIdentifier(team.drawableResName, "drawable", context.packageName)
            if (resId != 0) resId else null
        } else {
            null
        }
    }

    if (!team.logoUrl.isNullOrEmpty()) {
        val request = ImageRequest.Builder(context)
            .data(team.logoUrl)
            .setHeader("User-Agent", "Mozilla/5.0")
            .build()
            
        SubcomposeAsyncImage(
            model = request,
            contentDescription = "Escudo do ${team.name}",
            modifier = modifier.size(size),
            alignment = Alignment.Center,
            error = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
                    Text(text = team.emblem, fontSize = (size.value * emojiPercent).sp)
                }
            },
            loading = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size)) {
                    Text(text = team.emblem, fontSize = (size.value * emojiPercent).sp)
                }
            }
        )
    } else if (finalDrawableRes != null) {
        Image(
            painter = painterResource(id = finalDrawableRes),
            contentDescription = "Escudo do ${team.name}",
            modifier = modifier.size(size),
            alignment = Alignment.Center
        )
    } else {
        Box(contentAlignment = Alignment.Center, modifier = modifier.size(size)) {
            Text(text = team.emblem, fontSize = (size.value * emojiPercent).sp)
        }
    }
}
