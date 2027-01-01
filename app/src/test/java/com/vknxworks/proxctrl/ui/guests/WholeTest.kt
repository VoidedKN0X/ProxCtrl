package com.vknxworks.proxctrl.ui.guests

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A number field never turns what was typed into another number. */
class WholeTest {
    @Test fun aWholeNumberIsTaken() {
        assertEquals(15L, whole("15", 1L..100L))
        assertEquals(15L, whole(" 15 ", 1L..100L))
        assertEquals(0L, whole("0", 0L..100L))
    }

    @Test fun anythingElseIsNoNumber() {
        for (t in listOf("", " ", "1.5", "12,75", "1 000", "1.2.3", "8GB", "-", "99999999999999999999")) assertNull(t, whole(t, 0L..999_999_999L))
    }

    @Test fun outsideItsLimitsIsNoNumber() {
        assertNull(whole("0", 1L..512L)); assertNull(whole("513", 1L..512L)); assertNull(whole("-5", 0L..100L))
    }

    @Test fun aVlanMayBeEmptyButNotUnreadable() {
        assertTrue(CreateChecks.vlan("")); assertTrue(CreateChecks.vlan("4094"))
        assertFalse(CreateChecks.vlan("1.5")); assertFalse(CreateChecks.vlan("4095")); assertFalse(CreateChecks.vlan("0"))
    }
}
