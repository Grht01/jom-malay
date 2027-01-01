package com.jommalay.learning.presentation.screens.lesson

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.jommalay.learning.LocalContainer
import com.jommalay.learning.domain.models.Sentence
import com.jommalay.learning.domain.models.Word
import com.jommalay.learning.presentation.LocalSettings
import com.jommalay.learning.presentation.components.JomCard
import com.jommalay.learning.presentation.components.SentenceBlock

/** The example sentence of a word. */
@Composable
fun LessonExample(word: Word) {
    val content = LocalContainer.current.content
    val sentence by produceState<Sentence?>(null, word.id) { value = content.exampleOf(word.id) }
    sentence?.let {
        JomCard {
            Text("Example", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            SentenceBlock(it, LocalSettings.current.translation)
        }
    }
}
