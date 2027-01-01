package com.jommalay.learning.presentation.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jommalay.learning.R
import com.jommalay.learning.presentation.components.BackBar
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.ScreenColumn
import com.jommalay.learning.presentation.theme.Spacing

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
    Column(
        Modifier
            .fillMaxSize()
            .testTag("about"),
    ) {
        BackBar("About", onBack)
        ScreenColumn {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Image(painterResource(R.drawable.art_tapi_happy), contentDescription = "Tapi the tapir", modifier = Modifier.size(150.dp))
                Text("Jom Malay", style = MaterialTheme.typography.headlineLarge)
                Text("Version $version", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "“Jom” is how Malaysians say “let's go”. This app teaches Bahasa Melayu as it is used in Malaysia, step by step and fully offline.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
            Info("Your privacy", "No account, no ads and no internet access. Your progress never leaves this phone.")
            Info("Meet Tapi", "Tapi is a Malayan tapir. “Tapi” is also the everyday word for “but”, so she always has one more thing to say.")
            Info(
                "About the lessons",
                "The lessons follow standard Malaysian usage and point out formal and everyday forms. They have not been checked by a native speaker yet.",
            )
            Info(
                "Open source",
                "The code is under the MIT License. Nunito and Hind Siliguri are under the SIL Open Font License. " +
                    "Icons are Material Symbols by Google, under the Apache License 2.0. All illustrations were drawn for this app.",
            )
        }
    }
}

@Composable
private fun Info(title: String, body: String) {
    JomCard {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
