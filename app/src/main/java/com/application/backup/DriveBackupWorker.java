package com.application.backup;

import java.io.IOException;
import java.security.GeneralSecurityException;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONException;

public class DriveBackupWorker extends Worker {

	public interface TokenProvider {
		String getAccessToken(Context context) throws IOException;
	}

	private static DriveBackupClient customDriveClient;
	private static TokenProvider customTokenProvider;

	public DriveBackupWorker(@NonNull Context context, @NonNull WorkerParameters params) {
		super(context, params);
	}

	public static void setDependenciesForTesting(DriveBackupClient driveClient, TokenProvider tokenProvider) {
		customDriveClient = driveClient;
		customTokenProvider = tokenProvider;
	}

	@NonNull
	@Override
	public Result doWork() {
		Context context = getApplicationContext();
		DriveBackupClient driveClient = customDriveClient != null ? customDriveClient : new GoogleDriveRestClient();
		TokenProvider tokenProvider = customTokenProvider != null
				? customTokenProvider
				: GoogleDriveAuthHelper::fetchAccessToken;

		try {
			String token = tokenProvider.getAccessToken(context);
			String encrypted = BackupManager.createEncryptedBackupWithStoredPassword(context);
			driveClient.uploadBackup(token, encrypted);
			long now = System.currentTimeMillis();
			BackupPreferences.recordBackupResult(context, now, "Backed up to Google Drive");
			return Result.success();
		} catch (IllegalStateException e) {
			BackupPreferences.recordBackupResult(context, BackupPreferences.getLastBackupTimeMillis(context),
					"Skipped: " + e.getMessage());
			return Result.failure();
		} catch (IOException e) {
			BackupPreferences.recordBackupResult(context, BackupPreferences.getLastBackupTimeMillis(context),
					"Sync pending: " + e.getMessage());
			return Result.retry();
		} catch (GeneralSecurityException | JSONException e) {
			BackupPreferences.recordBackupResult(context, BackupPreferences.getLastBackupTimeMillis(context),
					"Backup failed: " + e.getMessage());
			return Result.failure();
		}
	}
}
