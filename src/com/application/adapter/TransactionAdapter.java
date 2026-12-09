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

public class TransactionAdapter extends ArrayAdapter<Transaction> {
	  private final Context context;
	  private final List<Transaction> transactions;

	  
	  public TransactionAdapter(Context context, List<Transaction> transactions ) {
		    super(context, R.layout.activity_main, transactions);
		    this.context = context;
		    this.transactions = transactions;
		  }

		  @Override
		  public View getView(int position, View convertView, ViewGroup parent) {
		    LayoutInflater inflater = (LayoutInflater) context
		        .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		    View rowView = inflater.inflate(R.layout.bptransaction_list, parent, false);
		    TextView debit = (TextView) rowView.findViewById(R.id.debit);
		    TextView credit = (TextView) rowView.findViewById(R.id.credit);
		    TextView debit_date = (TextView) rowView.findViewById(R.id.debit_date);
		    TextView credit_date = (TextView) rowView.findViewById(R.id.credit_date);
		    if(transactions.get(position).getTtype() == TransactionType.DEBIT)
		    {
		    	debit.setText(transactions.get(position).getAmount().toString());
		    	debit_date.setText(transactions.get(position).getTimestampString().substring(0, 10));
		    	credit.setText("");
		    	credit_date.setText("");
		    	
		    }
		    else
		    {
		    	credit.setText(transactions.get(position).getAmount().toString());
		    	credit_date.setText(transactions.get(position).getTimestampString().substring(0, 10));
		    	debit.setText("");
		    	debit_date.setText("");
		    }

		    return rowView;
		  }
}
