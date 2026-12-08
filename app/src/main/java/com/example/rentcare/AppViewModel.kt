package com.example.rentcare

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.time.LocalDate

private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

fun isValidEmail(email: String) = EMAIL_REGEX.matches(email.trim())

class AppViewModel : ViewModel() {
    private var nextId = 1

    val users = mutableStateListOf<User>()
    val properties = mutableStateListOf<Property>()
    val bills = mutableStateListOf<Bill>()
    val complaints = mutableStateListOf<Complaint>()
    val announcements = mutableStateListOf<Announcement>()
    val notifications = mutableStateListOf<AppNotification>()

    var currentUser by mutableStateOf<User?>(null)
        private set
    private fun pushNote(userId: Int, title: String, message: String) {
        notifications.add(0, AppNotification(nextId++, userId, title, message, LocalDate.now().toString()))
    }

    private fun notifyLandlords(title: String, message: String) =
        users.filter { it.role == Role.LANDLORD }.forEach { pushNote(it.id, title, message) }

    private fun notifyTenants(title: String, message: String) =
        users.filter { it.role == Role.TENANT }.forEach { pushNote(it.id, title, message) }

    fun unreadCount(userId: Int) = notifications.count { it.userId == userId && !it.read }

    fun markAllRead(userId: Int) {
        for (i in notifications.indices) {
            if (notifications[i].userId == userId && !notifications[i].read) {
                notifications[i] = notifications[i].copy(read = true)
            }
        }
    }

    fun login(email: String, password: String, role: Role): Boolean {
        currentUser = users.find {
            it.email.equals(email.trim(), true) && it.password == password && it.role == role
        }
        return currentUser != null
    }
    fun signup(
        name: String, email: String, password: String, phone: String,
        role: Role, propertyId: Int?
    ): String? {
        if (name.isBlank()) return "Enter your full name"
        if (!isValidEmail(email)) return "Enter a valid email address"
        if (password.length < 4) return "Password must be at least 4 characters"
        if (users.any { it.email.equals(email.trim(), true) }) return "Email already registered"
        if (role == Role.TENANT && propertyId == null) return "Please select a property"

        val u = User(nextId++, name.trim(), email.trim(), password, role, phone.trim())
        users.add(u)
        if (role == Role.TENANT) {
            val i = properties.indexOfFirst { it.id == propertyId }
            properties[i] = properties[i].copy(tenantId = u.id)
            pushNote(u.id, "Welcome to RentCare", "Your security deposit is recorded as paid. New bills will appear here.")
            notifyLandlords("New tenant", "${u.name} moved into ${properties[i].name}")
        }
        currentUser = u
        return null
    }

    fun logout() { currentUser = null }

    fun updateProfile(name: String, phone: String) {
        val u = currentUser ?: return
        val updated = u.copy(name = name.trim(), phone = phone.trim())
        users[users.indexOfFirst { it.id == u.id }] = updated
        currentUser = updated
    }

    fun propertyOf(tenantId: Int) = properties.find { it.tenantId == tenantId }
    fun vacantProperties() = properties.filter { it.tenantId == null }
    fun tenants() = users.filter { it.role == Role.TENANT }
    fun nameOf(id: Int) = users.find { it.id == id }?.name ?: "Unknown"

    fun addProperty(name: String, address: String, rent: Int, deposit: Int) {
        properties.add(Property(nextId++, name, address, rent, deposit))
    }

    fun billById(id: Int) = bills.find { it.id == id }
    fun billsOf(tenantId: Int) = bills.filter { it.tenantId == tenantId }
    fun unpaidBills(tenantId: Int) =
        bills.filter { it.tenantId == tenantId && !it.paid }.sortedBy { it.dueDate }

    fun outstanding(tenantId: Int) = unpaidBills(tenantId).sumOf { it.total }

    fun rentStatus(tenantId: Int): RentStatus {
        val unpaid = unpaidBills(tenantId)
        return when {
            unpaid.isEmpty() -> RentStatus.PAID
            unpaid.any { billStatus(false, it.dueDate) == RentStatus.LATE } -> RentStatus.LATE
            else -> RentStatus.PENDING
        }
    }

    fun rentLabel(tenantId: Int): String =
        if (unpaidBills(tenantId).isEmpty()) "No dues" else label(rentStatus(tenantId))

    fun saveBill(
        billId: Int, tenantId: Int, title: String, rent: Int, electricity: Int,
        maintenance: Int, note: String, due: LocalDate
    ) {
        if (billId == 0) {
            val b = Bill(nextId++, tenantId, title, rent, electricity, maintenance, note, LocalDate.now(), due)
            bills.add(0, b)
            pushNote(tenantId, "New bill: $title", "Total ${money(b.total)}, due by $due")
        } else {
            val i = bills.indexOfFirst { it.id == billId }
            if (i >= 0 && !bills[i].paid) {
                val b = bills[i].copy(
                    title = title, roomRent = rent, electricity = electricity,
                    maintenance = maintenance, note = note, dueDate = due
                )
                bills[i] = b
                pushNote(tenantId, "Bill updated: $title", "New total ${money(b.total)}, due by $due")
            }
        }
    }

    fun deleteBill(id: Int) {
        val b = billById(id) ?: return
        if (b.paid) return
        bills.removeAll { it.id == id }
        pushNote(b.tenantId, "Bill removed", "${b.title} was removed by your landlord")
    }

    fun payBill(id: Int, receiptUri: String?) {
        val i = bills.indexOfFirst { it.id == id }
        if (i < 0 || bills[i].paid) return
        val b = bills[i].copy(paid = true, paidOn = LocalDate.now(), receiptUri = receiptUri)
        bills[i] = b
        notifyLandlords("Payment received", "${nameOf(b.tenantId)} paid ${b.title} (${money(b.total)})")
    }

    fun addComplaint(
        tenantId: Int, category: Category, description: String,
        priority: Priority, photoUri: String?
    ) {
        complaints.add(
            0, Complaint(
                nextId++, tenantId, category, description, priority,
                photoUri = photoUri, date = LocalDate.now().toString()
            )
        )
        notifyLandlords(
            "New maintenance request",
            "${nameOf(tenantId)}: ${label(category)} (${label(priority)} priority)"
        )
    }
    fun updateComplaint(id: Int, status: Status, comment: String) {
        val i = complaints.indexOfFirst { it.id == id }
        if (i < 0) return
        val old = complaints[i]
        if (status == old.status && comment.isBlank()) return
        val c = old.copy(
            status = status,
            landlordComment = if (comment.isBlank()) old.landlordComment else comment
        )
        complaints[i] = c
        val extra = if (comment.isNotBlank()) ": $comment" else ""
        pushNote(c.tenantId, "Request update", "${label(c.category)} is now ${label(status)}$extra")
    }

    fun postAnnouncement(title: String, message: String) {
        announcements.add(0, Announcement(nextId++, title, message, LocalDate.now().toString()))
        notifyTenants("Announcement: $title", message)
    }
}