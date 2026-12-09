package com.application.db;

import static org.junit.Assert.*;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class SQLOpenHelperAndDBOperationTest {

	private Context context;
	private DBOperation dbOperation;

	@Before
	public void setUp() {
		context = ApplicationProvider.getApplicationContext();
		dbOperation = new DBOperation(context);
	}

	@Test
	public void databaseCreatesAllExpectedTables() {
		SQLOpenHelper helper = new SQLOpenHelper(context);
		SQLiteDatabase db = helper.getReadableDatabase();
		try {
			assertTableExists(db, SQLOpenHelper.BUSINESSPARTNER);
			assertTableExists(db, SQLOpenHelper.TRANSACTION);
			assertTableExists(db, SQLOpenHelper.SEBPASS);

			helper.onUpgrade(db, 1, SQLOpenHelper.DATABASE_VERSION);
			assertTableExists(db, SQLOpenHelper.BUSINESSPARTNER);
		} finally {
			db.close();
			helper.close();
		}
	}

	private void assertTableExists(SQLiteDatabase db, String tableName) {
		try (Cursor c = db.rawQuery(
				"SELECT name FROM sqlite_master WHERE type='table' AND name=?",
				new String[] { tableName })) {
			assertTrue("Expected table " + tableName, c.moveToFirst());
		}
	}

	@Test
	public void customConstructorCreatesHelper() {
		SQLOpenHelper custom = new SQLOpenHelper(context, "CUSTOM_TEST.DB", null, 1);
		SQLiteDatabase db = custom.getWritableDatabase();
		assertNotNull(db);
		db.close();
		custom.close();
	}

	@Test
	public void crudOperationsWorkAndHandleInvalidInputsGracefully() {
		ContentValues cv = new ContentValues();
		cv.put("NAME", "Alpha Corp");
		cv.put("CITY", "Pune");
		cv.put("COMMENT", "Primary");

		int insertedId = dbOperation.executeInsert(SQLOpenHelper.BUSINESSPARTNER, cv);
		assertTrue(insertedId > 0);

		ContentValues updateCv = new ContentValues();
		updateCv.put("CITY", "Mumbai");
		int updated = dbOperation.executeUpdate(
				SQLOpenHelper.BUSINESSPARTNER,
				updateCv,
				"BPNUMBER = ?",
				new String[] { String.valueOf(insertedId) }
		);
		assertEquals(1, updated);

		Cursor q = dbOperation.executeSelect(
				SQLOpenHelper.BUSINESSPARTNER,
				new String[] { "NAME", "CITY" },
				"BPNUMBER = ?",
				new String[] { String.valueOf(insertedId) },
				null,
				null,
				null
		);
		assertNotNull(q);
		assertTrue(q.moveToFirst());
		assertEquals("Alpha Corp", q.getString(0));
		assertEquals("Mumbai", q.getString(1));
		q.close();
		dbOperation.close();

		int deleted = dbOperation.executeDelete(
				SQLOpenHelper.BUSINESSPARTNER,
				"BPNUMBER = ?",
				new String[] { String.valueOf(insertedId) }
		);
		assertEquals(1, deleted);

		// Error paths
		assertEquals(-1, dbOperation.executeInsert("NON_EXISTENT_TABLE", cv));
		assertEquals(0, dbOperation.executeUpdate("NON_EXISTENT_TABLE", updateCv, "1=1"));
		assertEquals(0, dbOperation.executeDelete("NON_EXISTENT_TABLE", "1=1"));
		assertNull(dbOperation.executeSelect("SELECT * FROM NON_EXISTENT_TABLE", null));
		assertNull(dbOperation.executeSelect("NON_EXISTENT_TABLE", null, null, null, null, null, null));
	}
}
