package com.application.backup;

import android.content.Context;
import android.content.SharedPreferences;

public final class BackupPreferences {

	private static final String PREFS_NAME = "seb_backup_prefs";
	private static final String KEY_AUTO_BACKUP_ENABLED = "auto_backup_enabled";
	private static final String KEY_ACCOUNT_EMAIL = "google_account_email";
	private static final String KEY_LAST_BACKUP_TIME = "last_backup_time";
	private static final String KEY_LAST_STATUS = "last_backup_status";

	private BackupPreferences() {
	}

	private static SharedPreferences prefs(Context context) {
		return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
	}

	public static boolean isAutoBackupEnabled(Context context) {
		return prefs(context).getBoolean(KEY_AUTO_BACKUP_ENABLED, false);
	}

	public static void setAutoBackupEnabled(Context context, boolean enabled) {
		prefs(context).edit().putBoolean(KEY_AUTO_BACKUP_ENABLED, enabled).apply();
	}

	public static String getConnectedAccountEmail(Context context) {
		return prefs(context).getString(KEY_ACCOUNT_EMAIL, "");
	}

	public static void setConnectedAccountEmail(Context context, String email) {
		prefs(context).edit().putString(KEY_ACCOUNT_EMAIL, email == null ? "" : email).apply();
	}

	public static long getLastBackupTimeMillis(Context context) {
		return prefs(context).getLong(KEY_LAST_BACKUP_TIME, 0L);
	}

	public static String getLastBackupStatus(Context context) {
		return prefs(context).getString(KEY_LAST_STATUS, "Never backed up");
	}

	public static void recordBackupResult(Context context, long timestampMillis, String statusMessage) {
		prefs(context).edit()
				.putLong(KEY_LAST_BACKUP_TIME, timestampMillis)
				.putString(KEY_LAST_STATUS, statusMessage == null ? "" : statusMessage)
				.apply();
	}
}
