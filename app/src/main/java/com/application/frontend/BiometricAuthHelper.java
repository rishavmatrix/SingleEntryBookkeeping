package com.application.frontend;

import android.content.Context;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

public final class BiometricAuthHelper {

	public interface AuthCallback {
		void onAuthSuccess();
		void onAuthError(int errorCode, String errString);
		void onAuthFailed();
	}

	private BiometricAuthHelper() {
	}

	public static int getAllowedAuthenticators() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
			return BiometricManager.Authenticators.BIOMETRIC_STRONG
					| BiometricManager.Authenticators.BIOMETRIC_WEAK
					| BiometricManager.Authenticators.DEVICE_CREDENTIAL;
		}
		return BiometricManager.Authenticators.BIOMETRIC_WEAK
				| BiometricManager.Authenticators.DEVICE_CREDENTIAL;
	}

	public static int canAuthenticate(Context context) {
		BiometricManager manager = BiometricManager.from(context);
		return manager.canAuthenticate(getAllowedAuthenticators());
	}

	public static boolean isAvailable(Context context) {
		return canAuthenticate(context) == BiometricManager.BIOMETRIC_SUCCESS;
	}

	public static void authenticate(@NonNull FragmentActivity activity, @NonNull final AuthCallback callback) {
		BiometricPrompt.AuthenticationCallback promptCallback = new BiometricPrompt.AuthenticationCallback() {
			@Override
			public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
				super.onAuthenticationSucceeded(result);
				callback.onAuthSuccess();
			}

			@Override
			public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
				super.onAuthenticationError(errorCode, errString);
				callback.onAuthError(errorCode, errString.toString());
			}

			@Override
			public void onAuthenticationFailed() {
				super.onAuthenticationFailed();
				callback.onAuthFailed();
			}
		};

		BiometricPrompt prompt = new BiometricPrompt(
				activity,
				ContextCompat.getMainExecutor(activity),
				promptCallback
		);

		BiometricPrompt.PromptInfo.Builder builder = new BiometricPrompt.PromptInfo.Builder()
				.setTitle(activity.getString(R.string.biometric_prompt_title))
				.setSubtitle(activity.getString(R.string.biometric_prompt_subtitle));

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
			builder.setAllowedAuthenticators(getAllowedAuthenticators());
		} else {
			builder.setDeviceCredentialAllowed(true);
		}

		prompt.authenticate(builder.build());
	}
}
