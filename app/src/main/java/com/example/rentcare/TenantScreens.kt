package com.example.rentcare

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage

@Composable
private fun QuickTile(
    title: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit
) {
    InfoCard(modifier, onClick = onClick) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconBadge(icon, color, 48.dp)
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun TenantHome(nav: NavHostController, vm: AppViewModel) {
    val user = vm.currentUser ?: return
    val prop = vm.propertyOf(user.id)
    val unpaid = vm.unpaidBills(user.id)
    val due = unpaid.sumOf { it.total }
    val worst = vm.rentStatus(user.id)
    val openIssues = vm.complaints.count { it.tenantId == user.id && it.status != Status.RESOLVED }
    val ctx = LocalContext.current
    val msg = if (unpaid.isNotEmpty()) "${money(due)} is due by ${unpaid.first().dueDate}" else ""

    val remind = {
        Notifier.show(ctx, msg)
        Toast.makeText(ctx, "Reminder sent to your notifications", Toast.LENGTH_SHORT).show()
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) remind()
        else Toast.makeText(ctx, "Notification permission denied", Toast.LENGTH_SHORT).show()
    }

    val heroBrush = when {
        unpaid.isEmpty() -> GreenGradient
        worst == RentStatus.LATE -> SunsetGradient
        else -> BrandGradient
    }

    AppScaffold(nav, vm, "Hello, ${user.name.substringBefore(' ')}") { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(heroBrush)) {
                    Box(
                        Modifier.size(160.dp).align(Alignment.TopEnd).offset(45.dp, (-45).dp)
                            .clip(CircleShape).background(Color.White.copy(alpha = 0.12f))
                    )
                    Box(
                        Modifier.size(90.dp).align(Alignment.BottomEnd).offset((-30).dp, 30.dp)
                            .clip(CircleShape).background(Color.White.copy(alpha = 0.10f))
                    )
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            prop?.let { "${it.name}  ·  ${it.address}" } ?: "No property assigned",
                            color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium
                        )
                        if (unpaid.isEmpty()) {
                            Text("All clear", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                            Text(
                                "No dues right now. New bills from your landlord will show up here.",
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        } else {
                            Text("Amount due", color = Color.White.copy(alpha = 0.85f))
                            Text(money(due), style = MaterialTheme.typography.headlineLarge, color = Color.White)
                            Text(
                                (if (worst == RentStatus.LATE) "Overdue  ·  " else "Pending  ·  ") +
                                        "Next due ${unpaid.first().dueDate}",
                                color = Color.White
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { nav.navigate("bill/${unpaid.first().id}") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary
                                    )
                                ) { Text("Pay now") }
                                OutlinedButton(
                                    onClick = {
                                        if (Notifier.hasPermission(ctx)) remind()
                                        else permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                                ) { Text("Remind me") }
                            }
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile("My bills", Icons.Default.DateRange, AccentSky, Modifier.weight(1f)) { nav.goTab("bills") }
                    QuickTile("Report issue", Icons.Default.Build, AccentCoral, Modifier.weight(1f)) { nav.navigate("addComplaint") }
                    QuickTile("Alerts", Icons.Default.Notifications, AccentPink, Modifier.weight(1f)) { nav.navigate("notifications") }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoCard(Modifier.weight(1f), accent = AccentGreen) {
                        Text("Security deposit", style = MaterialTheme.typography.bodySmall)
                        Text(money(prop?.securityDeposit ?: 0), style = MaterialTheme.typography.titleMedium)
                        Chip("Paid", AccentGreen)
                    }
                    InfoCard(Modifier.weight(1f), onClick = { nav.goTab("complaints") }, accent = AccentCoral) {
                        Text("Open requests", style = MaterialTheme.typography.bodySmall)
                        Text("$openIssues", style = MaterialTheme.typography.titleMedium)
                        Text("View all", style = MaterialTheme.typography.bodySmall, color = AccentCoral)
                    }
                }
            }

            if (unpaid.isNotEmpty()) {
                item { SectionTitle("Bills to pay") }
                items(unpaid, key = { it.id }) { b ->
                    BillRow(b, onClick = { nav.navigate("bill/${b.id}") })
                }
            }

            item { SectionTitle("Announcements") }
            if (vm.announcements.isEmpty()) item { EmptyHint("No announcements yet") }
            items(vm.announcements.take(3), key = { it.id }) { a ->
                InfoCard(accent = AccentAmber) {
                    Text(a.title, style = MaterialTheme.typography.titleMedium)
                    Text(a.message)
                    Text(a.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun ComplaintInfo(c: Complaint, tenantName: String? = null) {
    InfoCard(accent = statusColor(c.status)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label(c.category), style = MaterialTheme.typography.titleMedium)
            Chip(label(c.status), statusColor(c.status))
        }
        if (tenantName != null) Text("Tenant: $tenantName", style = MaterialTheme.typography.bodySmall)
        Text(c.description)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Chip("Priority: ${label(c.priority)}", priorityColor(c.priority))
            Text(c.date, style = MaterialTheme.typography.bodySmall)
        }
        if (c.photoUri != null) {
            AsyncImage(
                model = c.photoUri, contentDescription = "Issue photo", contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(12.dp))
            )
        }
        if (c.landlordComment.isNotBlank())
            Text("Landlord: ${c.landlordComment}", color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun ComplaintsScreen(nav: NavHostController, vm: AppViewModel) {
    val user = vm.currentUser ?: return
    val mine = vm.complaints.filter { it.tenantId == user.id }
    AppScaffold(
        nav, vm, "Maintenance",
        fab = {
            FloatingActionButton(
                onClick = { nav.navigate("addComplaint") },
                containerColor = AccentCoral,
                contentColor = Color.White
            ) { Icon(Icons.Default.Add, "Report") }
        }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (mine.isEmpty()) item { EmptyHint("No complaints yet. Tap + to report an issue.") }
            items(mine, key = { it.id }) { ComplaintInfo(it) }
        }
    }
}

@Composable
fun AddComplaintScreen(nav: NavHostController, vm: AppViewModel) {
    val user = vm.currentUser ?: return
    var category by remember { mutableStateOf(Category.PLUMBING) }
    var desc by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photo = it }

    AppScaffold(nav, vm, "Report an issue", back = true) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle("Category")
            ChipRow(Category.values().toList(), category, { category = it }, { label(it) })
            Field(desc, { desc = it }, "Describe the problem", minLines = 3)
            SectionTitle("Priority")
            ChipRow(Priority.values().toList(), priority, { priority = it }, { label(it) })
            OutlinedButton(onClick = { picker.launch("image/*") }, shape = RoundedCornerShape(14.dp)) {
                Text(if (photo == null) "Attach photo" else "Change photo")
            }
            if (photo != null) {
                AsyncImage(
                    model = photo, contentDescription = "Selected photo", contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp))
                )
            }
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
            Button(
                onClick = {
                    if (desc.isBlank()) error = "Please describe the issue"
                    else {
                        vm.addComplaint(user.id, category, desc.trim(), priority, photo?.toString())
                        nav.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Submit") }
        }
    }
}