package com.example.studyguide.screens

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.unit.dp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.example.studyguide.R
import androidx.compose.material3.SearchBarDefaults.colors
import androidx.compose.ui.text.font.FontWeight
import com.example.studyguide.components.OverviewCard
import com.example.studyguide.components.RecentFileCard


@Composable
    fun HomeScreen() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) { //start of outer column

            //header
            Text(
                text = "Study Guide",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ){
                Text(
                    text = "Home",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Your study materials at a glance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            //region
            //File/Folder count row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                //folder count
               OverviewCard (
                   title = "Folders",
                   count = 8,
                   icon = R.drawable.ic_folder,
                   modifier = Modifier.weight(1f)
               )

                //file count
                OverviewCard (
                    title = "Files",
                    count = 16,
                    icon = R.drawable.ic_document,
                    modifier = Modifier.weight(1f)
                )
            } //endregion

            Spacer(modifier = Modifier.height(24.dp))

            //recently added section
            Text(
                text = "Recently Added",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RecentFileCard("BinarySearchTree.pdf")
                RecentFileCard("EigenvaluesAndTheirUse.pdf")
            }

        } // end of starter column
    }

