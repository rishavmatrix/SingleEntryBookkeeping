package com.application.frontend;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.application.backup.BackupManager;
import com.application.backup.BackupPreferences;
import com.application.backup.BackupScheduler;
import com.application.backup.DriveBackupClient;
import com.application.backup.DriveBackupWorker;
import com.application.backup.GoogleDriveAuthHelper;
import com.application.backup.GoogleDriveRestClient;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

public class BackupSyncActivity extends AppCompatActivity {

	private static DriveBackupClient customDriveClient;
	private static DriveBackupWorker.TokenProvider customTokenProvider;

	private TextView tvAccountStatus;
	private TextView tvLastBackupStatus;
	private Button btnConnectDrive;
	private Button btnBackupNow;
	private Button btnRestoreNow;
	private MaterialSwitch switchAutoBackup;
	private final ExecutorService executor = Executors.newSingleThreadExecutor();

	private final ActivityResultLauncher<Intent> signInLauncher =
			registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
				if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
					Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
					try {
						GoogleSignInAccount account = task.getResult(ApiException.class);
						String email = account != null ? account.getEmail() : "";
						BackupPreferences.setConnectedAccountEmail(this, email);
						BackupScheduler.schedulePeriodicBackup(this);
						refreshStatusUI();
						Toast.makeText(this, "Connected to Google Drive (" + email + ")", Toast.LENGTH_SHORT).show();
					} catch (ApiException e) {
						Toast.makeText(
								this,
								"Google Sign-In failed (code " + e.getStatusCode() + "). Ensure Drive OAuth client is configured.",
								Toast.LENGTH_LONG
						).show();
					}
				}
			});

	public static void setDependenciesForTesting(DriveBackupClient driveClient,
			DriveBackupWorker.TokenProvider tokenProvider) {
		customDriveClient = driveClient;
		customTokenProvider = tokenProvider;
	}

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_backup_sync);

		MaterialToolbar toolbar = findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setNavigationOnClickListener(v -> finish());
		UiInsetsHelper.setupEdgeToEdge(this, findViewById(R.id.backup_root), toolbar);

		tvAccountStatus = findViewById(R.id.tv_drive_account_status);
		tvLastBackupStatus = findViewById(R.id.tv_last_backup_status);
		btnConnectDrive = findViewById(R.id.btn_connect_drive);
		btnBackupNow = findViewById(R.id.btn_backup_now);
		btnRestoreNow = findViewById(R.id.btn_restore_now);
		switchAutoBackup = findViewById(R.id.switch_auto_backup);

		btnConnectDrive.setOnClickListener(v -> handleDriveConnectToggle());
		btnBackupNow.setOnClickListener(v -> performManualBackup());
		btnRestoreNow.setOnClickListener(v -> promptPasswordAndRestore());

		switchAutoBackup.setOnCheckedChangeListener((buttonView, isChecked) -> {
			if (!buttonView.isPressed()) {
				return;
			}
			if (isChecked) {
				BackupScheduler.schedulePeriodicBackup(this);
				Toast.makeText(this, "Automatic 2-hour backup enabled", Toast.LENGTH_SHORT).show();
			} else {
				BackupScheduler.cancelPeriodicBackup(this);
				Toast.makeText(this, "Automatic backup disabled", Toast.LENGTH_SHORT).show();
			}
			refreshStatusUI();
		});

		refreshStatusUI();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		executor.shutdownNow();
	}

	private void refreshStatusUI() {
		GoogleSignInAccount account = GoogleDriveAuthHelper.getSignedInAccount(this);
		String savedEmail = BackupPreferences.getConnectedAccountEmail(this);
		boolean connected = (account != null && GoogleDriveAuthHelper.hasDrivePermission(account))
				|| !savedEmail.isEmpty()
				|| customTokenProvider != null;

		if (account != null && account.getEmail() != null) {
			savedEmail = account.getEmail();
		}

		if (connected && !savedEmail.isEmpty()) {
			tvAccountStatus.setText("Connected: " + savedEmail);
			btnConnectDrive.setText(R.string.disconnect_google_drive);
		} else if (connected) {
			tvAccountStatus.setText("Connected to Google Drive");
			btnConnectDrive.setText(R.string.disconnect_google_drive);
		} else {
			tvAccountStatus.setText("Not connected to Google Drive");
			btnConnectDrive.setText(R.string.connect_google_drive);
		}

		switchAutoBackup.setChecked(BackupPreferences.isAutoBackupEnabled(this));

		long lastTime = BackupPreferences.getLastBackupTimeMillis(this);
		String lastStatus = BackupPreferences.getLastBackupStatus(this);
		if (lastTime > 0) {
			String formatted = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date(lastTime));
			tvLastBackupStatus.setText("Status: " + lastStatus + " (" + formatted + ")");
		} else {
			tvLastBackupStatus.setText("Status: " + lastStatus);
		}
	}

	private void handleDriveConnectToggle() {
		GoogleSignInAccount account = GoogleDriveAuthHelper.getSignedInAccount(this);
		if (account != null) {
			GoogleDriveAuthHelper.signOut(this).addOnCompleteListener(this, task -> {
				BackupScheduler.cancelPeriodicBackup(this);
				refreshStatusUI();
				Toast.makeText(this, "Disconnected from Google Drive", Toast.LENGTH_SHORT).show();
			});
		} else {
			signInLauncher.launch(GoogleDriveAuthHelper.getSignInIntent(this));
		}
	}

	private DriveBackupClient getDriveClient() {
		return customDriveClient != null ? customDriveClient : new GoogleDriveRestClient();
	}

	private DriveBackupWorker.TokenProvider getTokenProvider() {
		return customTokenProvider != null ? customTokenProvider : GoogleDriveAuthHelper::fetchAccessToken;
	}

	void performManualBackup() {
		btnBackupNow.setEnabled(false);
		executor.execute(() -> {
			try {
				String token = getTokenProvider().getAccessToken(this);
				String encrypted = BackupManager.createEncryptedBackupWithStoredPassword(this);
				getDriveClient().uploadBackup(token, encrypted);
				BackupPreferences.recordBackupResult(this, System.currentTimeMillis(), "Backed up to Google Drive");
				runOnUiThread(() -> {
					btnBackupNow.setEnabled(true);
					refreshStatusUI();
					Toast.makeText(this, "Backup uploaded to Google Drive", Toast.LENGTH_SHORT).show();
				});
			} catch (Exception e) {
				BackupPreferences.recordBackupResult(
						this,
						BackupPreferences.getLastBackupTimeMillis(this),
						"Backup error: " + e.getMessage()
				);
				runOnUiThread(() -> {
					btnBackupNow.setEnabled(true);
					refreshStatusUI();
					Toast.makeText(this, "Backup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
				});
			}
		});
	}

	void promptPasswordAndRestore() {
		View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_password_confirm, null);
		EditText etPassword = dialogView.findViewById(R.id.et_restore_password);

		new MaterialAlertDialogBuilder(this)
				.setTitle(R.string.restore_confirm_title)
				.setView(dialogView)
				.setPositiveButton("Restore", (dialog, which) -> {
					String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
					if (password.isEmpty()) {
						Toast.makeText(this, "Password is required to restore backup", Toast.LENGTH_SHORT).show();
						return;
					}
					executePasswordProtectedRestore(password);
				})
				.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel())
				.show();
	}

	void executePasswordProtectedRestore(final String password) {
		btnRestoreNow.setEnabled(false);
		executor.execute(() -> {
			try {
				String token = getTokenProvider().getAccessToken(this);
				String encrypted = getDriveClient().downloadBackup(token);
				BackupManager.RestoreResult result =
						BackupManager.restoreFromEncryptedBackup(this, encrypted, password);
				BackupPreferences.recordBackupResult(
						this,
						result.restoredAtMillis,
						"Restored " + result.partnerCount + " partners, " + result.transactionCount + " transactions"
				);
				runOnUiThread(() -> {
					btnRestoreNow.setEnabled(true);
					refreshStatusUI();
					Toast.makeText(
							this,
							"Restored " + result.partnerCount + " partners and " + result.transactionCount + " transactions",
							Toast.LENGTH_LONG
					).show();
				});
			} catch (Exception e) {
				runOnUiThread(() -> {
					btnRestoreNow.setEnabled(true);
					Toast.makeText(this, "Restore failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
				});
			}
		});
	}
}
