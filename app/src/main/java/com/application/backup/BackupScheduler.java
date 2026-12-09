package com.application.backup;

import java.util.concurrent.TimeUnit;

import android.content.Context;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

public final class BackupScheduler {

	public static final String PERIODIC_BACKUP_WORK_NAME = "seb_google_drive_periodic_backup";
	public static final String IMMEDIATE_BACKUP_WORK_NAME = "seb_google_drive_immediate_backup";
	public static final long BACKUP_INTERVAL_HOURS = 2L;

	private BackupScheduler() {
	}

	public static PeriodicWorkRequest buildPeriodicBackupRequest() {
		Constraints constraints = new Constraints.Builder()
				.setRequiredNetworkType(NetworkType.CONNECTED)
				.build();

		return new PeriodicWorkRequest.Builder(
				DriveBackupWorker.class,
				BACKUP_INTERVAL_HOURS,
				TimeUnit.HOURS
		)
				.setConstraints(constraints)
				.addTag(PERIODIC_BACKUP_WORK_NAME)
				.build();
	}

	public static void schedulePeriodicBackup(Context context) {
		BackupPreferences.setAutoBackupEnabled(context, true);
		PeriodicWorkRequest request = buildPeriodicBackupRequest();
		WorkManager.getInstance(context.getApplicationContext()).enqueueUniquePeriodicWork(
				PERIODIC_BACKUP_WORK_NAME,
				ExistingPeriodicWorkPolicy.UPDATE,
				request
		);
	}

	public static void cancelPeriodicBackup(Context context) {
		BackupPreferences.setAutoBackupEnabled(context, false);
		WorkManager.getInstance(context.getApplicationContext()).cancelUniqueWork(PERIODIC_BACKUP_WORK_NAME);
	}

	public static void triggerImmediateBackup(Context context) {
		Constraints constraints = new Constraints.Builder()
				.setRequiredNetworkType(NetworkType.CONNECTED)
				.build();
		OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(DriveBackupWorker.class)
				.setConstraints(constraints)
				.addTag(IMMEDIATE_BACKUP_WORK_NAME)
				.build();
		WorkManager.getInstance(context.getApplicationContext()).enqueue(request);
	}
}
