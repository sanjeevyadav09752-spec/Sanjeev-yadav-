package com.example

import com.example.data.security.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    @Test
    fun hashAndVerify_usesUniqueSaltAndRejectsInvalidPassword() {
        val salt1 = PasswordHasher.generateSalt()
        val salt2 = PasswordHasher.generateSalt()
        assertNotEquals(salt1, salt2)

        val hash1 = PasswordHasher.hashPassword("SanjeevOwner#2026", salt1)
        val hash2 = PasswordHasher.hashPassword("SanjeevOwner#2026", salt2)
        assertNotEquals(hash1, hash2)

        assertTrue(PasswordHasher.verifyPassword("SanjeevOwner#2026", salt1, hash1))
        assertFalse(PasswordHasher.verifyPassword("WrongPass", salt1, hash1))
    }
}
