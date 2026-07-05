package com.agcodehers.maternalhealth.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agcodehers.maternalhealth.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

data class DrawerItem(
    val icon: ImageVector,
    val labelRes: Int,
    val route: String
)

val drawerItems = listOf(
    DrawerItem(Icons.Filled.Home, R.string.app_name, "dashboard"),
    DrawerItem(Icons.Filled.DateRange, R.string.daily_planner, "planner"),
    DrawerItem(Icons.Filled.Star, R.string.schemes, "schemes"),
    DrawerItem(Icons.Filled.Face, R.string.chatbot, "chatbot"),
    DrawerItem(Icons.Filled.FavoriteBorder, R.string.exercises, "exercise"),
    DrawerItem(Icons.Filled.AccountCircle, R.string.update_profile, "edit_profile")
)

@Composable
fun AppDrawerContent(
    currentRoute: String,
    scope: CoroutineScope,
    drawerState: DrawerState,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val userEmail = auth.currentUser?.email ?: auth.currentUser?.phoneNumber ?: "User"

    ModalDrawerSheet(
        modifier = Modifier.fillMaxHeight()
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(24.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = userEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Navigation Items
        drawerItems.forEach { item ->
            val selected = currentRoute == item.route
            val label = stringResource(item.labelRes)
            NavigationDrawerItem(
                icon = { Icon(item.icon, contentDescription = label) },
                label = {
                    Text(
                        text = label,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                selected = selected,
                onClick = {
                    scope.launch { drawerState.close() }
                    onNavigate(item.route)
                },
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Divider(modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(modifier = Modifier.height(8.dp))

        // Logout
        NavigationDrawerItem(
            icon = { Icon(Icons.Filled.ExitToApp, contentDescription = "Logout") },
            label = {
                Text(
                    "Logout",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            },
            selected = false,
            onClick = {
                scope.launch { drawerState.close() }
                onLogout()
            },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}
