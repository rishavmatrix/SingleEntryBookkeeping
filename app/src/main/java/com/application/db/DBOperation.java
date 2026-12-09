package com.application.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

public class DBOperation {

	private SQLiteDatabase database;
	private SQLOpenHelper dbHelper;

	public DBOperation(Context context) {
		dbHelper = new SQLOpenHelper(context);
	}

	public void openWrite() throws SQLException {
		database = dbHelper.getWritableDatabase();
	}

	public void openRead() throws SQLException {
		database = dbHelper.getReadableDatabase();
	}

	public void close() {
		if (dbHelper != null) {
			dbHelper.close();
		}
	}

	public int executeInsert(String tableName, ContentValues values) {
		int ep_insertResult = -1;
		try {
			openWrite();
			ep_insertResult = (int) database.insert(tableName, null, values);
		} catch (Exception e) {
			return -1;
		} finally {
			close();
		}
		return ep_insertResult;
	}

	public int executeDelete(String tableName, String whereClause) {
		return executeDelete(tableName, whereClause, null);
	}

	public int executeDelete(String tableName, String whereClause, String[] whereArgs) {
		int ep_deleteResult = 0;
		try {
			openWrite();
			ep_deleteResult = database.delete(tableName, whereClause, whereArgs);
		} catch (Exception e) {
			return 0;
		} finally {
			close();
		}
		return ep_deleteResult;
	}

	public int executeUpdate(String tableName, ContentValues values, String whereClause) {
		return executeUpdate(tableName, values, whereClause, null);
	}

	public int executeUpdate(String tableName, ContentValues values, String whereClause, String[] whereArgs) {
		int ep_updateResult = 0;
		try {
			openWrite();
			ep_updateResult = database.update(tableName, values, whereClause, whereArgs);
		} catch (Exception e) {
			return 0;
		} finally {
			close();
		}
		return ep_updateResult;
	}

	public Cursor executeSelect(String ip_table, String[] ip_columns, String ip_selection,
			String[] ip_selectionArgs, String ip_groupBy, String ip_having,
			String ip_orderBy) {
		Cursor returnResult;
		try {
			openRead();
			returnResult = database.query(ip_table, ip_columns, ip_selection,
					ip_selectionArgs, ip_groupBy, ip_having, ip_orderBy);
		} catch (Exception e) {
			return null;
		}
		return returnResult;
	}

	public Cursor executeSelect(String sql, String[] args) {
		Cursor returnResult;
		try {
			openRead();
			returnResult = database.rawQuery(sql, args);
		} catch (Exception e) {
			return null;
		}
		if (returnResult != null) {
			Integer count = returnResult.getCount();
			Log.w("Return Value", count.toString());
		}
		return returnResult;
	}
}
