package com.agcodehers.maternalhealth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.agcodehers.maternalhealth.ui.auth.LoginScreen
import com.agcodehers.maternalhealth.ui.auth.SignupScreen
import com.agcodehers.maternalhealth.ui.profile.ProfileRegistrationScreen
import com.agcodehers.maternalhealth.ui.dashboard.DashboardScreen
import com.agcodehers.maternalhealth.ui.planner.PlannerScreen
import com.agcodehers.maternalhealth.ui.schemes.SchemesScreen
import com.agcodehers.maternalhealth.ui.chatbot.ChatbotScreen
import com.agcodehers.maternalhealth.ui.exercise.ExerciseScreen
import com.agcodehers.maternalhealth.ui.components.AppDrawerContent
import com.agcodehers.maternalhealth.managers.SosManager
import com.agcodehers.maternalhealth.managers.FirestoreManager
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import android.Manifest
import android.widget.Toast
import android.content.Context
import kotlinx.coroutines.launch
import com.agcodehers.maternalhealth.R
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply saved language immediately on boot
        val prefs = getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val savedLang = prefs.getString("app_language", null)
        if (savedLang != null) {
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(savedLang)
            AppCompatDelegate.setApplicationLocales(appLocale)
        }

        val isFirebaseInit = try {
            FirebaseApp.initializeApp(this) != null || FirebaseApp.getInstance() != null
        } catch (e: Exception) {
            false
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (isFirebaseInit) {
                        MaternalHealthAppNav()
                    } else {
                        androidx.compose.material3.Text("Waiting for Firebase Connection / Failed to Init")
                    }
                }
            }
        }
    }
}

@Composable
fun MaternalHealthAppNav() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"

    // Sync language from Firestore Profile
    val userProfile by FirestoreManager.getUserProfileFlow().collectAsState(initial = null)
    
    LaunchedEffect(userProfile?.language) {
        val profileLang = userProfile?.language
        if (profileLang != null) {
            val currentLocales = AppCompatDelegate.getApplicationLocales()
            if (currentLocales.isEmpty || currentLocales.get(0)?.language != profileLang) {
                val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(profileLang)
                AppCompatDelegate.setApplicationLocales(appLocale)
                
                // Also update local prefs to keep them in sync
                val prefs = context.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
                prefs.edit().putString("app_language", profileLang).apply()
            }
        }
    }

    // Routes where the drawer should NOT be accessible
    val drawerEnabledRoutes = setOf("dashboard", "edit_profile", "planner", "schemes", "chatbot", "exercise")
    val drawerEnabled = currentRoute in drawerEnabledRoutes

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerEnabled,
        drawerContent = {
            AppDrawerContent(
                currentRoute = currentRoute,
                scope = scope,
                drawerState = drawerState,
                onNavigate = { route ->
                    if (route == currentRoute) return@AppDrawerContent
                    when (route) {
                        "dashboard" -> {
                            navController.navigate("dashboard") {
                                popUpTo("dashboard") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                        else -> {
                            navController.navigate(route) { launchSingleTop = true }
                        }
                    }
                },
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    ) {
        val auth = FirebaseAuth.getInstance()
    
    // Auto-login check
    LaunchedEffect(Unit) {
        if (auth.currentUser != null) {
            navController.navigate("dashboard") {
                popUpTo("login") { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = "login") {
            composable("login") {
                LoginScreen(
                    onLoginSuccess = { 
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToSignup = { navController.navigate("signup") }
                )
            }
            composable("signup") {
                SignupScreen(
                    onSignupSuccess = { 
                        navController.navigate("dashboard") {
                            popUpTo("signup") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
            composable("profile_registration") {
                ProfileRegistrationScreen(
                    isEditMode = false,
                    onRegistrationComplete = {
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }
            composable("edit_profile") {
                ProfileRegistrationScreen(
                    isEditMode = true,
                    onRegistrationComplete = { navController.popBackStack() }
                )
            }
            composable("dashboard") {
                val context = LocalContext.current
                val userProfile by FirestoreManager.getUserProfileFlow().collectAsState(initial = null)
                
                val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->
                    val allGranted = permissions.values.all { it }
                    if (allGranted) {
                        Toast.makeText(context, "Permissions granted.", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Permissions denied. Some features may not work.", Toast.LENGTH_LONG).show()
                    }
                }

                // Proactive permission check for Notifications & Alarms
                LaunchedEffect(Unit) {
                    val permissions = mutableListOf<String>()
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        if (androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }

                    // Check for Exact Alarm permission on Android 12+
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
                        if (!alarmManager.canScheduleExactAlarms()) {
                            Toast.makeText(context, "Please allow 'Alarms & Reminders' in settings for accurate reminders.", Toast.LENGTH_LONG).show()
                            try {
                                val intent = android.content.Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // Fallback
                            }
                        }
                    }

                    if (permissions.isNotEmpty()) {
                        permissionLauncher.launch(permissions.toTypedArray())
                    }
                }

                DashboardScreen(
                    userProfile = userProfile,
                    onNavigateToPlanner = { navController.navigate("planner") },
                    onNavigateToSchemes = { navController.navigate("schemes") },
                    onNavigateToChatbot = { navController.navigate("chatbot") },
                    onNavigateToExercise = { navController.navigate("exercise") },
                    onNavigateToProfile = { navController.navigate("edit_profile") },
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onTriggerSOS = {
                        scope.launch {
                            val hasSms = androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == android.content.pm.PackageManager.PERMISSION_GRANTED
                            val hasLoc = androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED

                            if (!hasSms || !hasLoc) {
                                val permissions = mutableListOf(
                                    Manifest.permission.SEND_SMS,
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                    permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                permissionLauncher.launch(permissions.toTypedArray())
                            } else {
                                val profile = userProfile ?: FirestoreManager.getUserProfile()
                                val contacts = listOfNotNull(profile?.emergencyContact1, profile?.emergencyContact2)
                                    .filter { it.isNotBlank() }

                                if (contacts.isEmpty()) {
                                    Toast.makeText(context, "No emergency contacts found. Please Update Profile.", Toast.LENGTH_LONG).show()
                                } else {
                                    SosManager(context).triggerSOS(contacts)
                                    Toast.makeText(context, "SOS Sent to Emergency Contacts!", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                )
            }
            composable("planner") {
                PlannerScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable("schemes") {
                SchemesScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable("chatbot") {
                ChatbotScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable("exercise") {
                ExerciseScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}
