package com.example.weather.lab17

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Стресс-тест LoginValidator: проверяет, что при большом объёме входных данных
 * (в том числе граничных и случайных) валидатор не падает, не «зависает»
 * и всегда возвращает один из ожидаемых результатов.
 */
class LoginValidatorStressTest {

    companion object {
        const val ITERATIONS = 100_000
        const val MAX_SINGLE_CALL_MS = 50L     // жёсткий предел времени одного вызова
        const val MAX_TOTAL_MS = 20_000L       // предел времени всего прогона
    }

    // --- 1. Массовый прогон граничных случаев -------------------------------

    @Test
    fun stress_boundaries_consistentResults() {
        val passwords = listOf("", " ", "1", "12", "123", "1234", "12345", "x".repeat(10_000))
        repeat(ITERATIONS / passwords.size) { i ->
            for (password in passwords) {
                val result = LoginValidator.validate("user$i", password)
                when {
                    password.isBlank() -> assertEquals(LoginValidator.Error.EMPTY_PASSWORD, result)
                    password.length < LoginValidator.MIN_PASSWORD_LENGTH -> assertEquals(LoginValidator.Error.SHORT_PASSWORD, result)
                    else -> assertNull(result)
                }
            }
        }
    }

    // --- 2. Случайные данные: только ожидаемые исходы -----------------------

    @Test
    fun stress_randomInput_neverCrashesAndReturnsExpectedValues() {
        val allowed = LoginValidator.Error.values().toSet()
        val random = Random(42) // фиксированный seed — воспроизводимый прогон
        var nullCount = 0
        var errorCount = 0

        repeat(ITERATIONS) {
            val login = random.nextBytes(random.nextInt(0, 64)).toString(Charsets.UTF_8)
            val password = random.nextBytes(random.nextInt(0, 64)).toString(Charsets.UTF_8)
            val result = LoginValidator.validate(login, password)

            assertTrue("Неожидаемый результат: $result", result == null || result in allowed)
            if (result == null) nullCount++ else errorCount++
        }
        // sanity-check: за прогон должны встретиться оба исхода
        assertTrue(nullCount > 0)
        assertTrue(errorCount > 0)
    }

    // --- 3. Производительность: вызов не должен «тормозить» -----------------

    @Test
    fun stress_performance_singleCallWithinBudget() {
        val longPassword = "p".repeat(1_000_000) // 1 млн символов
        repeat(1_000) {
            val start = System.nanoTime()
            LoginValidator.validate("stress-user", longPassword)
            val elapsedMs = (System.nanoTime() - start) / 1_000_000
            assertTrue("Слишком долгий вызов: ${elapsedMs} мс", elapsedMs <= MAX_SINGLE_CALL_MS)
        }
    }

    // --- 4. Общее время большого прогона ------------------------------------

    @Test
    fun stress_overallRuntime_withinBudget() {
        val start = System.currentTimeMillis()
        repeat(ITERATIONS) { i ->
            LoginValidator.validate("login$i", if (i % 3 == 0) "" else "pass$i")
        }
        val total = System.currentTimeMillis() - start
        assertTrue("Прогон слишком долгий: $total мс", total <= MAX_TOTAL_MS)
    }
}
