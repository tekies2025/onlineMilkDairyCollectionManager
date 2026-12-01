package com.dairy.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Base64;

/**
 * Utility for secure password hashing and verification.
 * Uses SHA-256 with a cryptographically secure 16-byte random salt.
 * Stored format: salt$hash (Base64 encoded)
 *
 * Supports transparent backward-compatibility with legacy plaintext passwords.
 */
public class PasswordUtil {

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final String DELIMITER = "$";

	/**
	 * Hashes a plaintext password with a freshly generated random salt.
	 */
	public static String hashPassword(String plainPassword) {
		if (plainPassword == null || plainPassword.isEmpty()) {
			throw new IllegalArgumentException("Password cannot be empty");
		}
		byte[] salt = new byte[16];
		RANDOM.nextBytes(salt);
		byte[] hash = computeHash(plainPassword, salt);

		String saltB64 = Base64.getEncoder().encodeToString(salt);
		String hashB64 = Base64.getEncoder().encodeToString(hash);
		return saltB64 + DELIMITER + hashB64;
	}

	/**
	 * Verifies an entered plaintext password against a stored password.
	 * If stored password is a salt$hash format, verifies using salt.
	 * If stored password is an older plaintext format, compares directly.
	 */
	public static boolean verifyPassword(String plainPassword, String storedPassword) {
		if (plainPassword == null || storedPassword == null) {
			return false;
		}

		if (isHashed(storedPassword)) {
			try {
				int idx = storedPassword.indexOf(DELIMITER);
				String saltB64 = storedPassword.substring(0, idx);
				String hashB64 = storedPassword.substring(idx + 1);

				byte[] salt = Base64.getDecoder().decode(saltB64);
				byte[] expectedHash = Base64.getDecoder().decode(hashB64);
				byte[] computedHash = computeHash(plainPassword, salt);

				return MessageDigest.isEqual(expectedHash, computedHash);
			} catch (Exception e) {
				return false;
			}
		}

		// Backward compatibility: legacy plaintext match
		return plainPassword.equals(storedPassword);
	}

	/**
	 * Checks whether the stored password format is already hashed.
	 */
	public static boolean isHashed(String storedPassword) {
		if (storedPassword == null) return false;
		int idx = storedPassword.indexOf(DELIMITER);
		if (idx <= 0 || idx == storedPassword.length() - 1) {
			return false;
		}
		try {
			String saltPart = storedPassword.substring(0, idx);
			String hashPart = storedPassword.substring(idx + 1);
			return saltPart.length() >= 20 && hashPart.length() >= 40;
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * Transparently migrates/upgrades a legacy plaintext password in the database to a secure hash.
	 */
	public static void upgradePasswordIfLegacy(Connection con, String table, String idColumn, String idValue, String plainPassword, String storedPassword) {
		if (!isHashed(storedPassword)) {
			try {
				String newHashed = hashPassword(plainPassword);
				String sql = "UPDATE " + table + " SET password=? WHERE " + idColumn + "=?";
				try (PreparedStatement ps = con.prepareStatement(sql)) {
					ps.setString(1, newHashed);
					ps.setString(2, idValue);
					ps.executeUpdate();
				}
			} catch (Exception e) {
				// Log but do not block login
				System.err.println("Warning: failed to auto-upgrade password for " + idValue + ": " + e.getMessage());
			}
		}
	}

	private static byte[] computeHash(String password, byte[] salt) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			md.update(salt);
			return md.digest(password.getBytes(StandardCharsets.UTF_8));
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("SHA-256 algorithm not available", e);
		}
	}
}
