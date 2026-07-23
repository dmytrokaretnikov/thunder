package com.dakar.thunder.feature.tasklist.data.remote

import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class FakeTaskApiServiceTest {
    @Test
    fun `returns the seeded tasks when the failure source allows it`() =
        runTest {
            val api = FakeTaskApiService(failureSource = { false }, delayRangeMs = 0L..0L)

            val tasks = api.getTasks(token = "token")

            assertEquals(4, tasks.size)
            assertEquals("Renew domain registration", tasks.first().title)
        }

    @Test
    fun `throws when the failure source forces a failure`() =
        runTest {
            val api = FakeTaskApiService(failureSource = { true }, delayRangeMs = 0L..0L)

            try {
                api.getTasks(token = "token")
                fail("Expected an IOException")
            } catch (expected: IOException) {
                // expected
            }
        }

    @Test
    fun `delays by the configured amount before responding`() =
        runTest {
            val api = FakeTaskApiService(failureSource = { false }, delayRangeMs = 500L..500L)

            api.getTasks(token = "token")

            assertEquals(500L, currentTime)
        }
}
