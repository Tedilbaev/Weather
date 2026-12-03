package com.example.weather.lab17

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoginValidatorTest {

    @Test
    fun emptyLogin_returnsEmptyLogin() {
        assertEquals(
            LoginValidator.Error.EMPTY_LOGIN,
            LoginValidator.validate("", "1234")
        )
    }

    @Test
    fun whitespaceOnlyLogin_returnsEmptyLogin() {
        assertEquals(
            LoginValidator.Error.EMPTY_LOGIN,
            LoginValidator.validate("   ", "1234")
        )
    }

    @Test
    fun emptyPassword_returnsEmptyPassword() {
        assertEquals(
            LoginValidator.Error.EMPTY_PASSWORD,
            LoginValidator.validate("user", "  ")
        )
    }

    @Test
    fun whitespaceOnlyPassword_returnsEmptyPassword() {
        assertEquals(
            LoginValidator.Error.EMPTY_PASSWORD,
            LoginValidator.validate("user", "\t\n")
        )
    }

    @Test
    fun shortPassword_returnsShortPassword() {
        assertEquals(
            LoginValidator.Error.SHORT_PASSWORD,
            LoginValidator.validate("user", "12")
        )
    }

    @Test
    fun singleCharPassword_returnsShortPassword() {
        assertEquals(
            LoginValidator.Error.SHORT_PASSWORD,
            LoginValidator.validate("user", "x")
        )
    }

    @Test
    fun threeCharPassword_returnsShortPassword() {
        assertEquals(
            LoginValidator.Error.SHORT_PASSWORD,
            LoginValidator.validate("user", "123")
        )
    }

    @Test
    fun validInput_returnsNull() {
        assertNull(LoginValidator.validate("user", "1234"))
    }

    @Test
    fun validInput_longPassword_returnsNull() {
        assertNull(LoginValidator.validate("user", "veryLongPassword123"))
    }

    @Test
    fun validInput_withSpecialCharsInPassword_returnsNull() {
        assertNull(LoginValidator.validate("user", "p@\$w0rd!"))
    }

    @Test
    fun loginWithUnicodeCharacters_validPassword_returnsNull() {
        assertNull(LoginValidator.validate("пользователь", "1234"))
    }

    @Test
    fun bothEmpty_returnsEmptyLogin() {
        // Приоритет ошибки: логин проверяется первым
        assertEquals(
            LoginValidator.Error.EMPTY_LOGIN,
            LoginValidator.validate("", "")
        )
    }

    @Test
    fun bothWhitespace_returnsEmptyLogin() {
        assertEquals(
            LoginValidator.Error.EMPTY_LOGIN,
            LoginValidator.validate("  ", "  ")
        )
    }

    @Test
    fun loginEmptyPasswordShort_returnsEmptyLogin() {
        // Приоритет: логин
        assertEquals(
            LoginValidator.Error.EMPTY_LOGIN,
            LoginValidator.validate("", "12")
        )
    }

    @Test
    fun loginWhitespacePasswordShort_returnsEmptyLogin() {
        assertEquals(
            LoginValidator.Error.EMPTY_LOGIN,
            LoginValidator.validate(" ", "abc")
        )
    }
}