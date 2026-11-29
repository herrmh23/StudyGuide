package com.example.studyguide.screens

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


    @Composable
    fun HomeScreen() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(
                text = "Home",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Your study materials at a glance",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }

