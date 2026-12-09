package com.application.backup;

import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.work.Configuration;
import androidx.work.ListenableWorker;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;
import androidx.work.testing.TestWorkerBuilder;
import androidx.work.testing.WorkManagerTestInitHelper;

import com.application.backend.BusinessPartner;
import com.application.backend.SEBPASSWORD;
import com.application.db.SQLOpenHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class DriveBackupClientAndSchedulerTest {

	private Context context;

	@Before
	public void setUp() {
		context = ApplicationProvider.getApplicationContext();
		context.deleteDatabase(SQLOpenHelper.DATABASE_NAME);
		WorkManagerTestInitHelper.initializeTestWorkManager(
				context,
				new Configuration.Builder().build()
		);
		DriveBackupWorker.setDependenciesForTesting(null, null);
	}

	@After
	public void tearDown() {
		DriveBackupWorker.setDependenciesForTesting(null, null);
	}

	@Test
	public void googleDriveRestClientCreateUpdateDownloadAndErrors() throws Exception {
		final AtomicReference<String> storedContent = new AtomicReference<String>(null);

		GoogleDriveRestClient client = new GoogleDriveRestClient() {
			@Override
			protected HttpURLConnection openConnection(final String urlStr, final String reqMethod,
					final String reqToken) throws IOException {
				return new HttpURLConnection(new URL(urlStr)) {
					private final ByteArrayOutputStream requestOut = new ByteArrayOutputStream();

					@Override
					public void connect() {
					}

					@Override
					public void disconnect() {
					}

					@Override
					public boolean usingProxy() {
						return false;
					}

					@Override
					public OutputStream getOutputStream() {
						return requestOut;
					}

					@Override
					public int getResponseCode() {
						if (!"test-token".equals(reqToken)) {
							return 401;
						}
						if ("POST".equals(reqMethod)) {
							String reqText = new String(requestOut.toByteArray(), StandardCharsets.UTF_8);
							int idx = reqText.lastIndexOf("\r\n\r\n");
							String payload = reqText.substring(idx + 4, reqText.lastIndexOf("\r\n--"));
							storedContent.set(payload);
						} else if ("PATCH".equals(reqMethod)) {
							storedContent.set(new String(requestOut.toByteArray(), StandardCharsets.UTF_8));
						}
						return 200;
					}

					@Override
					public InputStream getInputStream() {
						if ("GET".equals(reqMethod) && urlStr.contains("alt=media")) {
							return new ByteArrayInputStream(storedContent.get().getBytes(StandardCharsets.UTF_8));
						}
						if ("GET".equals(reqMethod)) {
							String resp = storedContent.get() == null
									? "{\"files\":[]}"
									: "{\"files\":[{\"id\":\"file-123\",\"name\":\"seb_backup.enc\",\"modifiedTime\":\"2026-12-09T08:00:00Z\",\"size\":42}]}";
							return new ByteArrayInputStream(resp.getBytes(StandardCharsets.UTF_8));
						}
						String resp = "{\"id\":\"file-123\",\"modifiedTime\":\"2026-12-09T08:05:00Z\",\"size\":50}";
						return new ByteArrayInputStream(resp.getBytes(StandardCharsets.UTF_8));
					}

					@Override
					public InputStream getErrorStream() {
						return new ByteArrayInputStream("{\"error\":\"unauthorized\"}".getBytes(StandardCharsets.UTF_8));
					}
				};
			}
		};

		try {
			client.getBackupInfo("");
			fail("Expected IllegalArgumentException");
		} catch (IllegalArgumentException expected) {
			// expected
		}

		try {
			client.getBackupInfo("bad-token");
			fail("Expected IOException on 401");
		} catch (IOException expected) {
			assertTrue(expected.getMessage().contains("401"));
		}

		assertNull(client.getBackupInfo("test-token"));

		try {
			client.downloadBackup("test-token");
			fail("Expected IOException when no backup exists");
		} catch (IOException expected) {
			// expected
		}

		DriveBackupClient.RemoteBackupInfo created = client.uploadBackup("test-token", "{\"v\":1}");
		assertEquals("file-123", created.fileId);
		assertEquals("{\"v\":1}", client.downloadBackup("test-token"));

		DriveBackupClient.RemoteBackupInfo updated = client.uploadBackup("test-token", "{\"v\":2}");
		assertEquals("file-123", updated.fileId);
		assertEquals("{\"v\":2}", client.downloadBackup("test-token"));
	}

	@Test
	public void schedulerSchedulesTwoHourPeriodicWorkAndPreferencesWork() throws Exception {
		PeriodicWorkRequest req = BackupScheduler.buildPeriodicBackupRequest();
		assertEquals(TimeUnit.HOURS.toMillis(2), req.getWorkSpec().intervalDuration);
		assertEquals(NetworkType.CONNECTED, req.getWorkSpec().constraints.getRequiredNetworkType());

		BackupScheduler.schedulePeriodicBackup(context);
		assertTrue(BackupPreferences.isAutoBackupEnabled(context));

		List<WorkInfo> infos = WorkManager.getInstance(context)
				.getWorkInfosForUniqueWork(BackupScheduler.PERIODIC_BACKUP_WORK_NAME)
				.get();
		assertEquals(1, infos.size());
		assertEquals(WorkInfo.State.ENQUEUED, infos.get(0).getState());

		BackupScheduler.cancelPeriodicBackup(context);
		assertFalse(BackupPreferences.isAutoBackupEnabled(context));

		BackupPreferences.setConnectedAccountEmail(context, "user@example.com");
		assertEquals("user@example.com", BackupPreferences.getConnectedAccountEmail(context));
	}

	@Test
	public void driveBackupWorkerHandlesSuccessRetryAndFailure() throws Exception {
		DriveBackupWorker workerNoPassword = TestWorkerBuilder.from(context, DriveBackupWorker.class).build();
		DriveBackupWorker.setDependenciesForTesting(
				new DriveBackupClient() {
					@Override
					public RemoteBackupInfo uploadBackup(String accessToken, String encryptedPayload) {
						return new RemoteBackupInfo("1", "now", encryptedPayload.length());
					}

					@Override
					public String downloadBackup(String accessToken) {
						return "";
					}

					@Override
					public RemoteBackupInfo getBackupInfo(String accessToken) {
						return null;
					}
				},
				ctx -> "token"
		);
		assertEquals(ListenableWorker.Result.failure(), workerNoPassword.doWork());

		new SEBPASSWORD(context).setPassword("pw123");
		BusinessPartner bp = new BusinessPartner(context);
		int id = bp.createBusinessPartner("Cloud Partner", "Delhi", "");
		new BusinessPartner(id, "Cloud Partner", "Delhi", "").enterDebit(
				new BigDecimal("100"), null, context, Timestamp.valueOf("2026-12-09 10:00:00"));

		final AtomicReference<String> uploadedPayload = new AtomicReference<String>();
		DriveBackupWorker.setDependenciesForTesting(
				new DriveBackupClient() {
					@Override
					public RemoteBackupInfo uploadBackup(String accessToken, String encryptedPayload) {
						uploadedPayload.set(encryptedPayload);
						return new RemoteBackupInfo("file-1", "2026-12-09T10:00:00Z", encryptedPayload.length());
					}

					@Override
					public String downloadBackup(String accessToken) {
						return uploadedPayload.get();
					}

					@Override
					public RemoteBackupInfo getBackupInfo(String accessToken) {
						return null;
					}
				},
				ctx -> "valid-token"
		);
		DriveBackupWorker successWorker = TestWorkerBuilder.from(context, DriveBackupWorker.class).build();
		assertEquals(ListenableWorker.Result.success(), successWorker.doWork());
		assertNotNull(uploadedPayload.get());
		assertEquals("Backed up to Google Drive", BackupPreferences.getLastBackupStatus(context));

		DriveBackupWorker.setDependenciesForTesting(
				new DriveBackupClient() {
					@Override
					public RemoteBackupInfo uploadBackup(String accessToken, String encryptedPayload) throws IOException {
						throw new IOException("timeout");
					}

					@Override
					public String downloadBackup(String accessToken) {
						return "";
					}

					@Override
					public RemoteBackupInfo getBackupInfo(String accessToken) {
						return null;
					}
				},
				ctx -> "valid-token"
		);
		DriveBackupWorker retryWorker = TestWorkerBuilder.from(context, DriveBackupWorker.class).build();
		assertEquals(ListenableWorker.Result.retry(), retryWorker.doWork());
	}
}
