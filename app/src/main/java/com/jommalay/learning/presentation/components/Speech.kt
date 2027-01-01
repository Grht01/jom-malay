package com.jommalay.learning.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jommalay.learning.LocalContainer
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.AppSettings
import com.jommalay.learning.domain.models.SpeechSpeed
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.theme.Spacing
import com.jommalay.learning.services.tts.MalaySpeaker
import com.jommalay.learning.services.tts.VoiceStatus

/**
 * Plays [text] in Malay. If the phone has no Malay voice, the button stays useful: it explains
 * how to get one.
 */
@Composable
fun SpeakButton(text: String, modifier: Modifier = Modifier, size: Dp = 48.dp, slow: Boolean = false) {
    val speaker = LocalContainer.current.speaker
    val settings = LocalSettings.current
    val status by speaker.status.collectAsStateWithLifecycle()
    val speaking by speaker.speaking.collectAsStateWithLifecycle()
    var showHelp by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (speaking == text) 1.15f else 1f, label = "speaking")

    Surface(
        onClick = {
            if (status == VoiceStatus.READY) speaker.speak(text, settings.rate(slow)) else showHelp = true
        },
        shape = CircleShape,
        color = if (speaking == text) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
        contentColor = if (speaking == text) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
            .size(size)
            .scale(scale),
    ) {
        Icon(
            painter = painterResource(if (slow) R.drawable.ic_slow else R.drawable.ic_volume),
            contentDescription = if (slow) "Play slowly: $text" else "Play: $text",
            modifier = Modifier
                .size(size)
                .scale(0.5f),
        )
    }
    if (showHelp) VoiceHelpDialog(onDismiss = { showHelp = false })
}

/** Play and slow replay next to each other. */
@Composable
fun SpeakButtons(text: String, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    Row(modifier, Arrangement.spacedBy(Spacing.md), Alignment.CenterVertically) {
        SpeakButton(text, size = size)
        SpeakButton(text, size = size * 0.75f, slow = true)
    }
}

/** Says [text] once when it appears, if the user wants that and a voice is ready. */
@Composable
fun AutoSpeak(text: String, always: Boolean = false) {
    val speaker = LocalContainer.current.speaker
    val settings = LocalSettings.current
    LaunchedEffect(text) {
        if ((always || settings.autoPlay) && speaker.status.value == VoiceStatus.READY) {
            speaker.speak(text, settings.rate(slow = false))
        }
    }
}

private fun AppSettings.rate(slow: Boolean): Float = if (slow) SpeechSpeed.SLOW.rate else speechSpeed.rate

@Composable
fun VoiceHelpDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    JomDialog(
        title = "Add a Malay voice",
        confirm = "Open speech settings",
        onConfirm = {
            MalaySpeaker.openVoiceSettings(context)
            onDismiss()
        },
        dismiss = "Not now",
        onDismiss = onDismiss,
    ) {
        Text(
            "Your phone does not have a Malay voice yet. In the speech settings, choose your speech engine, " +
                "open its voice data and download Malay (Malaysia).",
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            "You need internet only once, for that download. All lessons work without the voice too: " +
                "listening questions become reading questions.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
