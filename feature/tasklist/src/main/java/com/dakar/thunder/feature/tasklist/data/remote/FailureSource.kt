package com.dakar.thunder.feature.tasklist.data.remote

import kotlin.random.Random

/** Decides whether a simulated network call should fail. Injectable so tests can force either outcome. */
fun interface FailureSource {
    fun shouldFail(): Boolean
}

class RandomFailureSource(
    private val random: Random = Random.Default,
    private val failureRate: Double = 0.15,
) : FailureSource {
    override fun shouldFail(): Boolean = random.nextDouble() < failureRate
}
