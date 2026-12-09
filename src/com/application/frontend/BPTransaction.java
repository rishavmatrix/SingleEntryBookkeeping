package com.application.frontend;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.ListIterator;
import java.util.TimeZone;

import com.application.adapter.TransactionAdapter;
import com.application.backend.BusinessPartner;
import com.application.backend.Transaction;
import com.application.backend.TransactionType;

import com.application.frontend.R.array;
import com.application.frontend.R;
import com.application.frontend.R.id;
import com.application.frontend.R.layout;
import com.application.frontend.R.menu;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.DialogFragment;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.ContextMenu.ContextMenuInfo;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;

public class BPTransaction extends Activity  implements  OnClickListener , OnItemClickListener{

   ImageButton debit, credit,date;
   TextView bpInformation;
   EditText amount;
   BusinessPartner bp;
   List<Transaction> listTransaction;
   ListView lv_transaction ;
   Context context;
   DatePickerDialog datedialog = null;
   Timestamp tstamp=null;
 
     
	@Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Log.w("Return Value" , "Reached Transaction View");
        setContentView(R.layout.bptransaction);
        context=getApplicationContext();
        connect_UI_backend(); 
        initialize();
        refreshList();
    }

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		//If no value is specified, do not perform any action
		if(amount.getText().toString().matches(""))
			return;
		BigDecimal value = new BigDecimal(amount.getText().toString());
		Log.w("View =", v.toString());
		if(tstamp==null) {
			Calendar c= new GregorianCalendar ();
			tstamp=new Timestamp(c.getTimeInMillis());
		}
		 if (v==debit)
		{
			bp.enterDebit(value, null, this,tstamp);
			tstamp=null;
			refreshList();
		}
		else if(v==credit)
		{
			bp.enterCredit(value, null, this,tstamp);
			tstamp=null;
			refreshList();
		}	
	}
	
	 void connect_UI_backend()
	    {	
	       	this.debit = (ImageButton)this.findViewById(R.id.btn_debit);
	    	this.debit.setOnClickListener(this);
	    	this.credit = (ImageButton)this.findViewById(R.id.btn_credit);
	    	this.credit.setOnClickListener(this);
	    	this.date= (ImageButton)this.findViewById(R.id.Date);
	    	this.date.setOnClickListener(new View.OnClickListener() {
	    		public void onClick(View v) {
	    			Calendar c = new GregorianCalendar(); 
	    			datedialog = new DatePickerDialog(v.getContext(),new PickDate(),c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH));
	    			datedialog.updateDate(c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH));
	    			datedialog.show();
	    		}
	    	});
	    	bpInformation = (TextView)this.findViewById(R.id.CustomerValue);
	    	amount = (EditText)this.findViewById(R.id.trasactionValue);
	    }
	 
	 void initialize()
	 {
		 Bundle extras = getIntent().getExtras();
		 if (extras != null) {
		     bp = new BusinessPartner(extras.getInt(BusinessPartner.field_bpnumber),extras.getString(BusinessPartner.field_name), null, null);
		     //Integer bpnumber = extras.getInt(BusinessPartner.field_bpnumber);   
		     Log.w("Business Partner", bp.getName() + bp.getBpnumber());
		     //Log.w("Business Partner" , bpnumber.toString());
		 }
		 
	 }
	 
	 void refreshList()
	 {
		 BigDecimal finalAmount = new  BigDecimal(0);;
		 amount.setText(new String());
		 lv_transaction = (ListView)this.findViewById(R.id.transactionList);
		 //ArrayAdapter<String> adapter;
		 TransactionAdapter adapter;
		 //Get information from the Database
		 listTransaction = bp.getAllTransaction(this);
		 
		 if(listTransaction == null)
		 {
			 adapter=null;
			 lv_transaction.setAdapter(adapter);
			 bpInformation.setText(new String(bp.getName() + " Owes 0" ));
			 return ;
		 }	 
 		ArrayList<String>transaction = new ArrayList<String>();
 		ListIterator<Transaction> iterator = listTransaction.listIterator();
 		
 		while (iterator.hasNext())
 		{
 			Transaction trans = iterator.next();
 			String info =  trans.getAmount() +  "-" + trans.getTtype() + "-" + trans.getTimestampString().substring(0, 10);
 			if(trans.getTtype() == TransactionType.DEBIT)
 				finalAmount = finalAmount.add(trans.getAmount()) ;
 			else
 				finalAmount = finalAmount.subtract(trans.getAmount());
 			transaction.add(info);
 		}
 		
 		bpInformation.setText(new String(bp.getName() + " Owes " + finalAmount.toString()));
 	
 		//adapter = new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1, transaction);
 		adapter = new TransactionAdapter(this,listTransaction);
 		lv_transaction.setAdapter(adapter);
 		registerForContextMenu(lv_transaction);    	
	 }

	    public void onCreateContextMenu(ContextMenu menu, View v,ContextMenuInfo menuInfo) 
	    {
	    	  if (v.getId()==R.id.transactionList) {
	    	    //AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo)menuInfo;
	    	    //menu.setHeaderTitle(this.lv_transaction.getItemAtPosition(info.position).toString());
	    	    String[] menuItems = getResources().getStringArray(R.array.menuItems);
	    	    for (int i = 0; i<menuItems.length; i++) {
	    	      menu.add(Menu.NONE, i, i, menuItems[i]);
	    	    }
	    	  }
	    	}
	    
	    
		public boolean onContextItemSelected(MenuItem item) {
			
			final AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo)item.getMenuInfo();
			  int menuItemIndex = item.getItemId();
			  String[] menuItems = getResources().getStringArray(R.array.menuItems);
			  String menuItemName = menuItems[menuItemIndex];
			   Transaction trans= listTransaction.get(info.position);
			  if(menuItemName.equals("Edit"))
			  {
				    final Button yes;
				    final EditText new_val;
				    final Dialog d = new Dialog(this);
				    d.requestWindowFeature(Window.FEATURE_NO_TITLE);
				    d.setContentView(R.layout.transaction_edit);
				    //Bundle extras = this.getIntent().getExtras();
				    yes = (Button) d.findViewById(R.id.ok_btn);
				    new_val= (EditText) d.findViewById(R.id.edit_trans_val);
					yes.setOnClickListener(new View.OnClickListener(){
						@Override
			            public void onClick(View v) {
			                // TODO Auto-generated method stub
							Transaction temp=listTransaction.get(info.position);
							Integer success;
							success=temp.editBPTransaction(temp.getBpNumber(),temp.gettNumber(),new_val.getText().toString(),context);
							d.dismiss();
							refreshList();
						 }
					});
					new_val.setText(trans.amount.toString());
				    d.show();				  
			  }
			  if(menuItemName.equals("Delete"))
			  {
				  
				  AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
				 	// Setting Dialog Title
					alertDialog.setTitle("Confirm Delete...");

					// Setting Dialog Message
					alertDialog.setMessage("Are you sure you want delete this?");

					// Setting Positive "Yes" Button
					alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog,int which) {
							Transaction temp=listTransaction.get(info.position);
							Integer success;
							success=temp.deleteBPTransaction(temp.getBpNumber(),temp.gettNumber(),context);
							refreshList();
						}
					});

					// Setting Negative "NO" Button
					alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
						public void onClick(DialogInterface dialog,	int which) {
						dialog.cancel();
						}
					});
					alertDialog.show();
/*				  Integer success;
        		  success=trans.deleteBPTransaction(trans.getBpNumber(),trans.gettNumber(), this);
				  refreshList();*/
			  }
			 return true;
			}
		
		@Override
		public void onItemClick(AdapterView<?> arg0, View arg1, int arg2,
				long arg3) {}
			// TODO Auto-generated method stub
			
			public class PickDate implements DatePickerDialog.OnDateSetListener {

			    @Override
			    public void onDateSet(DatePicker view, int year, int monthOfYear,
			            int dayOfMonth) {
			      Calendar c=new GregorianCalendar(year,monthOfYear,dayOfMonth);
			      tstamp=new Timestamp((long)c.getTimeInMillis());
			       datedialog.hide();
			    }
			    
			}
			
		

}

