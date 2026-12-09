package com.application.backup;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.security.GeneralSecurityException;
import java.sql.Timestamp;
import java.util.List;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.application.backend.BusinessPartner;
import com.application.backend.SEBPASSWORD;
import com.application.backend.Transaction;
import com.application.backend.TransactionType;
import com.application.db.SQLOpenHelper;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class BackupCryptoAndManagerTest {

	private Context context;

	@Before
	public void setUp() {
		context = ApplicationProvider.getApplicationContext();
		context.deleteDatabase(SQLOpenHelper.DATABASE_NAME);
	}

	@Test
	public void cryptoEncryptDecryptAndValidation() throws Exception {
		String secret = "{\"hello\":\"world\"}";
		String encrypted = BackupCrypto.encrypt(secret, "myPass123");
		assertTrue(encrypted.contains(BackupCrypto.FORMAT_VERSION));
		assertEquals(secret, BackupCrypto.decrypt(encrypted, "myPass123"));

		try {
			BackupCrypto.decrypt(encrypted, "wrongPass");
			fail("Expected GeneralSecurityException on wrong password");
		} catch (GeneralSecurityException expected) {
			// expected
		}

		try {
			BackupCrypto.encrypt(null, "pass");
			fail("Expected IllegalArgumentException");
		} catch (IllegalArgumentException expected) {
			// expected
		}

		try {
			BackupCrypto.encrypt(secret, "");
			fail("Expected IllegalArgumentException");
		} catch (IllegalArgumentException expected) {
			// expected
		}

		try {
			BackupCrypto.decrypt("{\"format\":\"OLD\"}", "pass");
			fail("Expected IllegalArgumentException");
		} catch (IllegalArgumentException expected) {
			// expected
		}
	}

	@Test
	public void encryptedBackupAndPasswordProtectedRestoreRoundtrip() throws Exception {
		SEBPASSWORD pw = new SEBPASSWORD(context);
		pw.setPassword("secret123");

		BusinessPartner dao = new BusinessPartner(context);
		int bpId = dao.createBusinessPartner("Backup Partner", "Pune", "Monthly");
		BusinessPartner partner = new BusinessPartner(bpId, "Backup Partner", "Pune", "Monthly");
		partner.enterDebit(new BigDecimal("250.75"), "Sale", context, Timestamp.valueOf("2026-12-09 10:00:00"));
		partner.enterCredit(new BigDecimal("50.25"), "Cash", context, Timestamp.valueOf("2026-12-09 11:00:00"));

		// Wrong password on createEncryptedBackup is rejected
		try {
			BackupManager.createEncryptedBackup(context, "wrong");
			fail("Expected SecurityException");
		} catch (SecurityException expected) {
			// expected
		}

		String encrypted = BackupManager.createEncryptedBackupWithStoredPassword(context);
		assertNotNull(encrypted);

		// Add another partner locally to confirm restore refreshes local DB to backup snapshot
		dao.createBusinessPartner("Extra Unbacked Partner", "Goa", "");
		assertEquals(2, BusinessPartner.getAllBusinessPartners(context).size());

		// Wrong password during restore is rejected and does NOT overwrite local DB
		try {
			BackupManager.restoreFromEncryptedBackup(context, encrypted, "wrong");
			fail("Expected SecurityException");
		} catch (SecurityException expected) {
			assertEquals(2, BusinessPartner.getAllBusinessPartners(context).size());
		}

		// Valid password restores exact backup snapshot
		BackupManager.RestoreResult result = BackupManager.restoreFromEncryptedBackup(context, encrypted, "secret123");
		assertEquals(1, result.partnerCount);
		assertEquals(2, result.transactionCount);

		List<BusinessPartner> restoredPartners = BusinessPartner.getAllBusinessPartners(context);
		assertEquals(1, restoredPartners.size());
		assertEquals("Backup Partner", restoredPartners.get(0).getName());
		assertEquals(new BigDecimal("200.50"), restoredPartners.get(0).getFinalValue(context));

		// Also verify restore on a fresh DB (new phone without local password)
		context.deleteDatabase(SQLOpenHelper.DATABASE_NAME);
		assertFalse(new SEBPASSWORD(context).hasPassword());

		BackupManager.RestoreResult freshRestore =
				BackupManager.restoreFromEncryptedBackup(context, encrypted, "secret123");
		assertEquals(1, freshRestore.partnerCount);
		assertEquals(2, freshRestore.transactionCount);
		assertEquals(0, new SEBPASSWORD(context).validatePassword("secret123"));
	}
}
