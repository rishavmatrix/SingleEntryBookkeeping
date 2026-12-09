package com.application.backend;

import static org.junit.Assert.*;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class SEBPASSWORDTest {

	private SEBPASSWORD sebPassword;

	@Before
	public void setUp() {
		Context context = ApplicationProvider.getApplicationContext();
		sebPassword = new SEBPASSWORD(context);
	}

	@Test
	public void passwordLifecycleWorksCorrectly() {
		assertFalse(sebPassword.hasPassword());
		assertEquals(-1, sebPassword.validatePassword("anything"));

		assertEquals(-1, sebPassword.setPassword(null));
		assertEquals(-1, sebPassword.setPassword(""));
		assertFalse(sebPassword.hasPassword());

		assertTrue(sebPassword.setPassword("seb123") != -1);
		assertTrue(sebPassword.hasPassword());

		assertEquals(0, sebPassword.validatePassword("seb123"));
		assertNotEquals(0, sebPassword.validatePassword("wrong"));
		assertEquals(-1, sebPassword.validatePassword(null));
	}
}
