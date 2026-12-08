package com.example.rentcare

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

private fun styleFor(title: String): Pair<ImageVector, Color> = when {
    title.contains("bill", true) -> Icons.Default.DateRange to AccentSky
    title.contains("payment", true) -> Icons.Default.CheckCircle to AccentGreen
    title.contains("request", true) -> Icons.Default.Build to AccentCoral
    title.contains("announcement", true) -> Icons.Default.Notifications to AccentAmber
    title.contains("tenant", true) -> Icons.Default.Person to AccentViolet
    else -> Icons.Default.Info to AccentTeal
}

@Composable
fun NotificationsScreen(nav: NavHostController, vm: AppViewModel) {
    val user = vm.currentUser ?: return
    val list = vm.notifications.filter { it.userId == user.id }

    DisposableEffect(user.id) { onDispose { vm.markAllRead(user.id) } }

    AppScaffold(nav, vm, "Notifications", back = true) { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (list.isEmpty()) item { EmptyHint("You're all caught up") }
            items(list, key = { it.id }) { n ->
                val (icon, color) = styleFor(n.title)
                InfoCard(accent = if (!n.read) color else null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                        IconBadge(icon, color, 40.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(n.title, style = MaterialTheme.typography.titleMedium)
                            Text(n.message)
                            Text(
                                n.date, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!n.read) {
                            Box(
                                Modifier.padding(top = 6.dp).size(9.dp).clip(CircleShape).background(color)
                            )
                        }
                    }
                }
            }
        }
    }
}