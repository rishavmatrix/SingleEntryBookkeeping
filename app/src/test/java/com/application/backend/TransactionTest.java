package com.application.backend;

import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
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
public class TransactionTest {

	private Context context;
	private int bpId;

	@Before
	public void setUp() {
		context = ApplicationProvider.getApplicationContext();
		BusinessPartner bp = new BusinessPartner(context);
		bpId = bp.createBusinessPartner("Tx Partner", "Kochi", "Notes");
	}

	@Test
	public void transactionGettersSettersAndEnumValues() {
		assertEquals(1, TransactionType.DEBIT.getValue());
		assertEquals(2, TransactionType.CREDIT.getValue());

		Timestamp now = Timestamp.valueOf("2026-12-05 09:30:00");
		Transaction tx = new Transaction(bpId, context);
		tx.settNumber(12);
		tx.setBpNumber(bpId);
		tx.setTtype(TransactionType.CREDIT);
		tx.setAmount(new BigDecimal("99.99"));
		tx.setTtimestamp(now);
		tx.setTimestampString("2026-12-05 09:30:00");
		tx.setComment("Test comment");

		assertEquals(12, tx.gettNumber());
		assertEquals(bpId, tx.getBpNumber());
		assertEquals(TransactionType.CREDIT, tx.getTtype());
		assertEquals(new BigDecimal("99.99"), tx.getAmount());
		assertEquals(now, tx.getTtimestamp());
		assertEquals("2026-12-05 09:30:00", tx.getTimestampString());
		assertEquals("Test comment", tx.getComment());
	}

	@Test
	public void createEditDeleteAndReturnPreserveDecimalPrecision() {
		assertTrue(Transaction.returnBPTransaction(bpId, null).isEmpty());
		assertTrue(Transaction.returnBPTransaction(bpId, context).isEmpty());

		// Guard checks on invalid createTransaction
		assertEquals(-1, new Transaction().createTransaction());

		Timestamp t1 = Timestamp.valueOf("2026-12-01 08:00:00");
		Timestamp t2 = Timestamp.valueOf("2026-12-03 08:00:00");

		Transaction debit = new Transaction(
				bpId, TransactionType.DEBIT, new BigDecimal("12345.67"), t1, "First", context, 0);
		Transaction credit = new Transaction(
				bpId, TransactionType.CREDIT, new BigDecimal("2345.12"), t2, "Second", context, 0);
		assertTrue(debit.createTransaction() > 0);
		assertTrue(credit.createTransaction() > 0);

		List<Transaction> list = Transaction.returnBPTransaction(bpId, context);
		assertEquals(2, list.size());
		// Ordered DESC by timestamp: credit (Dec 3) first, debit (Dec 1) second
		assertEquals(TransactionType.CREDIT, list.get(0).getTtype());
		assertEquals(new BigDecimal("2345.12"), list.get(0).getAmount());
		assertEquals("Second", list.get(0).getComment());

		assertEquals(TransactionType.DEBIT, list.get(1).getTtype());
		assertEquals(new BigDecimal("12345.67"), list.get(1).getAmount());
		assertEquals("First", list.get(1).getComment());

		// Edit transaction amount
		Transaction toEdit = list.get(1);
		assertEquals(0, toEdit.editBPTransaction(bpId, toEdit.gettNumber(), "", context));
		assertEquals(0, toEdit.editBPTransaction(bpId, toEdit.gettNumber(), "not-a-number", context));
		assertEquals(0, toEdit.editBPTransaction(bpId, toEdit.gettNumber(), "500.00", null));
		assertEquals(1, toEdit.editBPTransaction(bpId, toEdit.gettNumber(), "500.25", context));

		list = Transaction.returnBPTransaction(bpId, context);
		assertEquals(new BigDecimal("500.25"), list.get(1).getAmount());

		// Delete single transaction
		assertEquals(0, toEdit.deleteBPTransaction(bpId, toEdit.gettNumber(), null));
		assertEquals(1, toEdit.deleteBPTransaction(bpId, toEdit.gettNumber(), context));

		list = Transaction.returnBPTransaction(bpId, context);
		assertEquals(1, list.size());
		assertEquals(TransactionType.CREDIT, list.get(0).getTtype());
	}
}
