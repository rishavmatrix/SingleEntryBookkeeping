package com.application.frontend;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicReference;

import android.content.Context;
import android.os.Build;
import android.view.View;
import android.widget.Button;

import androidx.biometric.BiometricManager;
import androidx.test.core.app.ApplicationProvider;
import androidx.work.Configuration;
import androidx.work.testing.WorkManagerTestInitHelper;

import com.application.backend.BusinessPartner;
import com.application.backend.SEBPASSWORD;
import com.application.backup.BackupManager;
import com.application.backup.DriveBackupClient;
import com.application.db.SQLOpenHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowBiometricManager;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class BiometricAndBackupUiTest {

	private Context context;

	@Before
	public void setUp() {
		context = ApplicationProvider.getApplicationContext();
		context.deleteDatabase(SQLOpenHelper.DATABASE_NAME);
		WorkManagerTestInitHelper.initializeTestWorkManager(
				context,
				new Configuration.Builder().build()
		);
		BackupSyncActivity.setDependenciesForTesting(null, null);
	}

	@After
	public void tearDown() {
		BackupSyncActivity.setDependenciesForTesting(null, null);
	}

	@Test
	public void biometricAuthenticatorsIncludeFaceTouchAndDeviceCredential() {
		int auth = BiometricAuthHelper.getAllowedAuthenticators();
		assertTrue((auth & BiometricManager.Authenticators.DEVICE_CREDENTIAL) != 0);
		assertTrue((auth & BiometricManager.Authenticators.BIOMETRIC_WEAK) != 0);
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
			assertTrue((auth & BiometricManager.Authenticators.BIOMETRIC_STRONG) != 0);
		}
	}

	@Test
	public void passwordActivityForcesBiometricWhenEnrolled() {
		new SEBPASSWORD(context).setPassword("1234");
		ShadowBiometricManager shadowBio = Shadow.extract(
				context.getSystemService(android.hardware.biometrics.BiometricManager.class)
		);
		shadowBio.setCanAuthenticate(true);

		password activity = Robolectric.buildActivity(password.class).setup().get();
		Button btnBio = activity.findViewById(R.id.btn_biometric_unlock);
		assertNotNull(btnBio);
		assertEquals(View.VISIBLE, btnBio.getVisibility());
		assertTrue(BiometricAuthHelper.isAvailable(activity));
	}

	@Test
	public void backupSyncActivityUploadsAndRestoresWithPassword() throws Exception {
		new SEBPASSWORD(context).setPassword("pass99");
		BusinessPartner dao = new BusinessPartner(context);
		int id = dao.createBusinessPartner("Sync Partner", "Noida", "Note");
		new BusinessPartner(id, "Sync Partner", "Noida", "Note").enterDebit(
				new BigDecimal("420.00"), null, context, Timestamp.valueOf("2026-12-09 10:00:00"));

		final AtomicReference<String> remoteBlob = new AtomicReference<String>();
		BackupSyncActivity.setDependenciesForTesting(
				new DriveBackupClient() {
					@Override
					public RemoteBackupInfo uploadBackup(String accessToken, String encryptedPayload) {
						remoteBlob.set(encryptedPayload);
						return new RemoteBackupInfo("id-1", "2026-12-09T10:00:00Z", encryptedPayload.length());
					}

					@Override
					public String downloadBackup(String accessToken) {
						return remoteBlob.get();
					}

					@Override
					public RemoteBackupInfo getBackupInfo(String accessToken) {
						return null;
					}
				},
				ctx -> "mock-token"
		);

		BackupSyncActivity activity = Robolectric.buildActivity(BackupSyncActivity.class).setup().get();
		activity.performManualBackup();
		Thread.sleep(300);
		ShadowLooper.idleMainLooper();
		assertNotNull(remoteBlob.get());

		// Mutate local DB, then restore via password
		dao.createBusinessPartner("Temp Partner", "Surat", "");
		assertEquals(2, BusinessPartner.getAllBusinessPartners(context).size());

		activity.executePasswordProtectedRestore("pass99");
		Thread.sleep(300);
		ShadowLooper.idleMainLooper();
		assertEquals(1, BusinessPartner.getAllBusinessPartners(context).size());
		assertEquals("Sync Partner", BusinessPartner.getAllBusinessPartners(context).get(0).getName());
	}
}
