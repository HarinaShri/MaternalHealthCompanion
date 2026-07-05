package com.agcodehers.maternalhealth.ui.profile

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.agcodehers.maternalhealth.R
import kotlinx.coroutines.launch
import com.agcodehers.maternalhealth.managers.FirestoreManager
import com.agcodehers.maternalhealth.models.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileRegistrationScreen(
    onRegistrationComplete: () -> Unit,
    isEditMode: Boolean = false
) {
    val context = LocalContext.current

    var age by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var pregnancyMonth by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("en") }

    // Dropdown state
    var expanded by remember { mutableStateOf(false) }

    // Pre-existing conditions
    var hasDiabetes by remember { mutableStateOf(false) }
    var hasBp by remember { mutableStateOf(false) }
    var hasThyroid by remember { mutableStateOf(false) }
    var hasAnemia by remember { mutableStateOf(false) }

    // Emergency Contact
    var emergencyContact1 by remember { mutableStateOf("") }
    var emergencyContact2 by remember { mutableStateOf("") }

    // Separate loading states so the button isn't disabled during initial load
    var isFetchingProfile by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Load existing profile without blocking the save button
    LaunchedEffect(Unit) {
        isFetchingProfile = true
        try {
            FirestoreManager.getUserProfile()?.let { profile ->
                age = profile.age
                bloodGroup = profile.bloodGroup
                pregnancyMonth = profile.pregnancyMonth
                selectedLanguage = profile.language
                hasDiabetes = profile.hasDiabetes
                hasBp = profile.hasBp
                hasThyroid = profile.hasThyroid
                hasAnemia = profile.hasAnemia
                emergencyContact1 = profile.emergencyContact1
                emergencyContact2 = profile.emergencyContact2
            }
        } catch (e: Exception) {
            // Non-fatal – user can still fill the form fresh
        } finally {
            isFetchingProfile = false
        }
    }

    Scaffold(
        topBar = {
            if (isEditMode) {
                TopAppBar(
                    title = { Text("Update Profile") },
                    navigationIcon = {
                        IconButton(onClick = onRegistrationComplete) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = if (isEditMode) stringResource(R.string.update_profile) else stringResource(R.string.complete_profile),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = stringResource(R.string.personalize_msg),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Show a subtle indicator while loading existing data (doesn't block user)
            if (isFetchingProfile) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
            }

            // --- BASIC INFO ---
            Text(stringResource(R.string.basic_info), style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp))

            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text(stringResource(R.string.mother_age)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = bloodGroup,
                onValueChange = { bloodGroup = it },
                label = { Text(stringResource(R.string.blood_group)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = pregnancyMonth,
                onValueChange = { pregnancyMonth = it.filter { c -> c.isDigit() } },
                label = { Text(stringResource(R.string.pregnancy_month)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                isError = pregnancyMonth.isNotBlank() &&
                        (pregnancyMonth.toIntOrNull() == null || pregnancyMonth.toInt() !in 1..9),
                supportingText = {
                    if (pregnancyMonth.isNotBlank() &&
                        (pregnancyMonth.toIntOrNull() == null || pregnancyMonth.toInt() !in 1..9)) {
                        Text("Enter a number between 1 and 9")
                    }
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // --- LANGUAGE SELECTION ---
            Text(stringResource(R.string.select_language), style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = if (selectedLanguage == "ta") stringResource(R.string.tamil) else stringResource(R.string.english),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.select_language)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.english)) },
                        onClick = {
                            selectedLanguage = "en"
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.tamil)) },
                        onClick = {
                            selectedLanguage = "ta"
                            expanded = false
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- PRE-EXISTING CONDITIONS ---
            Text(stringResource(R.string.health_alerts), style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp))

            val conditions = listOf(
                R.string.diabetes to hasDiabetes,
                R.string.blood_pressure to hasBp,
                R.string.thyroid to hasThyroid,
                R.string.anemia to hasAnemia
            )

            conditions.forEachIndexed { index, (labelRes, checked) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { value ->
                            when (index) {
                                0 -> hasDiabetes = value
                                1 -> hasBp = value
                                2 -> hasThyroid = value
                                3 -> hasAnemia = value
                            }
                        }
                    )
                    Text(stringResource(labelRes))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- EMERGENCY CONTACTS ---
            Text(stringResource(R.string.emergency_contacts_title), style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp))

            OutlinedTextField(
                value = emergencyContact1,
                onValueChange = { emergencyContact1 = it },
                label = { Text(stringResource(R.string.primary_contact)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                isError = errorMessage != null && emergencyContact1.isBlank(),
                supportingText = {
                    if (errorMessage != null && emergencyContact1.isBlank())
                        Text("Primary emergency contact is required")
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = emergencyContact2,
                onValueChange = { emergencyContact2 = it },
                label = { Text(stringResource(R.string.secondary_contact)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- ERROR BANNER ---
            if (errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // --- SAVE BUTTON ---
            Button(
                onClick = {
                    errorMessage = null

                    // Validate required fields
                    val month = pregnancyMonth.trim().toIntOrNull()
                    when {
                        pregnancyMonth.isBlank() -> {
                            errorMessage = "Please enter your pregnancy month."
                            return@Button
                        }
                        month == null || month !in 1..9 -> {
                            errorMessage = "Pregnancy month must be between 1 and 9."
                            return@Button
                        }
                        emergencyContact1.isBlank() -> {
                            errorMessage = "Please enter at least one emergency contact number."
                            return@Button
                        }
                    }

                    val profile = UserProfile(
                        age = age.trim(),
                        bloodGroup = bloodGroup.trim(),
                        pregnancyMonth = pregnancyMonth.trim(),
                        hasDiabetes = hasDiabetes,
                        hasBp = hasBp,
                        hasThyroid = hasThyroid,
                        hasAnemia = hasAnemia,
                        emergencyContact1 = emergencyContact1.trim(),
                        emergencyContact2 = emergencyContact2.trim(),
                        language = selectedLanguage
                    )

                    isSaving = true
                    coroutineScope.launch {
                        try {
                            val success = FirestoreManager.saveUserProfile(profile)
                            if (success) {
                                // Save locally for immediate boot applying
                                val prefs = context.getSharedPreferences("login_prefs", android.content.Context.MODE_PRIVATE)
                                prefs.edit().putString("app_language", selectedLanguage).apply()

                                // Apply Language Change
                                val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(selectedLanguage)
                                AppCompatDelegate.setApplicationLocales(appLocale)

                                val msg = if (isEditMode) "Profile updated!" else "Profile saved!"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                onRegistrationComplete()
                            } else {
                                errorMessage = "Failed to save profile. This can happen due to poor internet or a timeout. Please try again."
                            }
                        } catch (e: Exception) {
                            errorMessage = "Error: ${e.message ?: "Unknown error. Please check your connection."}"
                        } finally {
                            isSaving = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(stringResource(R.string.saving))
                } else {
                    val labelRes = if (isEditMode) R.string.update_profile else R.string.save_continue
                    Text(stringResource(labelRes), fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
