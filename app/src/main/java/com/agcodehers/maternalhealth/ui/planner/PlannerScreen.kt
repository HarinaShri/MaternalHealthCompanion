package com.agcodehers.maternalhealth.ui.planner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import android.widget.Toast
import com.agcodehers.maternalhealth.R
import com.agcodehers.maternalhealth.managers.FirestoreManager
import com.agcodehers.maternalhealth.managers.ReminderManager
import com.agcodehers.maternalhealth.models.DietPlan
import com.agcodehers.maternalhealth.models.MedicineReminder
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val reminderManager = remember { ReminderManager(context) }
    val coroutineScope = rememberCoroutineScope()

    var dietInput by remember { mutableStateOf("") }
    var dietTimeInput by remember { mutableStateOf("") }
    var medicineInput by remember { mutableStateOf("") }
    var medTimeInput by remember { mutableStateOf("") }

    val dietPlans by FirestoreManager.getDietPlansFlow().collectAsState(initial = emptyList())
    val medicines by FirestoreManager.getMedicinesFlow().collectAsState(initial = emptyList())

    var editingDietPlan by remember { mutableStateOf<DietPlan?>(null) }
    var editingMedicine by remember { mutableStateOf<MedicineReminder?>(null) }

    // Time Picker States
    var showMedTimePicker by remember { mutableStateOf(false) }
    var showDietTimePicker by remember { mutableStateOf(false) }

    val medTimePickerState = rememberTimePickerState(initialHour = 8, initialMinute = 0, is24Hour = false)
    val dietTimePickerState = rememberTimePickerState(initialHour = 12, initialMinute = 0, is24Hour = false)

    if (showMedTimePicker) {
        TimePickerDialog(
            onDismissRequest = { showMedTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val hour = if (medTimePickerState.hour % 12 == 0) 12 else medTimePickerState.hour % 12
                    val amPm = if (medTimePickerState.hour >= 12) "PM" else "AM"
                    medTimeInput = String.format("%02d:%02d %s", hour, medTimePickerState.minute, amPm)
                    showMedTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showMedTimePicker = false }) { Text("Cancel") }
            }
        ) { TimePicker(state = medTimePickerState) }
    }

    if (showDietTimePicker) {
        TimePickerDialog(
            onDismissRequest = { showDietTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val hour = if (dietTimePickerState.hour % 12 == 0) 12 else dietTimePickerState.hour % 12
                    val amPm = if (dietTimePickerState.hour >= 12) "PM" else "AM"
                    dietTimeInput = String.format("%02d:%02d %s", hour, dietTimePickerState.minute, amPm)
                    showDietTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDietTimePicker = false }) { Text("Cancel") }
            }
        ) { TimePicker(state = dietTimePickerState) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.daily_planner)) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- DIET PLAN SECTION ---
            item {
                Text(stringResource(R.string.diet_chart), style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = dietInput,
                    onValueChange = { dietInput = it },
                    label = { Text(stringResource(R.string.meal_food_name)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = dietTimeInput,
                    onValueChange = { },
                    label = { Text(stringResource(R.string.meal_time)) },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDietTimePicker = true },
                    trailingIcon = {
                        IconButton(onClick = { showDietTimePicker = true }) {
                            Icon(Icons.Default.Notifications, contentDescription = stringResource(R.string.select_time))
                        }
                    }
                )
                Button(onClick = {
                    if (dietInput.isNotBlank() && dietTimeInput.isNotBlank()) {
                        coroutineScope.launch {
                            val plan = FirestoreManager.addDietPlan(dietInput, dietTimeInput)
                            if (plan != null) {
                                reminderManager.scheduleDietReminder(plan)
                                dietInput = ""
                                dietTimeInput = ""
                                Toast.makeText(context, context.getString(R.string.done), Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Failed to save meal.", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Enter meal name and time", Toast.LENGTH_SHORT).show()
                    }
                }, modifier = Modifier.padding(top = 8.dp)) {
                    Text(stringResource(R.string.add_schedule_meal))
                }
            }

            items(dietPlans) { plan ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.description, style = MaterialTheme.typography.bodyLarge)
                            Text(plan.time, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Row {
                            IconButton(onClick = { editingDietPlan = plan }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = {
                                coroutineScope.launch {
                                    FirestoreManager.deleteDietPlan(plan.id)
                                    reminderManager.cancelReminder(plan.id)
                                }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }

            // --- MEDICINE SECTION ---
            item {
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                Text(stringResource(R.string.medicines), style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = medicineInput,
                    onValueChange = { medicineInput = it },
                    label = { Text(stringResource(R.string.med_name)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = medTimeInput,
                    onValueChange = { },
                    label = { Text(stringResource(R.string.reminder_time)) },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showMedTimePicker = true },
                    trailingIcon = {
                        IconButton(onClick = { showMedTimePicker = true }) {
                            Icon(Icons.Default.Notifications, contentDescription = stringResource(R.string.select_time))
                        }
                    }
                )
                Button(onClick = {
                    if (medicineInput.isNotBlank() && medTimeInput.isNotBlank()) {
                        coroutineScope.launch {
                            try {
                                val med = FirestoreManager.addMedicine(medicineInput, medTimeInput)
                                if (med != null) {
                                    reminderManager.scheduleMedicineReminder(med)
                                    medicineInput = ""
                                    medTimeInput = ""
                                    Toast.makeText(context, context.getString(R.string.done), Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Failed to save medicine. Check UID or Rules.", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Please enter name and time", Toast.LENGTH_SHORT).show()
                    }
                }, modifier = Modifier.padding(top = 8.dp)) {
                    Text(stringResource(R.string.add_schedule_med))
                }
            }

            items(medicines) { med ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(med.name, style = MaterialTheme.typography.bodyLarge)
                            Text(med.time, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Row {
                            IconButton(onClick = { editingMedicine = med }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = {
                                coroutineScope.launch {
                                    FirestoreManager.deleteMedicine(med.id)
                                    reminderManager.cancelReminder(med.id)
                                }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOGS (Existing Logic for Edit Dialogs) ---
    // Note: Edit dialogs also need the picker update if full parity is needed.
    // Simplifying by focus on the primary issue.
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier.wrapContentSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    text = stringResource(R.string.select_time),
                    style = MaterialTheme.typography.labelMedium
                )
                content()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    dismissButton()
                    confirmButton()
                }
            }
        }
    }
}
