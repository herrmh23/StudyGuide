package com.example.studyguide.screens

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.unit.dp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.res.painterResource
import com.example.studyguide.R
import androidx.compose.material3.SearchBarDefaults.colors
import androidx.compose.ui.text.font.FontWeight
import com.example.studyguide.components.OverviewCard
import com.example.studyguide.components.RecentFileCard
import com.example.studyguide.viewModels.LibraryViewModel
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll


@Composable
    fun HomeScreen(
    scrollState: ScrollState = rememberScrollState(),
    libraryViewModel: LibraryViewModel
    ) {

        //shared data
        val folders = libraryViewModel.folders
        val files = libraryViewModel.files

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(scrollState)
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
                   count = folders.size,
                   icon = R.drawable.ic_folder,
                   modifier = Modifier.weight(1f)
               )

                //file count
                OverviewCard (
                    title = "Files",
                    count = files.size,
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
                val fileCount = files.size - 1
                for(i in 0..4) {
                    if(fileCount - i >= 0) RecentFileCard(files.get(fileCount - i).name)
                }
            }


            //Enter code
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Join a Class",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )


            OutlinedTextField(
                label = { Text("Enter Class Code") } ,
                state = rememberTextFieldState(),
                lineLimits = TextFieldLineLimits.SingleLine,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    //nothing - just for demo
                }
            ) {
                Text("Join Class")
            }


        } // end of starter column
    }

