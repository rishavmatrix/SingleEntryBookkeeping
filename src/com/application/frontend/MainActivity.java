package com.application.frontend;

import com.application.frontend.R;
import com.application.frontend.R.id;
import com.application.frontend.R.layout;

import android.os.Bundle;
import android.app.Activity;
import android.content.Intent;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.view.View.OnClickListener;
public class MainActivity extends Activity
implements  OnClickListener{

	private Button btn_create_businesspartner;
	private Button btn_display_all_bps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        connect_UI_backend();
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        //getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }
    void createBusinessPArtner(View view)
    {
    	//findViewById(R.id.buildinvoice_step1_layout).setVisibility(View.VISIBLE);
    }
    void connect_UI_backend()
    {
    	btn_create_businesspartner = (Button)this.findViewById(R.id.btn_create_bp);
    	btn_create_businesspartner.setOnClickListener(this);
    
    	btn_display_all_bps = (Button)this.findViewById(R.id.btn_display_all_bp);
    	btn_display_all_bps.setOnClickListener(this);
    	
    }


	@Override
	public void onClick(View v) {
		// TODO Auto-generated method stub
		if (v==btn_create_businesspartner)
		{
			Intent intent = new Intent(this, AddBusinessPartner.class);
            startActivity(intent);
            //finish();
		}
		
		if (v==btn_display_all_bps)
		{
			Intent intent = new Intent(this, ViewBusinessPartner.class);
            startActivity(intent);
            //finish();
		}
	}
}