package com.application.adapter;


import java.util.List;

import com.application.backend.Transaction;
import com.application.backend.TransactionType;
import com.application.frontend.R;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

public class BPAdapter extends ArrayAdapter<Transaction> {
	  private final Context context;
	  private final List<BusinessPartner> bp;

	  
	  public BPAdapter(Context context, List<BusinessPartner> businessPartners ) {
		    super(context, R.layout.activity_main, businessPartners);
		    this.context = context;
		    this.bp = businessPartners;
		  }

		  @Override
		  public View getView(int position, View convertView, ViewGroup parent) {
		    LayoutInflater inflater = (LayoutInflater) context
		        .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		    View rowView = inflater.inflate(R.layout.viewbusinesspartner, parent, false);
		    
		    return rowView;
		  }
}
