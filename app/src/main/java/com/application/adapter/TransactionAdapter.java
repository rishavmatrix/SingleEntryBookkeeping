package com.application.adapter;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.application.backend.Transaction;
import com.application.backend.TransactionType;
import com.application.frontend.R;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

	public interface OnTransactionActionListener {
		void onEditTransaction(Transaction transaction);
		void onDeleteTransaction(Transaction transaction);
	}

	private final Context context;
	private final List<Transaction> transactions = new ArrayList<Transaction>();
	private final OnTransactionActionListener listener;

	public TransactionAdapter(Context context, List<Transaction> transactions) {
		this(context, transactions, null);
	}

	public TransactionAdapter(Context context, List<Transaction> transactions, OnTransactionActionListener listener) {
		this.context = context;
		this.listener = listener;
		if (transactions != null) {
			this.transactions.addAll(transactions);
		}
	}

	public void updateData(List<Transaction> updated) {
		transactions.clear();
		if (updated != null) {
			transactions.addAll(updated);
		}
		notifyDataSetChanged();
	}

	@NonNull
	@Override
	public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
		View rowView = LayoutInflater.from(context).inflate(R.layout.bptransaction_list, parent, false);
		return new ViewHolder(rowView);
	}

	@Override
	public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
		final Transaction tx = transactions.get(position);
		String amountText = tx.getAmount() != null ? tx.getAmount().toPlainString() : "0";
		String dateText = formatDate(tx.getTimestampString());

		if (tx.getTtype() == TransactionType.DEBIT) {
			holder.debit.setText(amountText);
			holder.debitDate.setText(dateText);
			holder.credit.setText("");
			holder.creditDate.setText("");
		} else {
			holder.credit.setText(amountText);
			holder.creditDate.setText(dateText);
			holder.debit.setText("");
			holder.debitDate.setText("");
		}

		holder.itemView.setOnLongClickListener(v -> {
			showPopupMenu(holder.btnMore, tx);
			return true;
		});
		holder.btnMore.setOnClickListener(v -> showPopupMenu(v, tx));
	}

	private void showPopupMenu(View anchor, final Transaction tx) {
		if (listener == null) {
			return;
		}
		PopupMenu popup = new PopupMenu(context, anchor);
		popup.getMenu().add(0, 1, 0, R.string.action_edit);
		popup.getMenu().add(0, 2, 1, R.string.action_delete);
		popup.setOnMenuItemClickListener(item -> {
			if (item.getItemId() == 1) {
				listener.onEditTransaction(tx);
				return true;
			} else if (item.getItemId() == 2) {
				listener.onDeleteTransaction(tx);
				return true;
			}
			return false;
		});
		popup.show();
	}

	public static String formatDate(String rawTimestamp) {
		if (rawTimestamp == null) {
			return "";
		}
		String trimmed = rawTimestamp.trim();
		return trimmed.length() >= 10 ? trimmed.substring(0, 10) : trimmed;
	}

	@Override
	public int getItemCount() {
		return transactions.size();
	}

	public static class ViewHolder extends RecyclerView.ViewHolder {
		public final TextView debit;
		public final TextView credit;
		public final TextView debitDate;
		public final TextView creditDate;
		public final ImageButton btnMore;

		public ViewHolder(@NonNull View itemView) {
			super(itemView);
			debit = itemView.findViewById(R.id.debit);
			credit = itemView.findViewById(R.id.credit);
			debitDate = itemView.findViewById(R.id.debit_date);
			creditDate = itemView.findViewById(R.id.credit_date);
			btnMore = itemView.findViewById(R.id.btn_tx_more);
		}
	}
}
