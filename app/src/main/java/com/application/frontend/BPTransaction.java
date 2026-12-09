package com.application.frontend;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

import android.app.DatePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.application.adapter.TransactionAdapter;
import com.application.backend.BusinessPartner;
import com.application.backend.Transaction;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class BPTransaction extends AppCompatActivity
		implements OnClickListener, TransactionAdapter.OnTransactionActionListener {

	Button debit, credit;
	ImageButton date;
	TextView bpInformation, tvSelectedDate;
	EditText amount;
	BusinessPartner bp;
	List<Transaction> listTransaction;
	RecyclerView lv_transaction;
	TransactionAdapter adapter;
	View emptyView;
	Context context;
	DatePickerDialog datedialog = null;
	Timestamp tstamp = null;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.bptransaction);
		context = getApplicationContext();

		MaterialToolbar toolbar = findViewById(R.id.toolbar);
		setSupportActionBar(toolbar);
		toolbar.setNavigationOnClickListener(v -> finish());
		UiInsetsHelper.setupEdgeToEdge(this, findViewById(R.id.bp_tx_root), toolbar);

		connect_UI_backend();
		initialize();
		if (bp != null && bp.getName() != null) {
			toolbar.setTitle(bp.getName());
		}
		refreshList();
	}

	@Override
	public void onClick(View v) {
		String rawAmount = amount.getText() != null ? amount.getText().toString().trim() : "";
		if (rawAmount.isEmpty()) {
			Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
			return;
		}
		BigDecimal value;
		try {
			value = new BigDecimal(rawAmount);
		} catch (NumberFormatException e) {
			Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
			return;
		}
		if (value.compareTo(BigDecimal.ZERO) <= 0) {
			Toast.makeText(this, "Amount must be greater than zero", Toast.LENGTH_SHORT).show();
			return;
		}

		if (tstamp == null) {
			Calendar c = new GregorianCalendar();
			tstamp = new Timestamp(c.getTimeInMillis());
		}
		if (v == debit) {
			bp.enterDebit(value, null, this, tstamp);
			tstamp = null;
			updateSelectedDateLabel();
			refreshList();
		} else if (v == credit) {
			bp.enterCredit(value, null, this, tstamp);
			tstamp = null;
			updateSelectedDateLabel();
			refreshList();
		}
	}

	void connect_UI_backend() {
		debit = findViewById(R.id.btn_debit);
		debit.setOnClickListener(this);
		credit = findViewById(R.id.btn_credit);
		credit.setOnClickListener(this);
		date = findViewById(R.id.Date);
		date.setOnClickListener(v -> {
			Calendar c = new GregorianCalendar();
			datedialog = new DatePickerDialog(
					v.getContext(),
					new PickDate(),
					c.get(Calendar.YEAR),
					c.get(Calendar.MONTH),
					c.get(Calendar.DAY_OF_MONTH)
			);
			datedialog.show();
		});
		bpInformation = findViewById(R.id.CustomerValue);
		tvSelectedDate = findViewById(R.id.tv_selected_date);
		amount = findViewById(R.id.trasactionValue);
		lv_transaction = findViewById(R.id.transactionList);
		lv_transaction.setLayoutManager(new LinearLayoutManager(this));
		emptyView = findViewById(R.id.empty_tx_view);
		updateSelectedDateLabel();
	}

	void initialize() {
		Bundle extras = getIntent().getExtras();
		if (extras != null) {
			bp = new BusinessPartner(
					extras.getInt(BusinessPartner.field_bpnumber),
					extras.getString(BusinessPartner.field_name),
					null,
					null
			);
			Log.w("Business Partner", bp.getName() + bp.getBpnumber());
		} else {
			bp = new BusinessPartner(0, "Partner", null, null);
		}
	}

	private void updateSelectedDateLabel() {
		if (tvSelectedDate == null) {
			return;
		}
		if (tstamp == null) {
			tvSelectedDate.setText("Date: Today");
		} else {
			String formatted = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(tstamp);
			tvSelectedDate.setText("Date: " + formatted);
		}
	}

	void refreshList() {
		amount.setText("");
		listTransaction = bp.getAllTransaction(this);
		BigDecimal finalAmount = BusinessPartner.calculateBalance(listTransaction);
		String partnerName = bp.getName() != null ? bp.getName() : "Partner";
		bpInformation.setText(partnerName + " Owes " + finalAmount.toPlainString());

		if (adapter == null) {
			adapter = new TransactionAdapter(this, listTransaction, this);
			lv_transaction.setAdapter(adapter);
		} else {
			adapter.updateData(listTransaction);
		}
		boolean isEmpty = listTransaction == null || listTransaction.isEmpty();
		emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
		lv_transaction.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
	}

	@Override
	public void onEditTransaction(final Transaction trans) {
		View dialogView = LayoutInflater.from(this).inflate(R.layout.transaction_edit, null);
		final Button yes = dialogView.findViewById(R.id.ok_btn);
		final EditText new_val = dialogView.findViewById(R.id.edit_trans_val);
		new_val.setText(trans.getAmount() != null ? trans.getAmount().toPlainString() : "");

		final AlertDialog dialog = new MaterialAlertDialogBuilder(this)
				.setTitle(R.string.edit_transaction_title)
				.setView(dialogView)
				.create();

		yes.setOnClickListener(v -> {
			String updated = new_val.getText() != null ? new_val.getText().toString().trim() : "";
			try {
				BigDecimal val = new BigDecimal(updated);
				if (val.compareTo(BigDecimal.ZERO) <= 0) {
					Toast.makeText(BPTransaction.this, "Amount must be greater than zero", Toast.LENGTH_SHORT).show();
					return;
				}
			} catch (NumberFormatException e) {
				Toast.makeText(BPTransaction.this, "Invalid amount", Toast.LENGTH_SHORT).show();
				return;
			}
			trans.editBPTransaction(trans.getBpNumber(), trans.gettNumber(), updated, BPTransaction.this);
			dialog.dismiss();
			refreshList();
		});
		dialog.show();
	}

	@Override
	public void onDeleteTransaction(final Transaction trans) {
		new MaterialAlertDialogBuilder(this)
				.setTitle("Confirm Delete...")
				.setMessage("Are you sure you want delete this?")
				.setPositiveButton("YES", (dialog, which) -> {
					trans.deleteBPTransaction(trans.getBpNumber(), trans.gettNumber(), BPTransaction.this);
					refreshList();
				})
				.setNegativeButton("NO", (dialog, which) -> dialog.cancel())
				.show();
	}

	public class PickDate implements DatePickerDialog.OnDateSetListener {
		@Override
		public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
			Calendar c = new GregorianCalendar(year, monthOfYear, dayOfMonth);
			tstamp = new Timestamp(c.getTimeInMillis());
			updateSelectedDateLabel();
			if (datedialog != null && datedialog.isShowing()) {
				datedialog.dismiss();
			}
		}
	}
}
