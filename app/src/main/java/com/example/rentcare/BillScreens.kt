package com.example.rentcare

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun BillRow(b: Bill, onClick: () -> Unit, tenantName: String? = null) {
    val st = billStatus(b.paid, b.dueDate)
    InfoCard(onClick = onClick, accent = rentColor(st)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(if (b.paid) Icons.Default.CheckCircle else Icons.Default.DateRange, rentColor(st))
            Column(Modifier.weight(1f)) {
                Text(b.title, style = MaterialTheme.typography.titleMedium)
                if (tenantName != null) Text(tenantName, style = MaterialTheme.typography.bodySmall)
                Text(
                    if (b.paid) "Paid on ${b.paidOn}" else "Due ${b.dueDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(money(b.total), style = MaterialTheme.typography.titleMedium)
                Chip(label(st), rentColor(st))
            }
        }
    }
}

@Composable
private fun AmountRow(name: String, value: String, dot: Color? = null, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (dot != null) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(dot))
                Spacer(Modifier.width(10.dp))
            }
            Text(name, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        }
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold)
    }
}

@Composable
fun BillsScreen(nav: NavHostController, vm: AppViewModel) {
    val user = vm.currentUser ?: return
    val prop = vm.propertyOf(user.id)
    val all = vm.billsOf(user.id)
    val pending = all.filter { !it.paid }.sortedBy { it.dueDate }
    val history = all.filter { it.paid }.sortedByDescending { it.paidOn ?: it.issuedOn }

    AppScaffold(nav, vm, "Bills") { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                InfoCard(accent = AccentGreen) {
                    Row(
                        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Default.Lock, AccentGreen)
                            Column {
                                Text("Security deposit", style = MaterialTheme.typography.titleMedium)
                                Text(money(prop?.securityDeposit ?: 0), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Chip("Paid", AccentGreen)
                    }
                }
            }

            if (pending.isEmpty()) {
                item {
                    InfoCard(accent = AccentGreen) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Default.CheckCircle, AccentGreen)
                            Column {
                                Text("No dues", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (all.isEmpty()) "Your landlord hasn't sent any bill yet."
                                    else "You're all paid up.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                item { SectionTitle("To pay") }
                items(pending, key = { it.id }) { b -> BillRow(b, onClick = { nav.navigate("bill/${b.id}") }) }
            }

            if (history.isNotEmpty()) {
                item { SectionTitle("Payment history") }
                items(history, key = { it.id }) { b -> BillRow(b, onClick = { nav.navigate("bill/${b.id}") }) }
            }
        }
    }
}

@Composable
fun BillDetailScreen(nav: NavHostController, vm: AppViewModel, billId: Int) {
    val bill = vm.billById(billId)
    val ctx = LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            vm.payBill(billId, uri.toString())
            Toast.makeText(ctx, "Payment recorded", Toast.LENGTH_SHORT).show()
            nav.goTab("home")
        }
    }

    AppScaffold(nav, vm, "Bill details", back = true) { pad ->
        if (bill == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) { Text("Bill not found") }
            return@AppScaffold
        }
        val st = billStatus(bill.paid, bill.dueDate)
        val heroBrush = when (st) {
            RentStatus.PAID -> GreenGradient
            RentStatus.LATE -> SunsetGradient
            RentStatus.PENDING -> BrandGradient
        }
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(heroBrush)) {
                Box(
                    Modifier.size(140.dp).align(Alignment.TopEnd).offset(40.dp, (-40).dp)
                        .clip(CircleShape).background(Color.White.copy(alpha = 0.12f))
                )
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(bill.title, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.titleMedium)
                    Text(money(bill.total), style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text("Issued ${bill.issuedOn}  ·  Due ${bill.dueDate}", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                    Chip(label(st), Color.White)
                    if (st == RentStatus.LATE) Text("This bill is overdue. Please pay as soon as possible.", color = Color.White)
                }
            }
            InfoCard {
                Text("Breakdown", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                AmountRow("Room rent", money(bill.roomRent), AccentSky)
                AmountRow("Electricity bill", money(bill.electricity), AccentAmber)
                AmountRow("Maintenance charges", money(bill.maintenance), AccentPink)
                HorizontalDivider(Modifier.padding(vertical = 6.dp))
                AmountRow("Total", money(bill.total), bold = true)
            }
            if (bill.note.isNotBlank()) {
                InfoCard(accent = AccentViolet) {
                    Text("Note from landlord", style = MaterialTheme.typography.titleMedium)
                    Text(bill.note)
                }
            }
            if (bill.paid) {
                InfoCard(accent = AccentGreen) {
                    Text("Paid on ${bill.paidOn}", style = MaterialTheme.typography.titleMedium)
                    if (bill.receiptUri != null) {
                        AsyncImage(
                            model = bill.receiptUri, contentDescription = "Receipt", contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
            } else {
                Button(
                    onClick = { picker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Upload receipt & mark paid", style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}

@Composable
fun LandlordBillsScreen(nav: NavHostController, vm: AppViewModel) {
    var showPicker by remember { mutableStateOf(false) }

    AppScaffold(
        nav, vm, "Bills",
        fab = {
            FloatingActionButton(
                onClick = { showPicker = true },
                containerColor = AccentTeal,
                contentColor = Color.White
            ) { Icon(Icons.Default.Add, "New bill") }
        }
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (vm.bills.isEmpty()) item { EmptyHint("No bills yet. Tap + to send a bill to a tenant.") }
            items(vm.bills, key = { it.id }) { b ->
                BillRow(b, tenantName = vm.nameOf(b.tenantId), onClick = {
                    nav.navigate("billForm/${b.tenantId}/${b.id}")
                })
            }
        }
    }

    if (showPicker) {
        val list = vm.tenants().filter { vm.propertyOf(it.id) != null }
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Choose tenant") },
            text = {
                Column {
                    if (list.isEmpty()) Text("No tenants with a property yet.")
                    list.forEach { t ->
                        TextButton(onClick = {
                            showPicker = false
                            nav.navigate("billForm/${t.id}/0")
                        }) { Text("${t.name}  (${vm.propertyOf(t.id)?.name ?: ""})") }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun BillFormScreen(nav: NavHostController, vm: AppViewModel, tenantId: Int, billId: Int) {
    val existing = if (billId != 0) vm.billById(billId) else null
    val prop = vm.propertyOf(tenantId)
    val locked = existing?.paid == true

    var title by remember(billId) {
        mutableStateOf(existing?.title ?: YearMonth.now().format(DateTimeFormatter.ofPattern("MMMM yyyy")))
    }
    var rent by remember(billId) { mutableStateOf((existing?.roomRent ?: prop?.monthlyRent ?: 0).toString()) }
    var elec by remember(billId) { mutableStateOf((existing?.electricity ?: 0).toString()) }
    var maint by remember(billId) { mutableStateOf((existing?.maintenance ?: 0).toString()) }
    var due by remember(billId) { mutableStateOf((existing?.dueDate ?: LocalDate.now().plusDays(7)).toString()) }
    var note by remember(billId) { mutableStateOf(existing?.note ?: "") }
    var error by remember { mutableStateOf("") }

    val total = (rent.toIntOrNull() ?: 0) + (elec.toIntOrNull() ?: 0) + (maint.toIntOrNull() ?: 0)

    AppScaffold(nav, vm, if (existing == null) "New bill" else "Edit bill", back = true) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(accent = AccentTeal) {
                Text(vm.nameOf(tenantId), style = MaterialTheme.typography.titleMedium)
                Text(prop?.let { "${it.name}  ·  ${it.address}" } ?: "", style = MaterialTheme.typography.bodySmall)
            }
            if (locked) Text("This bill is already paid and can't be edited.", color = MaterialTheme.colorScheme.tertiary)

            Field(title, { title = it }, "Bill title (e.g. December 2026)", enabled = !locked)
            Field(rent, { rent = it.filter(Char::isDigit) }, "Room rent (₹)", number = true, enabled = !locked)
            Field(elec, { elec = it.filter(Char::isDigit) }, "Electricity bill (₹)", number = true, enabled = !locked)
            Field(maint, { maint = it.filter(Char::isDigit) }, "Maintenance charges (₹)", number = true, enabled = !locked)

            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(OceanGradient).padding(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(money(total), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                }
            }

            Field(due, { due = it }, "Due date (yyyy-MM-dd)", enabled = !locked)
            if (!locked) {
                ChipRow(
                    options = listOf(5, 7, 10, 15), selected = -1,
                    onSelect = { due = LocalDate.now().plusDays(it.toLong()).toString() },
                    text = { "In $it days" }
                )
            }
            Field(note, { note = it }, "Note for tenant (optional)", minLines = 2, enabled = !locked)

            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)

            if (!locked) {
                Button(
                    onClick = {
                        val d = runCatching { LocalDate.parse(due.trim()) }.getOrNull()
                        when {
                            title.isBlank() -> error = "Enter a bill title"
                            d == null -> error = "Due date must look like 2026-12-20"
                            total <= 0 -> error = "Total must be more than zero"
                            else -> {
                                vm.saveBill(
                                    billId, tenantId, title.trim(),
                                    rent.toIntOrNull() ?: 0, elec.toIntOrNull() ?: 0, maint.toIntOrNull() ?: 0,
                                    note.trim(), d
                                )
                                nav.popBackStack()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) { Text(if (existing == null) "Send bill to tenant" else "Save changes") }

                if (existing != null) {
                    OutlinedButton(
                        onClick = { vm.deleteBill(billId); nav.popBackStack() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Delete bill") }
                }
            }
        }
    }
}