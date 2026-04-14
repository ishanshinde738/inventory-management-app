package com.example.inventoryapp.data.utils

import java.security.MessageDigest

/**
 * A utility object for hashing passwords.
 */
object HashingUtils {

    /**
     * Hashes a given password string using the SHA-256 algorithm.
     *
     * @param password The plain-text password to hash.
     * @return A 64-character hexadecimal string representing the SHA-256 hash.
     */
    fun hashPassword(password: String): String {
        return try {
            val bytes = password.toByteArray()
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(bytes)
            // Convert the byte array to a hexadecimal string
            digest.fold("") { str, it -> str + "%02x".format(it) }
        } catch (e: Exception) {
            // In a real app, handle this exception more gracefully
            e.printStackTrace()
            // Fallback to a simple (but not secure) hash if SHA-256 is not available
            "fallback_${password.hashCode()}"
        }
    }
}