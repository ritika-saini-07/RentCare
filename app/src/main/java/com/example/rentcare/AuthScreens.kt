
package com.example.rentcare

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

private fun homeFor(role: Role) = if (role == Role.TENANT) "home" else "lhome"

private fun NavHostController.enterApp(role: Role) {
    navigate(homeFor(role)) { popUpTo(0) { inclusive = true } }
}

@Composable
private fun EmailField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter { c -> !c.isWhitespace() }) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Email") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
    )
}

@Composable
fun LoginScreen(nav: NavHostController, vm: AppViewModel) {
    var email by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(Role.TENANT) }
    var error by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(BrandGradient)
        ) {
            Box(
                Modifier.size(190.dp).align(Alignment.TopEnd).offset(60.dp, (-50).dp)
                    .clip(CircleShape).background(Color.White.copy(alpha = 0.10f))
            )
            Box(
                Modifier.size(120.dp).align(Alignment.BottomStart).offset((-40).dp, 30.dp)
                    .clip(CircleShape).background(Color.White.copy(alpha = 0.08f))
            )
            Column(
                Modifier.padding(start = 28.dp, end = 28.dp, top = 80.dp, bottom = 64.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Home,
                        null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Welcome to RentCare",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    "Rent, bills and repairs, all in one place.",
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Card(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).offset(y = (-32).dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                RoleToggle(role) { role = it }
                EmailField(email) { email = it; error = "" }
                Field(pw, { pw = it; error = "" }, "Password", password = true)

                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = {
                        if (vm.login(email, pw, role)) nav.enterApp(role)
                        else error = "Invalid email, password or role"
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Sign in", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Row(
            Modifier.align(Alignment.CenterHorizontally).offset(y = (-12).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("New here? ", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "Create an account",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.clickable { nav.navigate("signup") }.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
fun SignupScreen(nav: NavHostController, vm: AppViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(Role.TENANT) }
    var propertyId by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BrandTopBar("Create account", onBack = { nav.popBackStack() })
        }
    ) { pad ->
        Column(
            Modifier.padding(pad)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoleToggle(role) { role = it; error = "" }
            Field(name, { name = it; error = "" }, "Full name")
            EmailField(email) { email = it; error = "" }

            Field(
                phone,
                {
                    val digits = it.filter(Char::isDigit)
                    if (digits.length <= 10) {
                        phone = digits
                        error = ""
                    }
                },
                "Phone (optional)",
                number = true
            )

            Field(pw, { pw = it; error = "" }, "Password", password = true)

            if (role == Role.LANDLORD) {
                Text(
                    "After registering, add your properties from the Properties tab so tenants can choose them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (role == Role.TENANT) {
                SectionTitle("Select your rental property")
                val vacant = vm.vacantProperties()

                if (vacant.isEmpty()) {
                    EmptyHint("No vacant properties yet. Ask your landlord to add one first.")
                }

                vacant.forEach { p ->
                    InfoCard(
                        onClick = { propertyId = p.id; error = "" },
                        accent = if (propertyId == p.id) AccentTeal else null
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = propertyId == p.id,
                                onClick = { propertyId = p.id; error = "" }
                            )
                            Column {
                                Text(p.name, style = MaterialTheme.typography.titleMedium)
                                Text(p.address, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "${money(p.monthlyRent)}/month  ·  Deposit ${money(p.securityDeposit)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            if (error.isNotEmpty()) {
                Text(error, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val err = vm.signup(name, email, pw, phone, role, propertyId)
                    if (err == null) nav.enterApp(role) else error = err
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Register", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ProfileScreen(nav: NavHostController, vm: AppViewModel) {
    val user = vm.currentUser ?: return
    var name by remember(user.id) { mutableStateOf(user.name) }
    var phone by remember(user.id) { mutableStateOf(user.phone) }
    var saved by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val prop = vm.propertyOf(user.id)

    AppScaffold(nav, vm, "Profile", back = true) { pad ->
        Column(
            Modifier.padding(pad)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(OceanGradient)
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Avatar(user.name, Color.White.copy(alpha = 0.25f), 60.dp)
                    Column {
                        Text(
                            user.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            user.email,
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Chip(label(user.role), Color.White)
                    }
                }
            }

            Field(name, { name = it; saved = false }, "Name")

            Field(
                phone,
                {
                    val digits = it.filter(Char::isDigit)
                    if (digits.length <= 10) {
                        phone = digits
                        saved = false
                    }
                },
                "Phone (optional)",
                number = true
            )

            Button(
                onClick = {
                    if (name.isBlank()) {
                        error = "Name is required"
                        saved = false
                    } else if (phone.isNotBlank() && phone.length != 10) {
                        error = "Phone number must be exactly 10 digits"
                        saved = false
                    } else {
                        vm.updateProfile(name, phone)
                        error = ""
                        saved = true
                    }
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save profile")
            }
            if (error.isNotEmpty()) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (saved) {
                Text("Profile updated", color = AccentGreen)
            }

            if (user.role == Role.TENANT) {
                InfoCard(accent = AccentTeal) {
                    Text("Rental property", style = MaterialTheme.typography.titleMedium)

                    if (prop != null) {
                        Text(prop.name)
                        Text(prop.address)
                        Text("Monthly rent: ${money(prop.monthlyRent)}")
                        Text("Security deposit: ${money(prop.securityDeposit)} (Paid)")
                    } else {
                        Text("No property assigned")
                    }
                }
            }
        }
    }
}
