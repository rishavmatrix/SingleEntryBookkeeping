package com.application.frontend;

import com.application.backend.SEBPASSWORD;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class password extends Activity implements OnClickListener{
    
	SEBPASSWORD obj_password;
    //UI Objects
	Button btn_confirm , btn_enter;
	TextView tv_password_1, tv_password_2, tv_match_password;
	EditText et_password_1, et_password_2, et_match_password;
    
	@Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.password);
        connectUI();
        obj_password = new SEBPASSWORD(this);
         if(obj_password.hasPassword()==Boolean.TRUE)
         {
        	matchPasswordSetVisibility();
         }
         else
         {
        	newPasswordSetVisibility();
         }
      
    }
    
    private void connectUI() {
		// TODO Auto-generated method stub
		btn_confirm = (Button)this.findViewById(R.id.btn_confirm);
		btn_enter = (Button)this.findViewById(R.id.btn_checkpassword_match);
		tv_password_1 = (TextView)this.findViewById(R.id.txt_password_1);
		tv_password_2 = (TextView)this.findViewById(R.id.txt_reenter_password_2);
		tv_match_password = (TextView)this.findViewById(R.id.txt_enterpassword_match);
		et_password_1 = (EditText)this.findViewById(R.id.password_1);
		et_password_2 = (EditText)this.findViewById(R.id.password_2);
		et_match_password = (EditText)this.findViewById(R.id.password_match);
		btn_confirm.setOnClickListener(this);
		btn_enter.setOnClickListener(this);
	}

	public void newPasswordSetVisibility()
    {
    	//0 is visible 4 is invisible
		btn_confirm.setVisibility(0);
		tv_password_1.setVisibility(0);
		tv_password_2.setVisibility(0);
		et_password_1.setVisibility(0);
		et_password_2.setVisibility(0);
    	
		//All match password are invisible
		btn_enter.setVisibility(4);
		tv_match_password.setVisibility(4);
		et_match_password.setVisibility(4);
    	
    }
    
    public void matchPasswordSetVisibility()
    {
    	//0 is visible 4 is invisible
		btn_confirm.setVisibility(4);
		tv_password_1.setVisibility(4);
		tv_password_2.setVisibility(4);
		et_password_1.setVisibility(4);
		et_password_2.setVisibility(4);
    	
		//All match password are invisible
		btn_enter.setVisibility(0);
		tv_match_password.setVisibility(0);
		et_match_password.setVisibility(0);
    }

	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		if(v==btn_confirm)
		{
			if(et_password_1.getText().toString().compareTo("") == 0)
			{
				Toast.makeText(this, "Enter a password", Toast.LENGTH_SHORT).show();
				return;
			}
			else if(et_password_1.getText().toString().compareTo(et_password_2.getText().toString()) != 0)
			{
				Toast.makeText(this, "Passwords are not matching.", Toast.LENGTH_SHORT).show();
				return;
			}
			//Password match set password and proceed.
			obj_password.setPassword(et_password_1.getText().toString());
			Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
			
			
		}
		
		if(v==btn_enter)
		{
			if(obj_password.validatePassword(et_match_password.getText().toString())== 0)
			{
				//call the main intent
				Intent intent = new Intent(this, MainActivity.class);
	            startActivity(intent);
	            finish();
			}
			else
			{
				Toast.makeText(this, "Password incorrect. Enter Password again", Toast.LENGTH_SHORT).show();
				et_match_password.setText("");
			}
		}
	}
}
