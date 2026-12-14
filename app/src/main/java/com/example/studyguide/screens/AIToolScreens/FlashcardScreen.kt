package com.example.studyguide.screens.AIToolScreens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.studyguide.models.AITemplates.FlashcardDeck
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.res.painterResource
import com.example.studyguide.R

@Composable
fun FlashcardScreen(
    deck: FlashcardDeck,
    onExit: () -> Unit
) {
    if(deck.cards.isEmpty()) {
        Column {
            Text("No flashcards available.")
            TextButton (onClick = onExit) {
                Text("Exit")
            }
        }
        return
    }

    var currentIndex by rememberSaveable(deck) {
        mutableStateOf(0)
    }

    var isFlipped by rememberSaveable(deck) {
        mutableStateOf(false)
    }

    val currentCard = deck.cards[currentIndex]
    val totalCards = deck.cards.size

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(
            onClick = onExit,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Exit Flashcards")
        }

        Text(
            text = deck.title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Card ${currentIndex + 1} of $totalCards",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Spacer(modifier = Modifier.height(20.dp))

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = {
                (currentIndex + 1).toFloat() / totalCards
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            onClick = {isFlipped = !isFlipped},
            modifier = Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = if (isFlipped) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            )
        ) {

            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = if(isFlipped) "Answer" else "Question",
                    style = MaterialTheme.typography.labelLarge
                )

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text =
                            if(isFlipped) currentCard.back
                            else currentCard.front,
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = "Tap to flip",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
//            Text(
//                text = "${currentIndex + 1} / $totalCards",
//                style = MaterialTheme.typography.titleMedium,
//                color = MaterialTheme.colorScheme.onSurfaceVariant
//            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    24.dp,
                    Alignment.CenterHorizontally
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Previous flashcard
                FilledTonalIconButton(
                    onClick = {
                        currentIndex--
                        isFlipped = false
                    },
                    enabled = currentIndex > 0,
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_left),
                        contentDescription = "Previous flashcard",
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Restart deck
                OutlinedIconButton(
                    onClick = {
                        currentIndex = 0
                        isFlipped = false
                    },
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_reset),
                        contentDescription = "Restart deck",
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Next flashcard
                FilledIconButton(
                    onClick = {
                        currentIndex++
                        isFlipped = false
                    },
                    enabled = currentIndex < totalCards - 1,
                    modifier = Modifier.size(64.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron),
                        contentDescription = "Next flashcard",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

        }
    }
}
