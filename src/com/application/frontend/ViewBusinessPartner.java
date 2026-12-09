package com.application.frontend;
import com.application.backend.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.ListIterator;

import com.application.backend.BusinessPartner;
import com.application.frontend.R.array;
import com.application.frontend.R;
import com.application.frontend.R.id;
import com.application.frontend.R.layout;
import com.application.frontend.R.menu;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Contacts.People;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.ContextMenu;
import android.view.ContextMenu.ContextMenuInfo;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnLongClickListener;
import android.view.ViewGroup.LayoutParams;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemLongClickListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

public class ViewBusinessPartner extends Activity implements  OnClickListener, OnItemClickListener{
	ListView lv_bp; //List view business partners
	ArrayList<BusinessPartner> list;
	static public final int CONTACT = 1000;
	ImageButton btn_enablesearch;
	
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.viewbusinesspartner);
        connect_UI_backend(); 
        viewData();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }
    
    public boolean onOptionsItemSelected(MenuItem item)
    {
    	switch(item.getItemId())
    	{
    	case R.id.action_new:
    		Intent intent = new Intent(this, AddBusinessPartner.class);
            startActivity(intent);
            this.viewData();
            return true;
    	case R.id.action_mark:
    		  
    		return true;
    	case R.id.action_contacts:
    		Intent i = new Intent(Intent.ACTION_PICK,Uri.parse("content://contacts/people"));
            i.setType(ContactsContract.Contacts.CONTENT_TYPE); 
            startActivityForResult(i, CONTACT);
            return true;
    	}
    return true;
    }
    
    public void onActivityResult(int reqCode, int resultCode, Intent data) {
        super.onActivityResult(reqCode, resultCode, data);

        switch (reqCode) {
          case (CONTACT) :
            if (resultCode == Activity.RESULT_OK) {
                Uri contactData = data.getData();
                  Cursor c =  managedQuery(contactData, null, null, null, null);
                  startManagingCursor(c);
                  if (c.moveToFirst()) {
                    String name = c.getString(c.getColumnIndexOrThrow(People.NAME));  
                    String number = c.getString(c.getColumnIndexOrThrow(People.NUMBER));
                    //perrsonname.setText(name);
                    Toast.makeText(this,  name + " has number " + number, Toast.LENGTH_LONG).show();
                   }
             }
           break;
        }

    }
    
    
	public void onClick(View v) {
		if(v==btn_enablesearch)
		{
			InputMethodManager inputMgr = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
			inputMgr.toggleSoftInput(0, 0);
		}
	}
	
    void connect_UI_backend()
    {	
    	//lv_bp = (ListView)this.findViewById(R.id.bpList);
    }
    void viewData()
    {
    	ArrayAdapter<BusinessPartner> adapter ;
    	lv_bp = (ListView) findViewById(R.id.bpList);
    	lv_bp.setTextFilterEnabled(true);
    	btn_enablesearch = (ImageButton)this.findViewById(R.id.btn_enablesearch);
    	btn_enablesearch.setOnClickListener(this);
    	list = BusinessPartner.getAllBusinessPartners(this);
    	if(list == null)
    	{
    		adapter = null ;
    		lv_bp.setAdapter(adapter);
    		return;
    	}
    	ArrayList<BusinessPartner> businessPartner = list;
    	adapter = new ArrayAdapter<BusinessPartner>(this,android.R.layout.simple_list_item_1, businessPartner);    
    	lv_bp.setAdapter(adapter);
    	registerForContextMenu(lv_bp);
    	lv_bp.setOnItemClickListener(this);
    	//lv_bp.setOnItemLongClickListener(this);
           	
    }
    
    ArrayList<String> typeCast(ArrayList<BusinessPartner> list)
    {
    	ArrayList<String> businessPartner = new ArrayList<String>();
    	ListIterator<BusinessPartner> bpName = list.listIterator();
    	BusinessPartner bp;
    	while (bpName.hasNext())
    	{
    	    bp = bpName.next();
    		String info =  bp.name.toString() +  "," + bp.city.toString() ;
    		businessPartner.add(info);
    	}
    	return businessPartner;
    }
	@Override
	public void onItemClick(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
		// TODO Auto-generated method stub
		Intent intent = new Intent(this, BPTransaction.class);
	//	Intent intent = new Intent(this, BPTransaction_list.class);
		//BusinessPartner bp = arg0
		BusinessPartner bp = (BusinessPartner) arg0.getItemAtPosition(arg2);
		intent.putExtra(BusinessPartner.field_bpnumber, bp.getBpnumber());
		intent.putExtra(BusinessPartner.field_name, bp.getName());
        startActivity(intent);
	}

    public void onCreateContextMenu(ContextMenu menu, View v,ContextMenuInfo menuInfo) 
    {
    	  if (v.getId()==R.id.bpList) {
    	    AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo)menuInfo;
    	   
    	    menu.setHeaderTitle(this.lv_bp.getItemAtPosition(info.position).toString());
    	    String[] menuItems = getResources().getStringArray(R.array.menuItems);
    	    for (int i = 0; i<menuItems.length; i++) {
    	      menu.add(Menu.NONE, i, i, menuItems[i]);
    	    }
    	  }
    	}
	public boolean onContextItemSelected(MenuItem item) {
		
		  AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo)item.getMenuInfo();
		  int menuItemIndex = item.getItemId();
		  String[] menuItems = getResources().getStringArray(R.array.menuItems);
		  String menuItemName = menuItems[menuItemIndex];
		  //String listItemName = this.lv_bp.getItemAtPosition(info.position).toString();
		  final BusinessPartner bp= list.get(info.position);
		  if(menuItemName.equals("Edit"))
		  {
			  Intent intent = new Intent(this, AddBusinessPartner.class);
				intent.putExtra(BusinessPartner.field_bpnumber, bp.getBpnumber());
				intent.putExtra(BusinessPartner.field_name, bp.getName());
				intent.putExtra(BusinessPartner.field_city, bp.getCity());
				intent.putExtra(BusinessPartner.field_comment, bp.getComment());
				intent.putExtra("Edit", true);
		        startActivity(intent);
		        //finish();
		  }
		  if(menuItemName.equals("Delete"))
		  {
			  
			  AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
			  final Context ip_context=this;
				// Setting Dialog Title
				alertDialog.setTitle("Confirm Delete...");
				// Setting Dialog Message
				alertDialog.setMessage("Are you sure you want delete this?");
				// Setting Positive "Yes" Button
				alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog,int which) {
						bp.deleteBusinessPartner(bp.getBpnumber(),ip_context);
						  viewData();
					}
				});
				// Setting Negative "NO" Button
				alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
					public void onClick(DialogInterface dialog,	int which) {
					dialog.cancel();}}
				);
				// Showing Alert Message
				alertDialog.show();
			  }
		 return true;
		}
}
