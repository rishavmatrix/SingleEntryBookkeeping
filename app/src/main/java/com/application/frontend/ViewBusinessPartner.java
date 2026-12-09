package com.application.frontend;

import java.util.ArrayList;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.application.adapter.BPAdapter;
import com.application.backend.BusinessPartner;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ViewBusinessPartner extends AppCompatActivity
		implements OnClickListener, BPAdapter.OnPartnerActionListener {

	RecyclerView lv_bp;
	ArrayList<BusinessPartner> list;
	BPAdapter adapter;
	ImageButton btn_enablesearch;
	EditText et_search;
	View emptyView;
	FloatingActionButton fab_add_bp;

	private final ActivityResultLauncher<Intent> contactPickerLauncher =
			registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
				if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
					Uri contactData = result.getData().getData();
					if (contactData != null) {
						try (Cursor c = getContentResolver().query(contactData, null, null, null, null)) {
							if (c != null && c.moveToFirst()) {
								int nameIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
								int numIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
								String name = nameIdx >= 0 ? c.getString(nameIdx) : "";
								String number = numIdx >= 0 ? c.getString(numIdx) : "";
								Toast.makeText(this, name + " has number " + number, Toast.LENGTH_LONG).show();
							}
						} catch (Exception e) {
							Toast.makeText(this, "Unable to read contact details", Toast.LENGTH_SHORT).show();
						}
					}
				}
			});

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.viewbusinesspartner);

		MaterialToolbar toolbar = findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setNavigationOnClickListener(v -> finish());
		UiInsetsHelper.setupEdgeToEdge(this, findViewById(R.id.view_bp_root), toolbar);

		connect_UI_backend();
		viewData();
	}

	@Override
	protected void onResume() {
		super.onResume();
		viewData();
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		int id = item.getItemId();
		if (id == R.id.action_new) {
			Intent intent = new Intent(this, AddBusinessPartner.class);
			startActivity(intent);
			return true;
		} else if (id == R.id.action_mark) {
			return true;
		} else if (id == R.id.action_settings) {
			startActivity(new Intent(this, BackupSyncActivity.class));
			return true;
		} else if (id == R.id.action_contacts) {
			Intent i = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
			contactPickerLauncher.launch(i);
			return true;
		}
		return super.onOptionsItemSelected(item);
	}

	@Override
	public void onClick(View v) {
		if (v == btn_enablesearch) {
			et_search.requestFocus();
			InputMethodManager inputMgr = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
			if (inputMgr != null) {
				inputMgr.showSoftInput(et_search, InputMethodManager.SHOW_IMPLICIT);
			}
		} else if (v == fab_add_bp) {
			startActivity(new Intent(this, AddBusinessPartner.class));
		}
	}

	void connect_UI_backend() {
		lv_bp = findViewById(R.id.bpList);
		int columns = getResources().getInteger(R.integer.bp_grid_columns);
		lv_bp.setLayoutManager(new GridLayoutManager(this, Math.max(1, columns)));

		btn_enablesearch = findViewById(R.id.btn_enablesearch);
		btn_enablesearch.setOnClickListener(this);

		fab_add_bp = findViewById(R.id.fab_add_bp);
		fab_add_bp.setOnClickListener(this);

		emptyView = findViewById(R.id.empty_bp_view);
		et_search = findViewById(R.id.et_search_bp);
		et_search.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
				if (adapter != null) {
					adapter.filter(s != null ? s.toString() : "");
					updateEmptyState();
				}
			}

			@Override
			public void afterTextChanged(Editable s) {
			}
		});
	}

	void viewData() {
		list = BusinessPartner.getAllBusinessPartners(this);
		if (adapter == null) {
			adapter = new BPAdapter(this, list, this);
			lv_bp.setAdapter(adapter);
		} else {
			adapter.updateData(list);
		}
		updateEmptyState();
	}

	private void updateEmptyState() {
		boolean isEmpty = adapter == null || adapter.getItemCount() == 0;
		emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
		lv_bp.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
	}

	@Override
	public void onPartnerClick(BusinessPartner bp) {
		Intent intent = new Intent(this, BPTransaction.class);
		intent.putExtra(BusinessPartner.field_bpnumber, bp.getBpnumber());
		intent.putExtra(BusinessPartner.field_name, bp.getName());
		startActivity(intent);
	}

	@Override
	public void onPartnerEdit(BusinessPartner bp) {
		Intent intent = new Intent(this, AddBusinessPartner.class);
		intent.putExtra(BusinessPartner.field_bpnumber, bp.getBpnumber());
		intent.putExtra(BusinessPartner.field_name, bp.getName());
		intent.putExtra(BusinessPartner.field_city, bp.getCity());
		intent.putExtra(BusinessPartner.field_comment, bp.getComment());
		intent.putExtra("Edit", true);
		startActivity(intent);
	}

	@Override
	public void onPartnerDelete(final BusinessPartner bp) {
		final Context ip_context = this;
		new MaterialAlertDialogBuilder(this)
				.setTitle("Confirm Delete...")
				.setMessage("Are you sure you want delete this?")
				.setPositiveButton("YES", (dialog, which) -> {
					bp.deleteBusinessPartner(bp.getBpnumber(), ip_context);
					viewData();
				})
				.setNegativeButton("NO", (dialog, which) -> dialog.cancel())
				.show();
	}
}
