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

public class BusinessPartner {
	
	//Class variables
	public int bpnumber;
	public String name, city, comment;
	//Text for database fields
	public static final String field_bpnumber 	= "BPNUMBER";
	public static final String field_name	  	= "NAME";
	public static final String field_city	  	= "CITY";
	public static final String field_comment	= "COMMENT";
	
	//Create a DB operation 
	private DBOperation dbOperation;
	BusinessPartner(int partnerNumber)
	{
		//Get all details from the database
	}
	
	public BusinessPartner(int iv_bpnumber, String iv_name, String iv_city, String iv_comment )
	{
		bpnumber = iv_bpnumber;
		name     = iv_name;
		city	 = iv_city;
		comment  = iv_comment;
	}
	
	public BusinessPartner(Context context)
	{
		//New instance
		dbOperation = new DBOperation(context);
	}
	
	//Enter the value as negative value for the business partner 
	public int enterDebit(BigDecimal valueDebit, String ip_comment, Context ip_context,Timestamp timestamp)
	{
		Transaction transaction;		
		transaction = new Transaction(this.bpnumber, TransactionType.DEBIT,valueDebit,timestamp,ip_comment,ip_context, 0);
	Log.w("Timestamp", timestamp.toString());
		transaction.createTransaction();
		return 0;
	}
	
	//enter the value as positive for the business partner
	public int enterCredit(BigDecimal valueCredit, String ip_comment, Context ip_context,Timestamp timestamp)
	{
		Transaction transaction;
		transaction = new Transaction(bpnumber, TransactionType.CREDIT,valueCredit,timestamp,ip_comment,ip_context, 0);
		Log.w("Timestamp", timestamp.toString());
		transaction.createTransaction();
		return 0;
	}
	
	//returns list of all the business partners
	static public ArrayList<BusinessPartner> getAllBusinessPartners(Context ip_context)
	{
		//String[] BusinessPartners;
	//	String sqlStatement = "Select " + field_bpnumber + " " + field_name + "  " + 
		//						 field_city + " from " + SQLOpenHelper.BUSINESSPARTNER; //+ ";";
		
		String sqlStatement = "SELECT * FROM " + SQLOpenHelper.BUSINESSPARTNER + " ORDER BY " + field_name + " ";
		Integer[]  bpnumber_values;
		String[]   name_values;
		String[]   city_values;
		String[]   comment_values;
		
		int i = 0, column_index_name , column_index_bpnumber , column_index_city,column_index_comment;
		
		DBOperation dbOperation = new DBOperation(ip_context);
		Cursor cursor = dbOperation.executeSelect(sqlStatement, null);
		
		int count = cursor.getCount();
		bpnumber_values = new Integer[count];
		name_values = new String[count];
		city_values = new String[count];
		comment_values = new String[count];
		
		column_index_name 		= cursor.getColumnIndex(field_name);
		column_index_bpnumber 	= cursor.getColumnIndex(field_bpnumber);
		column_index_city		= cursor.getColumnIndex(field_city);
		column_index_comment	= cursor.getColumnIndex(field_comment);
		if(cursor.moveToFirst() == Boolean.TRUE)
		{
			do
			{
				bpnumber_values[i]	= cursor.getInt(column_index_bpnumber);
				name_values[i] 		= cursor.getString(column_index_name);
				city_values[i] 		= cursor.getString(column_index_city);
				comment_values[i]	= cursor.getString(column_index_comment);
				Log.w("Return Value" , name_values[i]);
				i++;
			}while(cursor.moveToNext());
		}
		else
		{
			return null;
		}
		dbOperation.close();
		
    	ArrayList<BusinessPartner> list = new ArrayList<BusinessPartner>();
   	 	for (i = 0; i < name_values.length; ++i) 
   		 list.add(new BusinessPartner(bpnumber_values[i], name_values[i], city_values[i], comment_values[i]));
		return list;
	}

	//Return all transaction of a business partner
	public List<Transaction> getAllTransaction(Context ip_context)
	{
		Log.w("getalltrans",this.bpnumber + " ");
		return Transaction.returnBPTransaction(this.bpnumber, ip_context);

	}
	
	BigDecimal getFinalValue()
	{
		BigDecimal finalValue;
		finalValue = new BigDecimal(0);
		
		return finalValue;
	}
	
	//Create a new business partner
	public int createBusinessPartner(String ip_name, String ip_city, String ip_comment)
	{
		ContentValues values;
		int return_status;
		values = new ContentValues();
		values.put(field_name, ip_name);
		values.put(field_city, ip_city);
		values.put(field_comment, ip_comment);
		return_status = dbOperation.executeInsert(SQLOpenHelper.BUSINESSPARTNER , values);
		return return_status;
	}
	
	//Delete records of an existing business partner
	public int deleteBusinessPartner(int bpNumber,Context ip_context)
	{
		int return_status;
		dbOperation = new DBOperation(ip_context);
		return_status=dbOperation.executeDelete(SQLOpenHelper.BUSINESSPARTNER , "BPNUMBER="+bpNumber );
		return_status &= dbOperation.executeDelete(SQLOpenHelper.TRANSACTION, "BPNUMBER="+bpNumber );
		return return_status;
	}
	
	public int updateBusinessPartner(String ip_name, String ip_city,String ip_comment,int bpNumber)
	{
		ContentValues values;
		int return_status;
		values = new ContentValues();
		values.put(field_bpnumber, bpNumber);
		values.put(field_name, ip_name);
		values.put(field_city, ip_city);
		values.put(field_comment, ip_comment);
		return_status=dbOperation.executeUpdate(SQLOpenHelper.BUSINESSPARTNER, values, "BPNUMBER="+bpNumber);
		return return_status;
	}
	
	public int editBusinessPartner(int partnerNumber)
	{
		return 0;
	}
	
	//Carry forward the results to the next year
	static int carryForward()
	{
		return 0;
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
