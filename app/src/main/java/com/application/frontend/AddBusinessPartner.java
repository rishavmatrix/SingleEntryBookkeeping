package com.application.frontend;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.application.backend.BusinessPartner;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputLayout;

public class AddBusinessPartner extends AppCompatActivity implements OnClickListener {

	Button btn_save_business_partner;
	EditText et_name, et_city, et_comment;
	TextInputLayout til_name, til_city;
	Bundle extras;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.addbusinesspartner);

		MaterialToolbar toolbar = findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setNavigationOnClickListener(v -> finish());
		UiInsetsHelper.setupEdgeToEdge(this, findViewById(R.id.add_bp_root), toolbar);

		connect_UI_backend();
		extras = getIntent().getExtras();
		if (extras != null && extras.getBoolean("Edit", false)) {
			toolbar.setTitle(R.string.edit_business_partner);
			btn_save_business_partner.setText(R.string.update_partner);
			BusinessPartner bp = new BusinessPartner(
					extras.getInt(BusinessPartner.field_bpnumber),
					extras.getString(BusinessPartner.field_name),
					extras.getString(BusinessPartner.field_city),
					extras.getString(BusinessPartner.field_comment)
			);
			et_name.setText(bp.getName());
			et_city.setText(bp.getCity());
			et_comment.setText(bp.getComment());
		}
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		return true;
	}

	@Override
	public void onClick(View v) {
		if (v == btn_save_business_partner) {
			String name = et_name.getText() != null ? et_name.getText().toString().trim() : "";
			String city = et_city.getText() != null ? et_city.getText().toString().trim() : "";
			til_name.setError(null);
			til_city.setError(null);

			if (name.isEmpty()) {
				til_name.setError("Please enter name");
				Toast.makeText(this, "Please enter name", Toast.LENGTH_SHORT).show();
			} else if (city.isEmpty()) {
				til_city.setError("Please enter city");
				Toast.makeText(this, "Please enter city", Toast.LENGTH_SHORT).show();
			} else {
				saveData();
			}
		}
	}

	void connect_UI_backend() {
		btn_save_business_partner = findViewById(R.id.save);
		btn_save_business_partner.setOnClickListener(this);
		et_name = findViewById(R.id.txt_name);
		et_city = findViewById(R.id.txt_city);
		et_comment = findViewById(R.id.txt_comment);
		til_name = findViewById(R.id.til_name);
		til_city = findViewById(R.id.til_city);
	}

	void saveData() {
		BusinessPartner newBP = new BusinessPartner(this);
		String name = et_name.getText() != null ? et_name.getText().toString() : "";
		String city = et_city.getText() != null ? et_city.getText().toString() : "";
		String comment = et_comment.getText() != null ? et_comment.getText().toString() : "";

		if (extras != null && extras.getBoolean("Edit", false)) {
			newBP.updateBusinessPartner(name, city, comment, extras.getInt(BusinessPartner.field_bpnumber));
		} else {
			newBP.createBusinessPartner(name, city, comment);
		}
		Intent intent = new Intent(this, ViewBusinessPartner.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
		startActivity(intent);
		finish();
	}
}
