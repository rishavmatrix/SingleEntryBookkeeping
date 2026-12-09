package com.application.backend;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.application.db.DBOperation;
import com.application.db.SQLOpenHelper;

public class SEBPASSWORD {
	public static final String field_password	= "PASSWORD";
	private DBOperation dbOperation;
	
	public SEBPASSWORD(Context context)
	{
		dbOperation = new DBOperation(context); //test password seb
	}
	
	//set password for the first time
	public int setPassword(String password)
	{
		ContentValues values;
		int return_status;
		values = new ContentValues();
		values.put(field_password, password);
		return_status = dbOperation.executeInsert(SQLOpenHelper.SEBPASS , values);
		return return_status;
	}
	
	//validate whether the password is correct
	public int validatePassword(String password)
	{
		int password_column_index;
		String dbPassword;
		String sqlStatement = "SELECT * FROM " + SQLOpenHelper.SEBPASS ;
		Cursor cursor = dbOperation.executeSelect(sqlStatement, null);
		password_column_index = cursor.getColumnIndex(field_password);
		if(cursor.moveToFirst() == Boolean.TRUE)
		{
			dbPassword = cursor.getString(password_column_index);
			return(dbPassword.compareTo(password));
		}
		else
			return -1;
	}
	
	//does DB has password
	public boolean hasPassword()
	{
		int count;
		String sqlStatement = "SELECT * FROM " + SQLOpenHelper.SEBPASS ;
		Cursor cursor = dbOperation.executeSelect(sqlStatement, null);
		count = cursor.getCount();
		if(count == 0)
			return Boolean.FALSE;
		else
			return true;
	}

}
