package com.wanfengyyds.muxue.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateApiTest {
    private val sample = """{"code":200,"msg":{"version":"11","app_update_url":"https://example.org/app",
        "app_update_show":"新版本","app_update_must":"y"}}"""

    @Test fun integerVersionAndForcedFlag() {
        val release = UpdateApi.latest(sample)
        assertTrue(release.forced)
        assertEquals("新版本", release.notes)
        assertTrue(release.newerThan(10, "10.0.0"))
        assertFalse(release.newerThan(11, "10.0.0"))
        assertFalse(UpdateApi.latest(sample.replace("y", "n")).forced)
    }

    @Test fun forceFlagAcceptsApiTypes() {
        val template = sample.replace("\"y\"", "FLAG")
        for (flag in listOf("\"y\"", "\" Y \"", "\"yes\"", "1", "true")) {
            assertTrue(UpdateApi.latest(template.replace("FLAG", flag)).forced)
        }
        for (flag in listOf("\"n\"", "0", "false", "null")) {
            assertFalse(UpdateApi.latest(template.replace("FLAG", flag)).forced)
        }
    }

    @Test fun packedVersionCodes() {
        val release = UpdateApi.latest(sample).copy(version = "1001")
        assertEquals("10.0.1", release.displayName)
        assertFalse(release.newerThan(1001, "10.0.1"))
        assertTrue(release.copy(version = "1002").newerThan(1001, "10.0.1"))
        assertEquals("10.1.0", release.copy(version = "1010").displayName)
        assertEquals("11.0.0", release.copy(version = "1100").displayName)
    }

    @Test fun numericSegments() {
        val release = UpdateApi.latest(sample).copy(version = "10.0.10")
        assertTrue(release.newerThan(10, "10.0.9"))
        assertFalse(release.newerThan(10, "10.1.0"))
        assertFalse(release.copy(version = "10.0").newerThan(10, "10.0.0"))
    }

    @Test fun announcements() {
        assertEquals("公告", UpdateApi.notice("""{"code":200,"msg":{"app_gg":" 公告 "}}"""))
        assertEquals("", UpdateApi.notice("""{"code":200,"msg":{"app_gg":""}}"""))
    }

    @Test fun olderVersionWithoutDownloadUrl() {
        val release = UpdateApi.latest("""{"code":200,"msg":{"version":"1.0","app_update_url":"","app_update_must":"n"}}""")
        assertFalse(release.newerThan(10, "10.0.0"))
        assertFalse(release.hasDownloadUrl())
    }

    @Test fun validatesDownloadTargets() {
        val release = UpdateApi.latest(sample)
        assertTrue(release.hasDownloadUrl())
        assertFalse(release.copy(url = "").hasDownloadUrl())
        assertFalse(release.copy(url = "file:///app.apk").hasDownloadUrl())
        assertFalse(release.copy(url = "invalid address").hasDownloadUrl())
    }

    @Test fun rejectsInvalidResponses() {
        assertTrue(runCatching { UpdateApi.latest(sample.replace("200", "403")) }.isFailure)
        assertTrue(runCatching { UpdateApi.latest("""{"code":200,"msg":{}}""") }.isFailure)
    }
}
