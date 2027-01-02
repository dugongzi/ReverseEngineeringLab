package com.wanfengyyds.muxue.pages.fragment1.vmp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VmpVmTest {
    @Test fun acceptsOnlyTheExactCode() {
        assertTrue(VmpVm.verify("MUXUE2026"))
        assertFalse(VmpVm.verify("MUXUE2025"))
        assertFalse(VmpVm.verify("MUXUE2026X"))
        assertFalse(VmpVm.verify("MUX"))
        assertFalse(VmpVm.verify(""))
    }
}
