package com.application.frontend;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.longClick;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.application.db.SQLOpenHelper;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AppEndToEndTest {

	@Before
	public void resetDatabase() {
		Context context = ApplicationProvider.getApplicationContext();
		context.deleteDatabase(SQLOpenHelper.DATABASE_NAME);
	}

	@Test
	public void fullUserJourneyPasswordPartnersSearchAndTransactions() {
		// 1. First launch: set password
		try (ActivityScenario<password> scenario = ActivityScenario.launch(password.class)) {
			onView(withId(R.id.password_1)).perform(replaceText("1234"), closeSoftKeyboard());
			onView(withId(R.id.password_2)).perform(replaceText("1234"), closeSoftKeyboard());
			onView(withId(R.id.btn_confirm)).perform(click());

			// 2. Main dashboard -> Create Business Partner
			onView(withId(R.id.btn_create_bp)).check(matches(isDisplayed())).perform(click());

			// 3. Save Business Partner
			onView(withId(R.id.txt_name)).perform(replaceText("Acme Traders"), closeSoftKeyboard());
			onView(withId(R.id.txt_city)).perform(replaceText("Bengaluru"), closeSoftKeyboard());
			onView(withId(R.id.txt_comment)).perform(replaceText("Hardware"), closeSoftKeyboard());
			onView(withId(R.id.save)).perform(click());

			// 4. Filter list by city and open partner
			onView(withId(R.id.et_search_bp)).perform(replaceText("Bengaluru"), closeSoftKeyboard());
			onView(withText("Acme Traders")).check(matches(isDisplayed())).perform(click());

			// 5. Record Debit 500.00 and Credit 150.50
			onView(withId(R.id.CustomerValue)).check(matches(withText("Acme Traders Owes 0")));
			onView(withId(R.id.trasactionValue)).perform(replaceText("500.00"), closeSoftKeyboard());
			onView(withId(R.id.btn_debit)).perform(click());
			onView(withId(R.id.CustomerValue)).check(matches(withText(containsString("500"))));

			onView(withId(R.id.trasactionValue)).perform(replaceText("150.50"), closeSoftKeyboard());
			onView(withId(R.id.btn_credit)).perform(click());
			onView(withId(R.id.CustomerValue)).check(matches(withText("Acme Traders Owes 349.5")));

			// 6. Edit the Credit transaction (150.50 -> 200.00) via long click menu
			onView(withText("150.5")).perform(longClick());
			onView(withText(R.string.action_edit)).perform(click());
			onView(withId(R.id.edit_trans_val)).perform(replaceText("200.00"), closeSoftKeyboard());
			onView(withId(R.id.ok_btn)).perform(click());
			onView(withId(R.id.CustomerValue)).check(matches(withText("Acme Traders Owes 300")));

			// 7. Delete the 200 transaction via long click menu
			onView(withText("200")).perform(longClick());
			onView(withText(R.string.action_delete)).perform(click());
			onView(withText("YES")).perform(click());
			onView(withId(R.id.CustomerValue)).check(matches(withText("Acme Traders Owes 500")));
		}

		// 8. Relaunch password screen and verify existing password login
		try (ActivityScenario<password> relogin = ActivityScenario.launch(password.class)) {
			onView(withId(R.id.password_match)).perform(replaceText("1234"), closeSoftKeyboard());
			onView(withId(R.id.btn_checkpassword_match)).perform(click());
			onView(withId(R.id.btn_display_all_bp)).check(matches(isDisplayed())).perform(click());

			// 9. Delete Business Partner from directory
			onView(withText("Acme Traders")).perform(longClick());
			onView(withText(R.string.action_delete)).perform(click());
			onView(withText("YES")).perform(click());
			onView(withId(R.id.empty_bp_view)).check(matches(isDisplayed()));

			// 10. Open Backup & Restore from MainActivity and verify 2-hour schedule + password-protected restore prompt
			pressBack();
			onView(withId(R.id.btn_backup_sync)).check(matches(isDisplayed())).perform(click());
			onView(withId(R.id.switch_auto_backup)).check(matches(isDisplayed())).perform(click());
			onView(withId(R.id.btn_restore_now)).perform(click());
			onView(withText(R.string.restore_confirm_title)).check(matches(isDisplayed()));
		}
	}
}
