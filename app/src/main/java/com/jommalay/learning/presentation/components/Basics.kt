package com.jommalay.learning.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jommalay.learning.R
import com.jommalay.learning.domain.models.Avatar
import com.jommalay.learning.domain.models.Category
import com.jommalay.learning.domain.models.Sentence
import com.jommalay.learning.domain.models.TranslationMode
import com.jommalay.learning.presentation.theme.Spacing
import com.jommalay.learning.presentation.theme.bengali

/** The app's standard white card. With [onClick] the whole card can be tapped. */
@Composable
fun JomCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = MaterialTheme.colorScheme.surface,
    border: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    content: @Composable ColumnScope.() -> Unit,
) {
    val body: @Composable () -> Unit = {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            content = content,
        )
    }
    val shape = MaterialTheme.shapes.large
    if (onClick == null) {
        Surface(modifier.fillMaxWidth(), shape = shape, color = color, border = border, content = body)
    } else {
        Surface(onClick, modifier.fillMaxWidth(), shape = shape, color = color, border = border, content = body)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: @Composable (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        action?.invoke()
    }
}

/** Title bar for every screen that opens on top of a tab. */
@Composable
fun BackBar(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = Spacing.xs, vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onBack) { Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back") }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = Spacing.sm)
                .semantics { heading() },
        )
        actions()
    }
}

/** English and Bangla below each other, following the user's translation setting. */
@Composable
fun Translation(
    english: String,
    bengali: String,
    mode: TranslationMode,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign: TextAlign = TextAlign.Start,
) {
    Column(modifier, horizontalAlignment = if (textAlign == TextAlign.Center) Alignment.CenterHorizontally else Alignment.Start) {
        if (mode.showsEnglish) Text(english, style = style, color = color, textAlign = textAlign)
        if (mode.showsBengali) Text(bengali, style = style.bengali(), color = color, textAlign = textAlign)
    }
}

@Composable
fun SentenceBlock(sentence: Sentence, mode: TranslationMode, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(sentence.malay, style = MaterialTheme.typography.titleMedium)
            Translation(sentence.english, sentence.bengali, mode)
        }
        SpeakButton(sentence.malay)
    }
}

/** A colored circle with an icon, used for topics, modes and badges. */
@Composable
fun IconBadge(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    background: Color = MaterialTheme.colorScheme.primaryContainer,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.55f))
    }
}

@Composable
fun AvatarImage(name: String, modifier: Modifier = Modifier, size: Dp = 48.dp) {
    val avatar = Avatar.entries.firstOrNull { it.name == name } ?: Avatar.TAPIR
    Image(
        painter = painterResource(avatar.picture),
        contentDescription = "Profile picture: ${avatar.label}",
        modifier = modifier
            .size(size)
            .clip(CircleShape),
    )
}

@get:DrawableRes
val Avatar.picture: Int
    get() = when (this) {
        Avatar.TAPIR -> R.drawable.avatar_tapir
        Avatar.CAT -> R.drawable.avatar_cat
        Avatar.HORNBILL -> R.drawable.avatar_hornbill
        Avatar.HIBISCUS -> R.drawable.avatar_hibiscus
        Avatar.KITE -> R.drawable.avatar_kite
        Avatar.DURIAN -> R.drawable.avatar_durian
    }

val Avatar.label: String
    get() = when (this) {
        Avatar.TAPIR -> "Tapi the tapir"
        Avatar.CAT -> "Cat"
        Avatar.HORNBILL -> "Hornbill"
        Avatar.HIBISCUS -> "Hibiscus"
        Avatar.KITE -> "Moon kite"
        Avatar.DURIAN -> "Durian"
    }

@get:DrawableRes
val Category.icon: Int
    get() = when (this) {
        Category.BASICS -> R.drawable.ic_cat_basics
        Category.CONVERSATION -> R.drawable.ic_cat_conversation
        Category.NUMBERS -> R.drawable.ic_cat_numbers
        Category.FOOD -> R.drawable.ic_cat_food
        Category.TRAVEL -> R.drawable.ic_cat_travel
        Category.SHOPPING -> R.drawable.ic_cat_shopping
        Category.FAMILY -> R.drawable.ic_cat_family
        Category.WORK -> R.drawable.ic_cat_work
        Category.GRAMMAR -> R.drawable.ic_cat_grammar
        Category.EXPRESSIONS -> R.drawable.ic_cat_expressions
    }

/** Shown when a list has nothing in it. Always says what the user can do next. */
@Composable
fun EmptyState(title: String, body: String, modifier: Modifier = Modifier, action: @Composable (() -> Unit)? = null) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Image(painterResource(R.drawable.art_tapi_sad), contentDescription = null, modifier = Modifier.size(120.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        action?.invoke()
    }
}

/** A small pill, for a level, a time or an XP amount. */
@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    background: Color = MaterialTheme.colorScheme.secondaryContainer,
    tint: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Row(
        modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = Spacing.md, vertical = 6.dp)
            .semantics(mergeDescendants = true) { contentDescription = text },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        if (icon != null) Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}
