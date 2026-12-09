package com.application.frontend;
import android.os.Bundle;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.logging.*;

import com.application.backend.BusinessPartner;
import com.application.frontend.R;
import com.application.frontend.R.id;
import com.application.frontend.R.layout;
import com.application.frontend.R.menu;
public class AddBusinessPartner extends Activity implements  OnClickListener{
	
	Button btn_save_business_partner;
	EditText et_name, et_city, et_comment;
	Bundle extras;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
    	super.onCreate(savedInstanceState);
        setContentView(R.layout.addbusinesspartner);
        connect_UI_backend(); 
        extras = getIntent().getExtras();
		 if (extras != null) 
		 {
			 if(extras.getBoolean("Edit")==true)
			 {
				 BusinessPartner bp = new BusinessPartner(extras.getInt(BusinessPartner.field_bpnumber),extras.getString(BusinessPartner.field_name), extras.getString(BusinessPartner.field_city),extras.getString(BusinessPartner.field_comment));
				 this.et_name.setText(bp.getName());
				 this.et_city.setText(bp.getCity());
				 this.et_comment.setText(bp.getComment());
			 }
		 }
		 
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }
    
	public void onClick(View v) {
		// TODO Auto-generated method stub
		String name,city;
		name=et_name.getText().toString();
		city=et_city.getText().toString();
		if (v==btn_save_business_partner)
		{
			if( name.equals("")) 
				{
				Toast t =Toast.makeText(this, "Please enter name", 5000);
			      t.show();   
				}
			else if(city.equals(""))
			{
				Toast t =Toast.makeText(this, "Please enter city", 5000);
			      t.show();   
			}
			else
				saveData();
		}
	}
	
    void connect_UI_backend()
    {	
    	//Button
    	btn_save_business_partner = (Button)this.findViewById(R.id.save);
    	btn_save_business_partner.setOnClickListener(this);
       	//Name
    	et_name = (EditText)this.findViewById(R.id.txt_name);
    	//City
    	et_city = (EditText)this.findViewById(R.id.txt_city);
    	//Comment
    	et_comment = (EditText)this.findViewById(R.id.txt_comment);
    }
    void saveData()
    {
    	Integer success;
    	BusinessPartner newBP = new BusinessPartner(this);
    	if(extras!=null)
    	{		if(extras.getBoolean("Edit"))
    			success = newBP.updateBusinessPartner(et_name.getText().toString(), et_city.getText().toString(), et_comment.getText().toString(),extras.getInt(BusinessPartner.field_bpnumber));	
    	}
    	else
    		success = newBP.createBusinessPartner(et_name.getText().toString(), et_city.getText().toString(), et_comment.getText().toString());
       	Intent intent=new Intent(this,ViewBusinessPartner.class);
	   	startActivity(intent);
	   	finish();
    }
}
