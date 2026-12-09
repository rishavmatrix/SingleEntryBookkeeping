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

public class BusinessPartner {

	// Class variables
	public int bpnumber;
	public String name, city, comment;

	// Text for database fields
	public static final String field_bpnumber = "BPNUMBER";
	public static final String field_name = "NAME";
	public static final String field_city = "CITY";
	public static final String field_comment = "COMMENT";

	private DBOperation dbOperation;

	public BusinessPartner(int partnerNumber) {
		this.bpnumber = partnerNumber;
	}

	public BusinessPartner(int iv_bpnumber, String iv_name, String iv_city, String iv_comment) {
		bpnumber = iv_bpnumber;
		name = iv_name;
		city = iv_city;
		comment = iv_comment;
	}

	public BusinessPartner(Context context) {
		dbOperation = new DBOperation(context);
	}

	// Enter the value as debit for the business partner
	public int enterDebit(BigDecimal valueDebit, String ip_comment, Context ip_context, Timestamp timestamp) {
		if (valueDebit == null || timestamp == null || ip_context == null) {
			return -1;
		}
		Transaction transaction = new Transaction(
				this.bpnumber,
				TransactionType.DEBIT,
				valueDebit,
				timestamp,
				ip_comment,
				ip_context,
				0
		);
		Log.w("Timestamp", timestamp.toString());
		return transaction.createTransaction();
	}

	// Enter the value as credit for the business partner
	public int enterCredit(BigDecimal valueCredit, String ip_comment, Context ip_context, Timestamp timestamp) {
		if (valueCredit == null || timestamp == null || ip_context == null) {
			return -1;
		}
		Transaction transaction = new Transaction(
				this.bpnumber,
				TransactionType.CREDIT,
				valueCredit,
				timestamp,
				ip_comment,
				ip_context,
				0
		);
		Log.w("Timestamp", timestamp.toString());
		return transaction.createTransaction();
	}

	// Returns list of all the business partners ordered by name
	public static ArrayList<BusinessPartner> getAllBusinessPartners(Context ip_context) {
		if (ip_context == null) {
			return new ArrayList<BusinessPartner>();
		}
		String sqlStatement = "SELECT * FROM " + SQLOpenHelper.BUSINESSPARTNER
				+ " ORDER BY " + field_name + " COLLATE NOCASE ASC";

		DBOperation dbOperation = new DBOperation(ip_context);
		Cursor cursor = dbOperation.executeSelect(sqlStatement, null);
		ArrayList<BusinessPartner> list = new ArrayList<BusinessPartner>();
		if (cursor == null) {
			dbOperation.close();
			return list;
		}
		try {
			int colBpNumber = cursor.getColumnIndex(field_bpnumber);
			int colName = cursor.getColumnIndex(field_name);
			int colCity = cursor.getColumnIndex(field_city);
			int colComment = cursor.getColumnIndex(field_comment);

			if (cursor.moveToFirst()) {
				do {
					int bpNum = colBpNumber >= 0 ? cursor.getInt(colBpNumber) : 0;
					String bpName = colName >= 0 ? cursor.getString(colName) : "";
					String bpCity = colCity >= 0 ? cursor.getString(colCity) : "";
					String bpComment = colComment >= 0 ? cursor.getString(colComment) : "";
					list.add(new BusinessPartner(bpNum, bpName, bpCity, bpComment));
				} while (cursor.moveToNext());
			}
		} finally {
			cursor.close();
			dbOperation.close();
		}
		return list;
	}

	// Return all transactions of this business partner
	public List<Transaction> getAllTransaction(Context ip_context) {
		Log.w("getalltrans", this.bpnumber + " ");
		return Transaction.returnBPTransaction(this.bpnumber, ip_context);
	}

	public BigDecimal getFinalValue() {
		return BigDecimal.ZERO;
	}

	public BigDecimal getFinalValue(Context ip_context) {
		return calculateBalance(getAllTransaction(ip_context));
	}

	public static BigDecimal calculateBalance(List<Transaction> transactions) {
		BigDecimal finalValue = BigDecimal.ZERO;
		if (transactions == null) {
			return finalValue;
		}
		for (Transaction tx : transactions) {
			if (tx == null || tx.getAmount() == null) {
				continue;
			}
			if (tx.getTtype() == TransactionType.DEBIT) {
				finalValue = finalValue.add(tx.getAmount());
			} else if (tx.getTtype() == TransactionType.CREDIT) {
				finalValue = finalValue.subtract(tx.getAmount());
			}
		}
		return finalValue;
	}

	// Create a new business partner
	public int createBusinessPartner(String ip_name, String ip_city, String ip_comment) {
		if (dbOperation == null || ip_name == null || ip_name.trim().isEmpty()) {
			return -1;
		}
		ContentValues values = new ContentValues();
		values.put(field_name, ip_name.trim());
		values.put(field_city, ip_city == null ? "" : ip_city.trim());
		values.put(field_comment, ip_comment == null ? "" : ip_comment.trim());
		return dbOperation.executeInsert(SQLOpenHelper.BUSINESSPARTNER, values);
	}

	// Delete records of an existing business partner and their transactions
	public int deleteBusinessPartner(int bpNumber, Context ip_context) {
		if (ip_context == null) {
			return 0;
		}
		dbOperation = new DBOperation(ip_context);
		String[] args = new String[] { String.valueOf(bpNumber) };
		dbOperation.executeDelete(SQLOpenHelper.TRANSACTION, field_bpnumber + " = ?", args);
		return dbOperation.executeDelete(SQLOpenHelper.BUSINESSPARTNER, field_bpnumber + " = ?", args);
	}

	public int updateBusinessPartner(String ip_name, String ip_city, String ip_comment, int bpNumber) {
		if (dbOperation == null || ip_name == null || ip_name.trim().isEmpty()) {
			return 0;
		}
		ContentValues values = new ContentValues();
		values.put(field_bpnumber, bpNumber);
		values.put(field_name, ip_name.trim());
		values.put(field_city, ip_city == null ? "" : ip_city.trim());
		values.put(field_comment, ip_comment == null ? "" : ip_comment.trim());
		return dbOperation.executeUpdate(
				SQLOpenHelper.BUSINESSPARTNER,
				values,
				field_bpnumber + " = ?",
				new String[] { String.valueOf(bpNumber) }
		);
	}

	public int editBusinessPartner(int partnerNumber) {
		return 0;
	}

	// Carry forward the results to the next year
	public static int carryForward() {
		return 0;
	}

	@Override
	public String toString() {
		if (name == null) {
			return "";
		}
		if (city != null && !city.trim().isEmpty()) {
			return name + " (" + city.trim() + ")";
		}
		return name;
	}

	public int getBpnumber() {
		return bpnumber;
	}

	public void setBpnumber(int bpnumber) {
		this.bpnumber = bpnumber;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}
}
