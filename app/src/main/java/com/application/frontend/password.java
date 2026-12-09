package com.application.frontend;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.application.backend.SEBPASSWORD;
import com.google.android.material.textfield.TextInputLayout;

public class password extends AppCompatActivity implements OnClickListener {

	SEBPASSWORD obj_password;
	Button btn_confirm, btn_enter, btn_biometric;
	TextView tv_password_1, tv_password_2, tv_match_password, tv_subtitle, tv_biometric_hint;
	TextInputLayout til_password_1, til_password_2, til_password_match;
	EditText et_password_1, et_password_2, et_match_password;
	private boolean biometricPromptedOnce = false;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.password);
		UiInsetsHelper.setupEdgeToEdge(this, findViewById(R.id.password_root), null);
		connectUI();
		obj_password = new SEBPASSWORD(this);
		if (obj_password.hasPassword()) {
			matchPasswordSetVisibility();
			triggerForcedBiometricAuth();
		} else {
			newPasswordSetVisibility();
		}
	}

	private void connectUI() {
		btn_confirm = findViewById(R.id.btn_confirm);
		btn_enter = findViewById(R.id.btn_checkpassword_match);
		btn_biometric = findViewById(R.id.btn_biometric_unlock);
		tv_password_1 = findViewById(R.id.txt_password_1);
		tv_password_2 = findViewById(R.id.txt_reenter_password_2);
		tv_match_password = findViewById(R.id.txt_enterpassword_match);
		tv_subtitle = findViewById(R.id.tv_password_subtitle);
		tv_biometric_hint = findViewById(R.id.tv_biometric_hint);
		til_password_1 = findViewById(R.id.til_password_1);
		til_password_2 = findViewById(R.id.til_password_2);
		til_password_match = findViewById(R.id.til_password_match);
		et_password_1 = findViewById(R.id.password_1);
		et_password_2 = findViewById(R.id.password_2);
		et_match_password = findViewById(R.id.password_match);
		btn_confirm.setOnClickListener(this);
		btn_enter.setOnClickListener(this);
		if (btn_biometric != null) {
			btn_biometric.setOnClickListener(this);
		}
	}

	public void newPasswordSetVisibility() {
		btn_confirm.setVisibility(View.VISIBLE);
		tv_password_1.setVisibility(View.VISIBLE);
		tv_password_2.setVisibility(View.VISIBLE);
		til_password_1.setVisibility(View.VISIBLE);
		til_password_2.setVisibility(View.VISIBLE);
		et_password_1.setVisibility(View.VISIBLE);
		et_password_2.setVisibility(View.VISIBLE);

		btn_enter.setVisibility(View.GONE);
		tv_match_password.setVisibility(View.GONE);
		til_password_match.setVisibility(View.GONE);
		et_match_password.setVisibility(View.GONE);
		if (btn_biometric != null) {
			btn_biometric.setVisibility(View.GONE);
		}
		if (tv_biometric_hint != null) {
			tv_biometric_hint.setVisibility(View.GONE);
		}

		if (tv_subtitle != null) {
			tv_subtitle.setText(R.string.create_passcode_subtitle);
		}
	}

	public void matchPasswordSetVisibility() {
		btn_confirm.setVisibility(View.GONE);
		tv_password_1.setVisibility(View.GONE);
		tv_password_2.setVisibility(View.GONE);
		til_password_1.setVisibility(View.GONE);
		til_password_2.setVisibility(View.GONE);
		et_password_1.setVisibility(View.GONE);
		et_password_2.setVisibility(View.GONE);

		btn_enter.setVisibility(View.VISIBLE);
		tv_match_password.setVisibility(View.VISIBLE);
		til_password_match.setVisibility(View.VISIBLE);
		et_match_password.setVisibility(View.VISIBLE);

		if (btn_biometric != null) {
			btn_biometric.setVisibility(View.VISIBLE);
		}
		if (tv_subtitle != null) {
			tv_subtitle.setText(R.string.unlock_passcode_subtitle);
		}
	}

	void triggerForcedBiometricAuth() {
		if (BiometricAuthHelper.isAvailable(this)) {
			if (tv_biometric_hint != null) {
				tv_biometric_hint.setVisibility(View.VISIBLE);
				tv_biometric_hint.setText(R.string.biometric_prompt_subtitle);
			}
			if (!biometricPromptedOnce) {
				biometricPromptedOnce = true;
				launchBiometricPrompt();
			}
		} else if (tv_biometric_hint != null) {
			tv_biometric_hint.setVisibility(View.VISIBLE);
			tv_biometric_hint.setText(R.string.biometric_not_enrolled);
		}
	}

	void launchBiometricPrompt() {
		if (!BiometricAuthHelper.isAvailable(this)) {
			Toast.makeText(this, R.string.biometric_not_enrolled, Toast.LENGTH_SHORT).show();
			return;
		}
		BiometricAuthHelper.authenticate(this, new BiometricAuthHelper.AuthCallback() {
			@Override
			public void onAuthSuccess() {
				unlockToMain();
			}

			@Override
			public void onAuthError(int errorCode, String errString) {
				if (tv_biometric_hint != null) {
					tv_biometric_hint.setVisibility(View.VISIBLE);
					tv_biometric_hint.setText(errString);
				}
			}

			@Override
			public void onAuthFailed() {
				Toast.makeText(password.this, "Authentication not recognized. Try again or use password.",
						Toast.LENGTH_SHORT).show();
			}
		});
	}

	private void unlockToMain() {
		Intent intent = new Intent(this, MainActivity.class);
		startActivity(intent);
		finish();
	}

	@Override
	public void onClick(View v) {
		if (v == btn_confirm) {
			String p1 = et_password_1.getText() != null ? et_password_1.getText().toString() : "";
			String p2 = et_password_2.getText() != null ? et_password_2.getText().toString() : "";
			til_password_1.setError(null);
			til_password_2.setError(null);

			if (p1.isEmpty()) {
				til_password_1.setError("Enter a password");
				Toast.makeText(this, "Enter a password", Toast.LENGTH_SHORT).show();
				return;
			}
			if (!p1.equals(p2)) {
				til_password_2.setError("Passwords are not matching.");
				Toast.makeText(this, "Passwords are not matching.", Toast.LENGTH_SHORT).show();
				return;
			}
			obj_password.setPassword(p1);
			unlockToMain();
		} else if (v == btn_enter) {
			String entered = et_match_password.getText() != null ? et_match_password.getText().toString() : "";
			til_password_match.setError(null);
			if (obj_password.validatePassword(entered) == 0) {
				unlockToMain();
			} else {
				til_password_match.setError("Password incorrect");
				Toast.makeText(this, "Password incorrect. Enter Password again", Toast.LENGTH_SHORT).show();
				et_match_password.setText("");
			}
		} else if (v == btn_biometric) {
			launchBiometricPrompt();
		}
	}
}
