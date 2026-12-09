package com.application.backend;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class BusinessPartnerTest {

	private Context context;
	private BusinessPartner dao;

	@Before
	public void setUp() {
		context = ApplicationProvider.getApplicationContext();
		dao = new BusinessPartner(context);
	}

	@Test
	public void gettersSettersAndToStringWork() {
		BusinessPartner bp = new BusinessPartner(7);
		assertEquals(7, bp.getBpnumber());
		bp.setBpnumber(42);
		bp.setName("Zenith");
		bp.setCity("Delhi");
		bp.setComment("VIP");
		assertEquals(42, bp.getBpnumber());
		assertEquals("Zenith", bp.getName());
		assertEquals("Delhi", bp.getCity());
		assertEquals("VIP", bp.getComment());
		assertEquals("Zenith (Delhi)", bp.toString());

		bp.setCity("   ");
		assertEquals("Zenith", bp.toString());
		bp.setName(null);
		assertEquals("", bp.toString());

		assertEquals(0, bp.editBusinessPartner(42));
		assertEquals(0, BusinessPartner.carryForward());
		assertEquals(BigDecimal.ZERO, bp.getFinalValue());
	}

	@Test
	public void crudAndSortingWorkProperly() {
		assertTrue(BusinessPartner.getAllBusinessPartners(null).isEmpty());
		assertTrue(BusinessPartner.getAllBusinessPartners(context).isEmpty());

		assertEquals(-1, dao.createBusinessPartner("", "City", "Note"));
		assertEquals(-1, dao.createBusinessPartner(null, "City", "Note"));
		assertEquals(-1, new BusinessPartner(1).createBusinessPartner("Test", "City", ""));

		int idZ = dao.createBusinessPartner("  Zeta Traders  ", " Bengaluru ", " Supplier ");
		int idA = dao.createBusinessPartner("alpha Mart", "Chennai", "");
		assertTrue(idZ > 0);
		assertTrue(idA > 0);

		ArrayList<BusinessPartner> all = BusinessPartner.getAllBusinessPartners(context);
		assertEquals(2, all.size());
		// Sorted case-insensitively: alpha Mart then Zeta Traders
		assertEquals("alpha Mart", all.get(0).getName());
		assertEquals("Zeta Traders", all.get(1).getName());
		assertEquals("Bengaluru", all.get(1).getCity());
		assertEquals("Supplier", all.get(1).getComment());

		int updated = dao.updateBusinessPartner("Alpha Updated", "Hyderabad", "Retail", all.get(0).getBpnumber());
		assertEquals(1, updated);
		assertEquals(0, dao.updateBusinessPartner("", "Hyderabad", "Retail", all.get(0).getBpnumber()));

		all = BusinessPartner.getAllBusinessPartners(context);
		assertEquals("Alpha Updated", all.get(0).getName());
		assertEquals("Hyderabad", all.get(0).getCity());

		// Deleting partner with 0 transactions should still return 1
		assertEquals(1, dao.deleteBusinessPartner(all.get(0).getBpnumber(), context));
		assertEquals(1, BusinessPartner.getAllBusinessPartners(context).size());
		assertEquals(0, dao.deleteBusinessPartner(all.get(0).getBpnumber(), null));
	}

	@Test
	public void debitCreditAndCascadeDeleteWork() {
		int bpId = dao.createBusinessPartner("Ledger Co", "Jaipur", "Account");
		BusinessPartner partner = new BusinessPartner(bpId, "Ledger Co", "Jaipur", "Account");

		Timestamp t1 = Timestamp.valueOf("2026-12-01 10:00:00");
		Timestamp t2 = Timestamp.valueOf("2026-12-02 12:00:00");
		assertTrue(partner.enterDebit(new BigDecimal("150.75"), "Invoice 1", context, t1) > 0);
		assertTrue(partner.enterCredit(new BigDecimal("50.25"), "Payment 1", context, t2) > 0);
		assertEquals(-1, partner.enterDebit(null, "bad", context, t1));
		assertEquals(-1, partner.enterCredit(new BigDecimal("10"), "bad", null, t1));

		List<Transaction> txs = partner.getAllTransaction(context);
		assertEquals(2, txs.size());
		assertEquals(new BigDecimal("100.50"), partner.getFinalValue(context));

		// Pure balance helper edge cases
		assertEquals(BigDecimal.ZERO, BusinessPartner.calculateBalance(null));
		Transaction nullAmountTx = new Transaction();
		assertEquals(
				new BigDecimal("10.00"),
				BusinessPartner.calculateBalance(Arrays.asList(
						null,
						nullAmountTx,
						new Transaction(1, TransactionType.DEBIT, new BigDecimal("10.00"), "2026-01-01", null, null, 1)
				))
		);

		// Cascade delete removes both partner and its transactions
		assertEquals(1, dao.deleteBusinessPartner(bpId, context));
		assertTrue(partner.getAllTransaction(context).isEmpty());
	}
}
