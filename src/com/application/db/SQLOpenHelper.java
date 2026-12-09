package com.application.db;

import com.application.backend.BusinessPartner;
import com.application.backend.SEBPASSWORD;
import com.application.backend.Transaction;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteDatabase.CursorFactory;
import android.database.sqlite.SQLiteOpenHelper;

public class SQLOpenHelper extends SQLiteOpenHelper {
	
	//Database name
	public static final String DATABASE_NAME = "SEB_VERSION_1.DB";
	public static final int DATABASE_VERSION = 3;
	//Table names
	public static final String BUSINESSPARTNER = "BUSINESSPARTNER";
	public static final String TRANSACTION     = "BPTRANSACTION";
	public static final String SEBPASS     = "SEBPASSWORD";
	
	//SQL for Creating tables
	//Business partner
	String DATABASE_CREATE_BUSINESSPARTNER 
					= "CREATE TABLE IF NOT EXISTS " + BUSINESSPARTNER + "(" + 
					  BusinessPartner.field_bpnumber + " integer primary key autoincrement, " 
					+ BusinessPartner.field_name + " VARCHAR(25) not null, " 
					+ BusinessPartner.field_city + " VARCHAR(25), "
					+ BusinessPartner.field_comment + " text);";
	//Transaction
	String DATABASE_CREATE_TRANSACTION 
					= "CREATE TABLE IF NOT EXISTS " + TRANSACTION + "( " + 
					  Transaction.field_Transaction + " integer primary key autoincrement, " 
					+ Transaction.field_BPNUMBER + " integer not null, " 
					+ Transaction.field_type + " integer not null, "
					+ Transaction.field_amount + " NUMERIC(13,2) not null, "
					+ Transaction.field_timestamp + " TIMESTAMP not null, "
					+ Transaction.field_comment   + " text);";
	
	//Password table with single password
	String DATABASE_CREATE_APPPASSWORD = "CREATE TABLE IF NOT EXISTS " + SEBPASS + "(" 
										+ SEBPASSWORD.field_password + " VARCHAR(25) primary key);";
	
	
	public SQLOpenHelper(Context context, String name, CursorFactory factory,
			int version) {
		super(context, name, factory, version);
		// TODO Auto-generated constructor stub
	}
	
	  public SQLOpenHelper(Context context) {
		    super(context, DATABASE_NAME, null, DATABASE_VERSION);
		  }


	@Override
	public void onCreate(SQLiteDatabase database) {
		database.execSQL(DATABASE_CREATE_BUSINESSPARTNER);
		database.execSQL(DATABASE_CREATE_TRANSACTION);
		database.execSQL(DATABASE_CREATE_APPPASSWORD);

	}

	@Override
	public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
		//if(oldVersion < newVersion)
		//{	
			//database.execSQL("DROP TABLE IF EXISTS " + BUSINESSPARTNER);
			//database.execSQL("DROP TABLE IF EXISTS " + TRANSACTION);
			onCreate(database);
			
		//}	
	}

}
