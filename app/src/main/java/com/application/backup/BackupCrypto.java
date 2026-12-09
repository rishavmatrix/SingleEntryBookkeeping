package com.application.backup;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.spec.KeySpec;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import android.util.Base64;

import org.json.JSONException;
import org.json.JSONObject;

public final class BackupCrypto {

	public static final String FORMAT_VERSION = "SEB_BACKUP_V1";
	private static final String KDF_ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
	private static final int SALT_LENGTH_BYTES = 16;
	private static final int IV_LENGTH_BYTES = 12;
	private static final int GCM_TAG_BITS = 128;
	private static final int KEY_BITS = 256;
	private static final int PBKDF2_ITERATIONS = 65536;

	private BackupCrypto() {
	}

	public static String encrypt(String plaintextJson, String password) throws GeneralSecurityException, JSONException {
		if (plaintextJson == null) {
			throw new IllegalArgumentException("Backup payload cannot be null");
		}
		if (password == null || password.isEmpty()) {
			throw new IllegalArgumentException("Password is required to encrypt backup");
		}

		SecureRandom random = new SecureRandom();
		byte[] salt = new byte[SALT_LENGTH_BYTES];
		random.nextBytes(salt);
		byte[] iv = new byte[IV_LENGTH_BYTES];
		random.nextBytes(iv);

		SecretKey key = deriveKey(password, salt);
		Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
		cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
		byte[] ciphertext = cipher.doFinal(plaintextJson.getBytes(StandardCharsets.UTF_8));

		JSONObject envelope = new JSONObject();
		envelope.put("format", FORMAT_VERSION);
		envelope.put("salt", Base64.encodeToString(salt, Base64.NO_WRAP));
		envelope.put("iv", Base64.encodeToString(iv, Base64.NO_WRAP));
		envelope.put("ciphertext", Base64.encodeToString(ciphertext, Base64.NO_WRAP));
		return envelope.toString();
	}

	public static String decrypt(String encryptedEnvelope, String password)
			throws GeneralSecurityException, JSONException {
		if (encryptedEnvelope == null || encryptedEnvelope.trim().isEmpty()) {
			throw new IllegalArgumentException("Backup envelope is empty");
		}
		if (password == null || password.isEmpty()) {
			throw new IllegalArgumentException("Password is required to decrypt backup");
		}

		JSONObject envelope = new JSONObject(encryptedEnvelope);
		String format = envelope.optString("format", "");
		if (!FORMAT_VERSION.equals(format)) {
			throw new IllegalArgumentException("Unsupported backup format: " + format);
		}

		byte[] salt = Base64.decode(envelope.getString("salt"), Base64.DEFAULT);
		byte[] iv = Base64.decode(envelope.getString("iv"), Base64.DEFAULT);
		byte[] ciphertext = Base64.decode(envelope.getString("ciphertext"), Base64.DEFAULT);

		SecretKey key = deriveKey(password, salt);
		Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
		cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
		byte[] plaintext = cipher.doFinal(ciphertext);
		return new String(plaintext, StandardCharsets.UTF_8);
	}

	private static SecretKey deriveKey(String password, byte[] salt) throws GeneralSecurityException {
		SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF_ALGORITHM);
		KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_BITS);
		byte[] secretBytes = factory.generateSecret(spec).getEncoded();
		return new SecretKeySpec(secretBytes, "AES");
	}
}
