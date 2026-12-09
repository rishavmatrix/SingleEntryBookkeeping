package com.application.db;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

public class DBOperation {

	//variables for database
    private SQLiteDatabase database;
	private SQLOpenHelper dbHelper;
	
	

	public DBOperation(Context context) {
	    dbHelper = new SQLOpenHelper(context);
	  }

	//DB operations
	  public void openWrite() throws SQLException {
		    database = dbHelper.getWritableDatabase();
	  }

	  public void openRead() throws SQLException {
		    database = dbHelper.getReadableDatabase();
	  }
	  
	  public void close() {
		    dbHelper.close();
	  }
	  
	  public int executeInsert(String tableName, ContentValues values)
	  {
		  int ep_insertResult;
		  try
		  {
		  openWrite();
		  ep_insertResult = (int) database.insert(tableName,null,values);
		  close();
		  }
		  catch(Exception e)
		  {
			  return 0;
		  }
		  return ep_insertResult;
	  }
	  public int executeDelete(String tableName,String whereClause)
	  {
		  int ep_deleteResult;
		  try
		  {
			  openWrite();
			  ep_deleteResult = (int) database.delete(tableName,whereClause,null);
			  close();
		  }
		  catch(Exception e)
		  {
			  return 0;
		  }
		  return ep_deleteResult;
	  }
	  public int executeUpdate(String tableName, ContentValues values, String whereClause)
	  {
		  int ep_updateResult;
		  try
		  {
		  openWrite();
		  ep_updateResult = (int) database.update(tableName, values, whereClause, null);
		  close();
		  }
		  catch(Exception e)
		  {
			  return 0;
		  }
		  return ep_updateResult;
	  }
	  public Cursor executeSelect(String ip_table, String[] ip_columns, String ip_selection,
			  					   String[] ip_selectionArgs, String ip_groupBy, String ip_having,
			  					   String ip_orderBy)
	  {
		  Cursor returnResult;
		  try
		  {
			openRead();			
			returnResult = database.query(ip_table, ip_columns, ip_selection, 
					 				ip_selectionArgs, ip_groupBy, ip_having, ip_orderBy);
			//close();
		  }
		  catch(Exception e)
		  {
			  return null;
		  }
		  return returnResult;
	  }
	  
	  public Cursor executeSelect(String sql, String[] args)
	  {
		  Cursor returnResult;
		  try
		  {
			openRead();			
			returnResult = database.rawQuery(sql,args);
			//close();
		  }
		  catch(Exception e)
		  {
			  return null;
		  }
		  Integer count = returnResult.getCount();
		  Log.w("Return Value", count.toString());
		  return returnResult;  
	  }
	  
}


