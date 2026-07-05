package com.agcodehers.maternalhealth.ui.schemes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.agcodehers.maternalhealth.R

data class GovernmentScheme(val nameRes: Int, val benefitsRes: Int, val eligibilityRes: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchemesScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val schemes = listOf(
        GovernmentScheme(R.string.pm_mvy_name, R.string.pm_mvy_benefits, R.string.pm_mvy_eligibility),
        GovernmentScheme(R.string.js_y_name, R.string.js_y_benefits, R.string.js_y_eligibility),
        GovernmentScheme(R.string.jss_k_name, R.string.jss_k_benefits, R.string.jss_k_eligibility)
    )

    val filteredSchemes = schemes.filter { 
        context.getString(it.nameRes).contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.schemes)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Text("<", style = MaterialTheme.typography.headlineMedium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text(stringResource(R.string.search_schemes)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(filteredSchemes) { scheme ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = stringResource(scheme.nameRes), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(R.string.benefits_label, stringResource(scheme.benefitsRes)),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = stringResource(R.string.eligibility_label, stringResource(scheme.eligibilityRes)),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
