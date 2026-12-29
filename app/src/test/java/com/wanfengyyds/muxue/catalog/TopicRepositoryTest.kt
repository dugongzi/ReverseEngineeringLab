package com.wanfengyyds.muxue.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopicRepositoryTest {
    private val topics = TopicRepository.all

    @Test fun catalogHasUniqueDestinationsAndNoOrphans() {
        assertEquals(topics.size, topics.map { it.id }.distinct().size)
        assertEquals(Challenge.all.toSet(), topics.flatMap { it.challenges }.toSet())
        topics.forEach {
            assertTrue(it.challenges.isNotEmpty())
            assertEquals(it.challenges.size, it.challenges.distinct().size)
        }
        Challenge.all.forEach { assertEquals(it, Challenge.forActivity(it.destination)) }
        topics.flatMap { it.tools }.forEach { assertTrue(Challenge.forActivity(it.destination) == null) }
    }

    @Test fun networkTopicLabelsOnlyChallenges() {
        val network = topics.single { it.id == "network" }
        assertTrue(network.showTargets && network.guide != null)
        assertTrue(network.challenges.all { it.target != null })
        assertTrue(network.challenges.contains(Challenge.CINEMA))
        assertEquals(RequestTarget.LOCAL, Challenge.CINEMA.target)
        assertEquals(RequestTarget.LOCAL, Challenge.AES_RESPONSE.target)
        assertTrue(network.challenges.contains(Challenge.AES_RESPONSE))
        assertEquals(RequestTarget.EXTERNAL, Challenge.NETWORK.target)
        assertEquals(RequestTarget.EXTERNAL, Challenge.VIP_TYPE.target)
        assertTrue(network.tools.none { tool -> network.challenges.any { it.destination == tool.destination } })
    }

    @Test fun sharedChallengeHasOneIdentity() {
        val memberships = TopicRepository.topicsFor(Challenge.VIP_TYPE)
        assertEquals(setOf("member", "network"), memberships.map { it.id }.toSet())
        assertEquals(1, Challenge.all.count { it == Challenge.VIP_TYPE })
    }

    @Test fun toolSearchFindsItsTopicWithoutCreatingALevel() {
        assertEquals("network", TopicRepository.search("http").single().id)
        assertTrue(Challenge.all.none { TopicRepository.matches(it, "http") })
        assertTrue(TopicRepository.matches(Challenge.VIP_TYPE, "抓包"))
    }
}
