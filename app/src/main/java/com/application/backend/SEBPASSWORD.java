package com.application.backend;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.application.db.DBOperation;
import com.application.db.SQLOpenHelper;

public class SEBPASSWORD {
	public static final String field_password = "PASSWORD";
	private final DBOperation dbOperation;

	public SEBPASSWORD(Context context) {
		dbOperation = new DBOperation(context);
	}

	// Set password for the first time
	public int setPassword(String password) {
		if (password == null || password.isEmpty()) {
			return -1;
		}
		ContentValues values = new ContentValues();
		values.put(field_password, password);
		return dbOperation.executeInsert(SQLOpenHelper.SEBPASS, values);
	}

	// Validate whether the password is correct
	public int validatePassword(String password) {
		if (password == null) {
			return -1;
		}
		String sqlStatement = "SELECT * FROM " + SQLOpenHelper.SEBPASS;
		Cursor cursor = dbOperation.executeSelect(sqlStatement, null);
		if (cursor == null) {
			dbOperation.close();
			return -1;
		}
		try {
			int passwordColumnIndex = cursor.getColumnIndex(field_password);
			if (passwordColumnIndex >= 0 && cursor.moveToFirst()) {
				String dbPassword = cursor.getString(passwordColumnIndex);
				if (dbPassword == null) {
					return -1;
				}
				return dbPassword.compareTo(password);
			}
			return -1;
		} finally {
			cursor.close();
			dbOperation.close();
		}
	}

	// Does DB have password
	public boolean hasPassword() {
		return getStoredPassword() != null;
	}

	// Returns stored password or null if none is set
	public String getStoredPassword() {
		String sqlStatement = "SELECT * FROM " + SQLOpenHelper.SEBPASS;
		Cursor cursor = dbOperation.executeSelect(sqlStatement, null);
		if (cursor == null) {
			dbOperation.close();
			return null;
		}
		try {
			int passwordColumnIndex = cursor.getColumnIndex(field_password);
			if (passwordColumnIndex >= 0 && cursor.moveToFirst()) {
				return cursor.getString(passwordColumnIndex);
			}
			return null;
		} finally {
			cursor.close();
			dbOperation.close();
		}
	}
}
