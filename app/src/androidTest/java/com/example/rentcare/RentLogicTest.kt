package com.example.rentcare

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class RentLogicTest {
    @Test fun paidRentIsPaid() =
        assertEquals(RentStatus.PAID, computeRentStatus(true, LocalDate.of(2026, 12, 20)))

    @Test fun unpaidAfterDueDayIsLate() =
        assertEquals(RentStatus.LATE, computeRentStatus(false, LocalDate.of(2026, 12, 10)))

    @Test fun unpaidBeforeDueDayIsPending() =
        assertEquals(RentStatus.PENDING, computeRentStatus(false, LocalDate.of(2026, 12, 3)))
}