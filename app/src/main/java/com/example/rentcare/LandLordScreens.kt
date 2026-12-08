package com.example.rentcare

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
private fun StatCard(title: String, value: String, color: Color, icon: ImageVector, modifier: Modifier = Modifier) {
    InfoCard(modifier) {
        IconBadge(icon, color, 38.dp)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = color)
        Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun LandlordHome(nav: NavHostController, vm: AppViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    val occupied = vm.properties.count { it.tenantId != null }
    val total = vm.properties.size
    val vacant = total - occupied
    val tenants = vm.tenants()
    val unpaid = vm.bills.count { !it.paid }
    val late = vm.bills.count { billStatus(it.paid, it.dueDate) == RentStatus.LATE }
    val open = vm.complaints.count { it.status != Status.RESOLVED }
    val pendingAmount = vm.bills.filter { !it.paid }.sumOf { it.total }

    AppScaffold(nav, vm, "Dashboard") { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(BrandGradient)) {
                    Box(
                        Modifier.size(160.dp).align(Alignment.TopEnd).offset(45.dp, (-45).dp)
                            .clip(CircleShape).background(Color.White.copy(alpha = 0.12f))
                    )
                    Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Portfolio overview", color = Color.White.copy(alpha = 0.85f))
                        Text("$occupied of $total occupied", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                        Text(
                            if (total == 0) "Add your first property from the Properties tab"
                            else "Pending collection: ${money(pendingAmount)}",
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Occupied", "$occupied", AccentGreen, Icons.Default.Home, Modifier.weight(1f))
                    StatCard("Vacant", "$vacant", AccentAmber, Icons.Default.LocationOn, Modifier.weight(1f))
                    StatCard("Tenants", "${tenants.size}", AccentSky, Icons.Default.AccountCircle, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Unpaid bills", "$unpaid", AccentViolet, Icons.Default.DateRange, Modifier.weight(1f))
                    StatCard("Late", "$late", Color(0xFFDC2626), Icons.Default.Warning, Modifier.weight(1f))
                    StatCard("Open issues", "$open", AccentCoral, Icons.Default.Build, Modifier.weight(1f))
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Announcements", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { showDialog = true }, shape = RoundedCornerShape(12.dp)) { Text("Post new") }
                }
            }
            if (vm.announcements.isEmpty()) item { EmptyHint("No announcements yet. Tap Post new to share one with tenants.") }
            items(vm.announcements, key = { it.id }) { a ->
                InfoCard(accent = AccentAmber) {
                    Text(a.title, style = MaterialTheme.typography.titleMedium)
                    Text(a.message)
                    Text(a.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var msg by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("New announcement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(title, { title = it }, "Title")
                    Field(msg, { msg = it }, "Message", minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank() && msg.isNotBlank()) {
                        vm.postAnnouncement(title.trim(), msg.trim()); showDialog = false
                    }
                }) { Text("Post") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun TenantsScreen(nav: NavHostController, vm: AppViewModel) {
    AppScaffold(nav, vm, "Tenants") { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val list = vm.tenants()
            if (list.isEmpty()) item { EmptyHint("No tenants registered yet") }
            items(list, key = { it.id }) { t ->
                val st = vm.rentStatus(t.id)
                val prop = vm.propertyOf(t.id)
                InfoCard(accent = rentColor(st)) {
                    Row(
                        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Avatar(t.name, AccentViolet)
                            Column {
                                Text(t.name, style = MaterialTheme.typography.titleMedium)
                                Text(t.email, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Chip(vm.rentLabel(t.id), rentColor(st))
                    }
                    if (t.phone.isNotBlank()) Text("Phone: ${t.phone}")
                    Text("Property: ${prop?.name ?: "-"}")
                    if (vm.outstanding(t.id) > 0) Text("Outstanding: ${money(vm.outstanding(t.id))}", color = rentColor(st))
                    if (prop != null) {
                        OutlinedButton(
                            onClick = { nav.navigate("billForm/${t.id}/0") },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Create bill") }
                    }
                }
            }
        }
    }
}

@Composable
fun PropertiesScreen(nav: NavHostController, vm: AppViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    AppScaffold(
        nav, vm, "Properties",
        fab = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = AccentTeal,
                contentColor = Color.White
            ) { Icon(Icons.Default.Add, "Add") }
        }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (vm.properties.isEmpty()) item { EmptyHint("No properties yet. Tap + to add one.") }
            items(vm.properties, key = { it.id }) { p ->
                val occupied = p.tenantId != null
                InfoCard(accent = if (occupied) AccentGreen else AccentAmber) {
                    Row(
                        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Default.Home, if (occupied) AccentGreen else AccentAmber)
                            Text(p.name, style = MaterialTheme.typography.titleMedium)
                        }
                        if (occupied) Chip("Occupied", AccentGreen) else Chip("Vacant", AccentAmber)
                    }
                    Text(p.address)
                    Text("Rent: ${money(p.monthlyRent)}/month  ·  Deposit: ${money(p.securityDeposit)}")
                    p.tenantId?.let { Text("Tenant: ${vm.nameOf(it)}") }
                }
            }
        }
    }

    if (showDialog) {
        var name by remember { mutableStateOf("") }
        var addr by remember { mutableStateOf("") }
        var rent by remember { mutableStateOf("") }
        var deposit by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add property") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field(name, { name = it }, "Name (e.g. Flat 201)")
                    Field(addr, { addr = it }, "Address")
                    Field(rent, { rent = it.filter(Char::isDigit) }, "Monthly rent (₹)", number = true)
                    Field(deposit, { deposit = it.filter(Char::isDigit) }, "Security deposit (₹)", number = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val r = rent.toIntOrNull()
                    val d = deposit.toIntOrNull() ?: 0
                    if (name.isNotBlank() && addr.isNotBlank() && r != null) {
                        vm.addProperty(name.trim(), addr.trim(), r, d); showDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun LandlordComplaintsScreen(nav: NavHostController, vm: AppViewModel) {
    val ctx = LocalContext.current
    AppScaffold(nav, vm, "Maintenance Requests") { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (vm.complaints.isEmpty()) item { EmptyHint("No requests yet") }
            items(vm.complaints, key = { it.id }) { c ->
                var status by remember(c.id) { mutableStateOf(c.status) }
                // The box always starts empty; the latest comment is shown on the card above it.
                var comment by remember(c.id) { mutableStateOf("") }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComplaintInfo(c, vm.nameOf(c.tenantId))
                    ChipRow(Status.values().toList(), status, { status = it }, { label(it) })
                    Field(comment, { comment = it }, "Add a comment for the tenant")
                    Button(
                        onClick = {
                            vm.updateComplaint(c.id, status, comment.trim())
                            comment = ""
                            Toast.makeText(ctx, "Request updated", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Update") }
                }
            }
        }
    }
}