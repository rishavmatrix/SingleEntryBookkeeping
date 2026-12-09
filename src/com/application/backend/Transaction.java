package com.application.backend;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

import com.application.db.DBOperation;
import com.application.db.SQLOpenHelper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.util.Log;

public class Transaction {

	int tNumber;
	int bpNumber;
	TransactionType ttype;
	public BigDecimal amount;
	Timestamp ttimestamp;
	String comment;
	private DBOperation dbOperation;
	String timestampString;
	
	public String getTimestampString() {
		return timestampString;
	}
	public void setTimestampString(String timestampString) {
		this.timestampString = timestampString;
	}

	public static final String field_Transaction = "TNUMBER";
	public static final String field_BPNUMBER	 = "BPNUMBER";
	public static final String field_type        = "TTYPE";
	public static final String field_amount      = "AMOUNT";
	public static final String field_timestamp	 = "TTIMESTAMP";
	public static final String field_comment     = "COMMENT";
	
	Transaction()
	{
		
	}
	
    //Initialize transaction with all values
	Transaction(int ip_bpNumber, TransactionType ip_type, BigDecimal ip_value, Timestamp ip_timestamp, String ip_comment, Context ip_context, int ip_tnumber )
    {
    	bpNumber = ip_bpNumber;
    	ttype    = ip_type;
    	amount   = ip_value;
    	ttimestamp = ip_timestamp;
    	comment	  = ip_comment;
    	tNumber	  = ip_tnumber;
		dbOperation = new DBOperation(ip_context);
    }
	//Initialize with Timestamp as String
	Transaction(int ip_bpNumber, TransactionType ip_type, BigDecimal ip_value, String ip_timestamp, String ip_comment, Context ip_context, int ip_tnumber )
    {
    	bpNumber = ip_bpNumber;
    	ttype    = ip_type;
    	amount   = ip_value;
    	timestampString = ip_timestamp;
    	comment	  = ip_comment;
    	tNumber	  = ip_tnumber;
		dbOperation = new DBOperation(ip_context);
    }
	
	Transaction(int ip_bpNumber, Context ip_context)
	{
		bpNumber = ip_bpNumber;
		dbOperation = new DBOperation(ip_context);
		
	}
	
	//insert into DB
    int createTransaction()
    {
		ContentValues values;
		int return_status;
		values = new ContentValues();
		values.put( field_BPNUMBER, bpNumber);
		values.put(field_type, ttype.getValue());
		values.put(field_amount, amount.toString());
		values.put(field_timestamp, ttimestamp.toString());
		values.put(field_comment, comment);
		return_status = dbOperation.executeInsert(SQLOpenHelper.TRANSACTION , values);
		return return_status;

    }
    
    //Delete transaction 
    public int  deleteBPTransaction(int BPnumber, int ip_tnumber, Context ip_context)
    {
    	int return_status;
    	DBOperation dbOperation = new DBOperation(ip_context);
    	String where= Transaction.field_BPNUMBER + "=" + BPnumber + " AND " + Transaction.field_Transaction + " = " + ip_tnumber;
		return_status=dbOperation.executeDelete(SQLOpenHelper.TRANSACTION ,where);
		return return_status;
    }

    public int  editBPTransaction(int BPnumber, int ip_tnumber,String bigDecimal,Context ip_context)
    {
    	ContentValues values;
		int return_status;
		DBOperation dbOperation = new DBOperation(ip_context);
		String where= " BPNUMBER = " + BPnumber + " AND TNUMBER = " + ip_tnumber;
		values = new ContentValues();
		values.put(field_amount,bigDecimal);
		return_status=dbOperation.executeUpdate(SQLOpenHelper.TRANSACTION, values, where);
		return return_status;
    }

    
    //return all transactions of a BP
    public static List<Transaction> returnBPTransaction(int ip_BPnumber, Context ip_context)
    {
		String sqlStatement = "SELECT * FROM " + SQLOpenHelper.TRANSACTION + " WHERE BPNUMBER = ? " + " ORDER BY " + field_timestamp + " DESC ";
		BigDecimal[] amount;
		TransactionType[] transactionType; 
		Integer[] tnumber;
		String[] timestamp;
		TransactionType sampleDebit = TransactionType.DEBIT;
		int i = 0, column_index_amount = 0, column_transaction_type, column_tnumber, column_timestamp;
		String parameter = "" + ip_BPnumber;
		String args[] = { parameter };
		
		DBOperation dbOperation = new DBOperation(ip_context);
		Cursor cursor = dbOperation.executeSelect(sqlStatement, args);
		
		int count = cursor.getCount();
		Log.w("Business Partner" , "" + cursor.getCount());
		amount 				= new BigDecimal[count];
		tnumber				= new Integer[count];
		timestamp			= new String[count];
		column_index_amount = cursor.getColumnIndex(field_amount);
		transactionType     = new TransactionType[count];
		column_transaction_type = cursor.getColumnIndex(field_type);
		column_tnumber = cursor.getColumnIndex(field_Transaction);
		column_timestamp = cursor.getColumnIndex(field_timestamp);
		if(cursor.moveToFirst() == Boolean.TRUE)
		{
			do
			{
				tnumber[i]			= cursor.getInt(column_tnumber);
				timestamp[i]		= new String(cursor.getString(column_timestamp)); 
				Log.w("Tnumber", tnumber[i].toString());
				amount[i]			= new BigDecimal(cursor.getFloat(column_index_amount));	
				
				if(sampleDebit.getValue() == cursor.getInt(column_transaction_type))
					transactionType[i]  = TransactionType.DEBIT;
				else
					transactionType[i]  = TransactionType.CREDIT;
				
				i++;
			}while(cursor.moveToNext());
		}
		else
		{
			return null;
		}
		dbOperation.close();
		
    	ArrayList<Transaction> list = new ArrayList<Transaction>();
   	 	for (i = 0; i < count; ++i) 
   		 list.add(new Transaction(ip_BPnumber, transactionType[i], amount[i],timestamp[i], null,null,tnumber[i]));
		return list;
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
