package com.application.backup;

import java.io.IOException;

import android.accounts.Account;
import android.content.Context;
import android.content.Intent;

import com.google.android.gms.auth.GoogleAuthException;
import com.google.android.gms.auth.GoogleAuthUtil;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.tasks.Task;

public final class GoogleDriveAuthHelper {

	public static final String DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata";
	private static final String OAUTH_SCOPE = "oauth2:" + DRIVE_APPDATA_SCOPE;

	private GoogleDriveAuthHelper() {
	}

	public static GoogleSignInClient getSignInClient(Context context) {
		GoogleSignInOptions options = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
				.requestEmail()
				.requestScopes(new Scope(DRIVE_APPDATA_SCOPE))
				.build();
		return GoogleSignIn.getClient(context, options);
	}

	public static Intent getSignInIntent(Context context) {
		return getSignInClient(context).getSignInIntent();
	}

	public static GoogleSignInAccount getSignedInAccount(Context context) {
		return GoogleSignIn.getLastSignedInAccount(context);
	}

	public static boolean hasDrivePermission(GoogleSignInAccount account) {
		return account != null && GoogleSignIn.hasPermissions(account, new Scope(DRIVE_APPDATA_SCOPE));
	}

	public static String fetchAccessToken(Context context) throws IOException {
		GoogleSignInAccount account = getSignedInAccount(context);
		if (account == null || account.getAccount() == null) {
			throw new IOException("Google account is not signed in");
		}
		Account androidAccount = account.getAccount();
		try {
			return GoogleAuthUtil.getToken(context.getApplicationContext(), androidAccount, OAUTH_SCOPE);
		} catch (GoogleAuthException e) {
			throw new IOException("Google Drive authorization failed: " + e.getMessage(), e);
		}
	}

	public static Task<Void> signOut(Context context) {
		BackupPreferences.setConnectedAccountEmail(context, "");
		return getSignInClient(context).signOut();
	}
}
