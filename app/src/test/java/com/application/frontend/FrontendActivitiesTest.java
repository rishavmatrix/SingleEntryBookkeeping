package com.application.frontend;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import com.application.backend.BusinessPartner;
import com.application.backend.SEBPASSWORD;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class FrontendActivitiesTest {

	@Test
	public void passwordScreenCreatesAndValidatesPassword() {
		password firstLaunch = Robolectric.buildActivity(password.class).setup().get();
		assertEquals(View.VISIBLE, firstLaunch.btn_confirm.getVisibility());
		assertEquals(View.GONE, firstLaunch.btn_enter.getVisibility());

		firstLaunch.et_password_1.setText("pass123");
		firstLaunch.et_password_2.setText("pass123");
		firstLaunch.btn_confirm.performClick();

		Intent next = shadowOf(firstLaunch).getNextStartedActivity();
		assertNotNull(next);
		assertEquals(MainActivity.class.getName(), next.getComponent().getClassName());
		assertTrue(firstLaunch.isFinishing());

		password secondLaunch = Robolectric.buildActivity(password.class).setup().get();
		assertEquals(View.GONE, secondLaunch.btn_confirm.getVisibility());
		assertEquals(View.VISIBLE, secondLaunch.btn_enter.getVisibility());

		secondLaunch.et_match_password.setText("wrong");
		secondLaunch.btn_enter.performClick();
		assertNull(shadowOf(secondLaunch).getNextStartedActivity());

		secondLaunch.et_match_password.setText("pass123");
		secondLaunch.btn_enter.performClick();
		assertNotNull(shadowOf(secondLaunch).getNextStartedActivity());
	}

	@Test
	public void mainAddViewAndTransactionActivitiesWorkEndToEnd() {
		new SEBPASSWORD(ApplicationProvider.getApplicationContext()).setPassword("1234");

		MainActivity main = Robolectric.buildActivity(MainActivity.class).setup().get();
		Button btnCreate = main.findViewById(R.id.btn_create_bp);
		btnCreate.performClick();
		assertEquals(AddBusinessPartner.class.getName(),
				shadowOf(main).getNextStartedActivity().getComponent().getClassName());

		AddBusinessPartner add = Robolectric.buildActivity(AddBusinessPartner.class).setup().get();
		((EditText) add.findViewById(R.id.txt_name)).setText("Sunrise Mart");
		((EditText) add.findViewById(R.id.txt_city)).setText("Chennai");
		((EditText) add.findViewById(R.id.txt_comment)).setText("Grocery");
		add.findViewById(R.id.save).performClick();
		assertTrue(add.isFinishing());

		ViewBusinessPartner view = Robolectric.buildActivity(ViewBusinessPartner.class).setup().get();
		assertEquals(1, view.adapter.getItemCount());

		BusinessPartner bp = view.list.get(0);
		Intent txIntent = new Intent(ApplicationProvider.getApplicationContext(), BPTransaction.class);
		txIntent.putExtra(BusinessPartner.field_bpnumber, bp.getBpnumber());
		txIntent.putExtra(BusinessPartner.field_name, bp.getName());

		BPTransaction txActivity = Robolectric.buildActivity(BPTransaction.class, txIntent).setup().get();
		TextView summary = txActivity.findViewById(R.id.CustomerValue);
		assertEquals("Sunrise Mart Owes 0", summary.getText().toString());

		((EditText) txActivity.findViewById(R.id.trasactionValue)).setText("500.00");
		txActivity.findViewById(R.id.btn_debit).performClick();
		assertEquals("Sunrise Mart Owes 500", summary.getText().toString());

		((EditText) txActivity.findViewById(R.id.trasactionValue)).setText("125.50");
		txActivity.findViewById(R.id.btn_credit).performClick();
		assertEquals("Sunrise Mart Owes 374.5", summary.getText().toString());
	}
}
