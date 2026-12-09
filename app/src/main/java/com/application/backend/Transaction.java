package com.application.backend;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.util.Log;

import com.application.db.DBOperation;
import com.application.db.SQLOpenHelper;

public class Transaction {

	int tNumber;
	int bpNumber;
	TransactionType ttype;
	public BigDecimal amount;
	Timestamp ttimestamp;
	String comment;
	private DBOperation dbOperation;
	String timestampString;

	public static final String field_Transaction = "TNUMBER";
	public static final String field_BPNUMBER = "BPNUMBER";
	public static final String field_type = "TTYPE";
	public static final String field_amount = "AMOUNT";
	public static final String field_timestamp = "TTIMESTAMP";
	public static final String field_comment = "COMMENT";

	public Transaction() {
	}

	// Initialize transaction with Timestamp
	public Transaction(int ip_bpNumber, TransactionType ip_type, BigDecimal ip_value, Timestamp ip_timestamp,
			String ip_comment, Context ip_context, int ip_tnumber) {
		bpNumber = ip_bpNumber;
		ttype = ip_type;
		amount = ip_value;
		ttimestamp = ip_timestamp;
		if (ip_timestamp != null) {
			timestampString = ip_timestamp.toString();
		}
		comment = ip_comment;
		tNumber = ip_tnumber;
		if (ip_context != null) {
			dbOperation = new DBOperation(ip_context);
		}
	}

	// Initialize with Timestamp as String
	public Transaction(int ip_bpNumber, TransactionType ip_type, BigDecimal ip_value, String ip_timestamp,
			String ip_comment, Context ip_context, int ip_tnumber) {
		bpNumber = ip_bpNumber;
		ttype = ip_type;
		amount = ip_value;
		timestampString = ip_timestamp;
		comment = ip_comment;
		tNumber = ip_tnumber;
		if (ip_context != null) {
			dbOperation = new DBOperation(ip_context);
		}
	}

	public Transaction(int ip_bpNumber, Context ip_context) {
		bpNumber = ip_bpNumber;
		if (ip_context != null) {
			dbOperation = new DBOperation(ip_context);
		}
	}

	public String getTimestampString() {
		return timestampString;
	}

	public void setTimestampString(String timestampString) {
		this.timestampString = timestampString;
	}

	// Insert into DB
	public int createTransaction() {
		if (dbOperation == null || ttype == null || amount == null || ttimestamp == null) {
			return -1;
		}
		ContentValues values = new ContentValues();
		values.put(field_BPNUMBER, bpNumber);
		values.put(field_type, ttype.getValue());
		values.put(field_amount, amount.toPlainString());
		values.put(field_timestamp, ttimestamp.toString());
		values.put(field_comment, comment);
		return dbOperation.executeInsert(SQLOpenHelper.TRANSACTION, values);
	}

	// Delete transaction
	public int deleteBPTransaction(int BPnumber, int ip_tnumber, Context ip_context) {
		if (ip_context == null) {
			return 0;
		}
		DBOperation op = new DBOperation(ip_context);
		String where = field_BPNUMBER + " = ? AND " + field_Transaction + " = ?";
		String[] whereArgs = new String[] { String.valueOf(BPnumber), String.valueOf(ip_tnumber) };
		return op.executeDelete(SQLOpenHelper.TRANSACTION, where, whereArgs);
	}

	// Update transaction amount
	public int editBPTransaction(int BPnumber, int ip_tnumber, String newAmount, Context ip_context) {
		if (ip_context == null || newAmount == null || newAmount.trim().isEmpty()) {
			return 0;
		}
		BigDecimal parsedAmount;
		try {
			parsedAmount = new BigDecimal(newAmount.trim());
		} catch (NumberFormatException e) {
			return 0;
		}
		DBOperation op = new DBOperation(ip_context);
		String where = field_BPNUMBER + " = ? AND " + field_Transaction + " = ?";
		String[] whereArgs = new String[] { String.valueOf(BPnumber), String.valueOf(ip_tnumber) };
		ContentValues values = new ContentValues();
		values.put(field_amount, parsedAmount.toPlainString());
		return op.executeUpdate(SQLOpenHelper.TRANSACTION, values, where, whereArgs);
	}

	// Return all transactions of a BP
	public static List<Transaction> returnBPTransaction(int ip_BPnumber, Context ip_context) {
		ArrayList<Transaction> list = new ArrayList<Transaction>();
		if (ip_context == null) {
			return list;
		}
		String sqlStatement = "SELECT * FROM " + SQLOpenHelper.TRANSACTION
				+ " WHERE " + field_BPNUMBER + " = ?"
				+ " ORDER BY " + field_timestamp + " DESC, " + field_Transaction + " DESC";
		String[] args = { String.valueOf(ip_BPnumber) };

		DBOperation dbOperation = new DBOperation(ip_context);
		Cursor cursor = dbOperation.executeSelect(sqlStatement, args);
		if (cursor == null) {
			dbOperation.close();
			return list;
		}
		try {
			Log.w("Business Partner", "" + cursor.getCount());
			int colAmount = cursor.getColumnIndex(field_amount);
			int colType = cursor.getColumnIndex(field_type);
			int colTNumber = cursor.getColumnIndex(field_Transaction);
			int colTimestamp = cursor.getColumnIndex(field_timestamp);
			int colComment = cursor.getColumnIndex(field_comment);

			if (cursor.moveToFirst()) {
				do {
					int tnum = colTNumber >= 0 ? cursor.getInt(colTNumber) : 0;
					String ts = colTimestamp >= 0 ? cursor.getString(colTimestamp) : "";
					BigDecimal parsedAmount = readAmount(cursor, colAmount);
					int typeVal = colType >= 0 ? cursor.getInt(colType) : TransactionType.DEBIT.getValue();
					TransactionType type = (typeVal == TransactionType.DEBIT.getValue())
							? TransactionType.DEBIT
							: TransactionType.CREDIT;
					String txComment = colComment >= 0 ? cursor.getString(colComment) : null;
					list.add(new Transaction(ip_BPnumber, type, parsedAmount, ts, txComment, null, tnum));
				} while (cursor.moveToNext());
			}
		} finally {
			cursor.close();
			dbOperation.close();
		}
		return list;
	}

	private static BigDecimal readAmount(Cursor cursor, int colAmount) {
		if (colAmount < 0) {
			return BigDecimal.ZERO;
		}
		switch (cursor.getType(colAmount)) {
			case Cursor.FIELD_TYPE_INTEGER:
				return BigDecimal.valueOf(cursor.getLong(colAmount));
			case Cursor.FIELD_TYPE_FLOAT:
				return BigDecimal.valueOf(cursor.getDouble(colAmount));
			case Cursor.FIELD_TYPE_STRING:
				String raw = cursor.getString(colAmount);
				if (raw == null || raw.trim().isEmpty()) {
					return BigDecimal.ZERO;
				}
				try {
					return new BigDecimal(raw.trim());
				} catch (NumberFormatException e) {
					return BigDecimal.valueOf(cursor.getDouble(colAmount));
				}
			default:
				return BigDecimal.ZERO;
		}
	}

	public int gettNumber() {
		return tNumber;
	}

	public void settNumber(int tNumber) {
		this.tNumber = tNumber;
	}

	public int getBpNumber() {
		return bpNumber;
	}

	public void setBpNumber(int bpNumber) {
		this.bpNumber = bpNumber;
	}

	public TransactionType getTtype() {
		return ttype;
	}

	public void setTtype(TransactionType ttype) {
		this.ttype = ttype;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public Timestamp getTtimestamp() {
		return ttimestamp;
	}

	public void setTtimestamp(Timestamp ttimestamp) {
		this.ttimestamp = ttimestamp;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}
}
