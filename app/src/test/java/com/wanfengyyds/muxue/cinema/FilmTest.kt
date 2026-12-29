package com.wanfengyyds.muxue.cinema

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilmTest {
    @Test fun onlyVerifiedMembersCanPlayExclusiveTitles() {
        val films = Film.values()
        assertTrue(films.any { it.exclusive } && films.any { !it.exclusive })
        films.forEach {
            assertEquals(!it.exclusive, it.canWatch(null))
            assertEquals(!it.exclusive, it.canWatch(false))
            assertTrue(it.canWatch(true))
        }
    }
}
