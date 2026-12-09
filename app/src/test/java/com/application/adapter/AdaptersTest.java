package com.application.adapter;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import android.content.Context;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.widget.FrameLayout;

import androidx.test.core.app.ApplicationProvider;

import com.application.backend.BusinessPartner;
import com.application.backend.Transaction;
import com.application.backend.TransactionType;
import com.application.frontend.R;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowPopupMenu;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class AdaptersTest {

	private Context themedContext;

	@Before
	public void setUp() {
		Context base = ApplicationProvider.getApplicationContext();
		themedContext = new ContextThemeWrapper(base, R.style.AppTheme);
	}

	@Test
	public void bpAdapterFiltersAndBindsCorrectly() {
		BusinessPartner bp1 = new BusinessPartner(1, "Acme Corp", "Bengaluru", "Main vendor");
		BusinessPartner bp2 = new BusinessPartner(2, "Beta Store", "", "");

		AtomicReference<BusinessPartner> clicked = new AtomicReference<BusinessPartner>();
		BPAdapter adapter = new BPAdapter(
				themedContext,
				Arrays.asList(bp1, bp2),
				new BPAdapter.OnPartnerActionListener() {
					@Override
					public void onPartnerClick(BusinessPartner partner) {
						clicked.set(partner);
					}

					@Override
					public void onPartnerEdit(BusinessPartner partner) {
					}

					@Override
					public void onPartnerDelete(BusinessPartner partner) {
					}
				}
		);

		assertEquals(2, adapter.getItemCount());
		adapter.filter("bengaluru");
		assertEquals(1, adapter.getItemCount());
		assertEquals("Acme Corp", adapter.getFilteredItems().get(0).getName());

		adapter.filter("BETA");
		assertEquals(1, adapter.getItemCount());
		assertEquals("Beta Store", adapter.getFilteredItems().get(0).getName());

		adapter.filter("");
		assertEquals(2, adapter.getItemCount());

		FrameLayout parent = new FrameLayout(themedContext);
		BPAdapter.ViewHolder vh0 = adapter.onCreateViewHolder(parent, 0);
		adapter.onBindViewHolder(vh0, 0);
		assertEquals("Acme Corp", vh0.name.getText().toString());
		assertEquals(View.VISIBLE, vh0.city.getVisibility());
		assertEquals(View.VISIBLE, vh0.comment.getVisibility());

		vh0.itemView.performClick();
		assertEquals(bp1, clicked.get());

		vh0.btnMore.performClick();
		android.widget.PopupMenu popup = ShadowPopupMenu.getLatestPopupMenu();
		assertNotNull(popup);
		popup.getMenu().performIdentifierAction(1, 0);
		popup.getMenu().performIdentifierAction(2, 0);

		BPAdapter.ViewHolder vh1 = adapter.onCreateViewHolder(parent, 0);
		adapter.onBindViewHolder(vh1, 1);
		assertEquals(View.GONE, vh1.city.getVisibility());
		assertEquals(View.GONE, vh1.comment.getVisibility());

		adapter.updateData(Collections.singletonList(bp2));
		assertEquals(1, adapter.getItemCount());
	}

	@Test
	public void transactionAdapterFormatsAndBindsDebitAndCredit() {
		assertEquals("", TransactionAdapter.formatDate(null));
		assertEquals("2026-12", TransactionAdapter.formatDate("2026-12"));
		assertEquals("2026-12-09", TransactionAdapter.formatDate("2026-12-09 14:22:00"));

		Transaction t1 = new Transaction(1, TransactionType.DEBIT, new BigDecimal("250.00"), "2026-12-09 10:00:00", null, null, 1);
		Transaction t2 = new Transaction(1, TransactionType.CREDIT, new BigDecimal("100.50"), "2026-12-08 11:00:00", null, null, 2);

		List<Transaction> list = Arrays.asList(t1, t2);
		TransactionAdapter adapter = new TransactionAdapter(themedContext, list);
		assertEquals(2, adapter.getItemCount());

		FrameLayout parent = new FrameLayout(themedContext);
		TransactionAdapter.ViewHolder vhDebit = adapter.onCreateViewHolder(parent, 0);
		adapter.onBindViewHolder(vhDebit, 0);
		assertEquals("250.00", vhDebit.debit.getText().toString());
		assertEquals("2026-12-09", vhDebit.debitDate.getText().toString());
		assertEquals("", vhDebit.credit.getText().toString());

		TransactionAdapter.ViewHolder vhCredit = adapter.onCreateViewHolder(parent, 0);
		adapter.onBindViewHolder(vhCredit, 1);
		assertEquals("100.50", vhCredit.credit.getText().toString());
		assertEquals("2026-12-08", vhCredit.creditDate.getText().toString());
		assertEquals("", vhCredit.debit.getText().toString());

		adapter.updateData(Collections.emptyList());
		assertEquals(0, adapter.getItemCount());
	}
}
