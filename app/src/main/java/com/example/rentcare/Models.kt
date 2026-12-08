package com.example.rentcare

import java.time.LocalDate

enum class Role { TENANT, LANDLORD }
enum class Priority { LOW, MEDIUM, HIGH }
enum class Status { SUBMITTED, IN_PROGRESS, RESOLVED }
enum class RentStatus { PAID, PENDING, LATE }
enum class Category { PLUMBING, ELECTRICITY, INTERNET, APPLIANCE, OTHER }

data class User(
    val id: Int, val name: String, val email: String, val password: String,
    val role: Role, val phone: String = ""
)

data class Property(
    val id: Int, val name: String, val address: String,
    val monthlyRent: Int, val securityDeposit: Int, val tenantId: Int? = null
)

data class Bill(
    val id: Int,
    val tenantId: Int,
    val title: String,
    val roomRent: Int,
    val electricity: Int,
    val maintenance: Int,
    val note: String,
    val issuedOn: LocalDate,
    val dueDate: LocalDate,
    val paid: Boolean = false,
    val paidOn: LocalDate? = null,
    val receiptUri: String? = null
) {
    val total: Int get() = roomRent + electricity + maintenance
}

data class Complaint(
    val id: Int, val tenantId: Int, val category: Category, val description: String,
    val priority: Priority, val status: Status = Status.SUBMITTED,
    val photoUri: String? = null, val landlordComment: String = "", val date: String
)

data class Announcement(val id: Int, val title: String, val message: String, val date: String)

data class AppNotification(
    val id: Int, val userId: Int, val title: String, val message: String,
    val date: String, val read: Boolean = false
)

fun billStatus(paid: Boolean, due: LocalDate, today: LocalDate = LocalDate.now()): RentStatus =
    when {
        paid -> RentStatus.PAID
        today.isAfter(due) -> RentStatus.LATE
        else -> RentStatus.PENDING
    }