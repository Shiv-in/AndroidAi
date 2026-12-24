package com.example.androidai

import com.example.androidai.sampler.pick
import com.example.androidai.sampler.probabilities
import com.example.androidai.sampler.scores
import com.example.androidai.sampler.shortlist
import org.junit.Assert.assertEquals
import org.junit.Test

class SamplerTest {

    @Test
    fun probabilities_addUpToOne() {
        val temperatures = listOf(0.1, 0.5, 1.0, 1.5, 2.0)
        for (temp in temperatures) {
            val probs = probabilities(scores, temp)
            val sum = probs.sumOf { it.second }
            assertEquals(1.0, sum, 1e-6)
        }
    }

    @Test
    fun topKOne_alwaysPicksFlexible() {
        val rawProbs = probabilities(scores, temperature = 1.0)
        val shortlisted = shortlist(rawProbs, topk = 1, topP = 1.0)

        assertEquals(1, shortlisted.size)
        assertEquals("flexible", shortlisted.first().first)

        repeat(100) {
            val picked = pick(shortlisted)
            assertEquals("flexible", picked)
        }
    }
}
