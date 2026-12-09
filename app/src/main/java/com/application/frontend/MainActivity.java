package com.application.frontend;

import java.util.List;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.application.backend.BusinessPartner;
import com.google.android.material.appbar.MaterialToolbar;

public class MainActivity extends AppCompatActivity implements OnClickListener {

	private Button btn_create_businesspartner;
	private Button btn_display_all_bps;
	private Button btn_backup_sync;
	private TextView tv_home_summary;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_main);
		MaterialToolbar toolbar = findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		UiInsetsHelper.setupEdgeToEdge(this, findViewById(R.id.main_root), toolbar);
		connect_UI_backend();
	}

	@Override
	protected void onResume() {
		super.onResume();
		updateSummary();
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		return true;
	}

	void connect_UI_backend() {
		btn_create_businesspartner = findViewById(R.id.btn_create_bp);
		btn_create_businesspartner.setOnClickListener(this);

		btn_display_all_bps = findViewById(R.id.btn_display_all_bp);
		btn_display_all_bps.setOnClickListener(this);

		btn_backup_sync = findViewById(R.id.btn_backup_sync);
		if (btn_backup_sync != null) {
			btn_backup_sync.setOnClickListener(this);
		}

		tv_home_summary = findViewById(R.id.tv_home_summary);
	}

	private void updateSummary() {
		if (tv_home_summary == null) {
			return;
		}
		List<BusinessPartner> partners = BusinessPartner.getAllBusinessPartners(this);
		int count = partners != null ? partners.size() : 0;
		tv_home_summary.setText(count + (count == 1 ? " business partner tracked" : " business partners tracked"));
	}

	@Override
	public void onClick(View v) {
		if (v == btn_create_businesspartner) {
			Intent intent = new Intent(this, AddBusinessPartner.class);
			startActivity(intent);
		} else if (v == btn_display_all_bps) {
			Intent intent = new Intent(this, ViewBusinessPartner.class);
			startActivity(intent);
		} else if (v == btn_backup_sync) {
			Intent intent = new Intent(this, BackupSyncActivity.class);
			startActivity(intent);
		}
	}
}
