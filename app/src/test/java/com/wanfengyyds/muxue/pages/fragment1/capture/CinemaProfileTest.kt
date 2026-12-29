package com.wanfengyyds.muxue.pages.fragment1.capture

import com.wanfengyyds.muxue.cinema.Film
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CinemaProfileTest {
    @Test fun onlyVipFlagControlsExclusivePlayback() {
        val film = Film.values().first { it.exclusive }
        val user = CinemaProfile(CinemaProfile.NAME, CinemaProfile.ID, true, 0L)
        assertTrue(film.canWatch(user.isVip))
        assertTrue(film.canWatch(user.copy(vipEndTime = 1L).isVip))
        assertFalse(film.canWatch(user.copy(isVip = false, vipEndTime = Long.MAX_VALUE).isVip))
    }
}
