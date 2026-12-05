package com.example.studyguide.screens

import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studyguide.R
import com.example.studyguide.models.UserProfile
import com.example.studyguide.viewModels.ProfileViewModel
import java.io.IOException
import kotlinx.coroutines.launch

private enum class SettingsPage(@get:StringRes val title: Int) {
    Menu(R.string.settings),
    Profile(R.string.settings_profile),
    Terms(R.string.settings_terms),
    About(R.string.settings_about),
    Help(R.string.settings_help)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(profileViewModel: ProfileViewModel) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.Menu) }
    val showMenu = { page = SettingsPage.Menu }
    val colors = MaterialTheme.colorScheme

    BackHandler(enabled = page != SettingsPage.Menu, onBack = showMenu)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(page.title),
                        modifier = Modifier.semantics { heading() }
                    )
                },
                navigationIcon = {
                    if (page != SettingsPage.Menu) {
                        IconButton(onClick = showMenu) {
                            Icon(
                                painter = painterResource(R.drawable.ic_back),
                                contentDescription = stringResource(R.string.settings_back)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            key(page) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()
                        .verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (page) {
                        SettingsPage.Menu -> {
                            SettingsPage.entries.drop(1).forEach { destination ->
                                OutlinedCard(
                                    onClick = { page = destination },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.outlinedCardColors(containerColor = colors.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            stringResource(destination.title),
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Icon(
                                            painter = painterResource(R.drawable.ic_chevron),
                                            contentDescription = null,
                                            tint = colors.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        SettingsPage.Profile -> SettingsCard {
                            ProfileForm(profileViewModel)
                        }
                        SettingsPage.Terms -> SettingsCard {
                            SettingsSection(R.string.settings_terms_use_title, R.string.settings_terms_use)
                            SettingsSection(R.string.settings_terms_content_title, R.string.settings_terms_content)
                            SettingsSection(R.string.settings_terms_availability_title, R.string.settings_terms_availability)
                        }
                        SettingsPage.About -> SettingsCard {
                            SettingsSection(R.string.app_name, R.string.settings_copyright)
                        }
                        SettingsPage.Help -> SettingsCard {
                            SettingsSection(R.string.settings_help_folders_title, R.string.settings_help_folders)
                            SettingsSection(R.string.settings_help_import_title, R.string.settings_help_import)
                            SettingsSection(R.string.settings_help_back_title, R.string.settings_help_back)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileForm(viewModel: ProfileViewModel) {
    val savedResult by viewModel.savedProfile.collectAsState()
    val saved = savedResult?.getOrNull()
    val colors = MaterialTheme.colorScheme

    if (saved == null) {
        if (savedResult == null) {
            CircularProgressIndicator()
        } else {
            Text(stringResource(R.string.settings_profile_load_error), color = colors.error)
        }
        return
    }

    var draftName by rememberSaveable { mutableStateOf<String?>(null) }
    var draftEmail by rememberSaveable { mutableStateOf<String?>(null) }
    var validate by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var saveStatus by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()
    val name = draftName ?: saved.name
    val email = draftEmail ?: saved.email
    val trimmedName = name.trim()
    val trimmedEmail = email.trim()
    val invalidName = trimmedName.isEmpty()
    val invalidEmail = trimmedEmail.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()
    val initials = saved.name.split(Regex("""\s+""")).filter { it.isNotEmpty() }.let { parts ->
        listOfNotNull(parts.firstOrNull(), parts.lastOrNull()?.takeIf { parts.size > 1 })
            .joinToString("") { it.take(1).uppercase() }
    }

    Box(
        modifier = Modifier.size(60.dp).background(colors.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initials.ifEmpty { stringResource(R.string.settings_profile_initial_placeholder) },
            style = MaterialTheme.typography.headlineSmall,
            color = colors.onPrimaryContainer
        )
    }
    Text(
        stringResource(R.string.settings_profile_local_description),
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant
    )
    OutlinedTextField(
        value = name,
        onValueChange = {
            draftName = it
            saveStatus = null
        },
        label = { Text(stringResource(R.string.settings_profile_full_name)) },
        isError = validate && invalidName,
        supportingText = if (validate && invalidName) {
            { Text(stringResource(R.string.settings_profile_name_error)) }
        } else null,
        enabled = !saving,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = email,
        onValueChange = {
            draftEmail = it
            saveStatus = null
        },
        label = { Text(stringResource(R.string.settings_profile_optional_email)) },
        isError = validate && invalidEmail,
        supportingText = if (validate && invalidEmail) {
            { Text(stringResource(R.string.settings_profile_email_error)) }
        } else null,
        enabled = !saving,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth()
    )
    Button(
        enabled = !saving,
        onClick = {
            validate = true
            saveStatus = null
            if (!invalidName && !invalidEmail) {
                saving = true
                scope.launch {
                    try {
                        viewModel.saveProfile(UserProfile(trimmedName, trimmedEmail))
                        draftName = trimmedName
                        draftEmail = trimmedEmail
                        validate = false
                        saveStatus = R.string.settings_profile_saved
                    } catch (_: IOException) {
                        saveStatus = R.string.settings_profile_save_error
                    } finally {
                        saving = false
                    }
                }
            }
        }
    ) {
        Text(stringResource(R.string.settings_profile_save))
    }
    saveStatus?.let { message ->
        Text(
            stringResource(message),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyMedium,
            color = if (message == R.string.settings_profile_save_error) colors.error else colors.onSurface
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsSection(@StringRes title: Int, @StringRes body: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            stringResource(body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
