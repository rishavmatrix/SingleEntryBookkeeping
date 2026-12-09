package com.application.adapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.application.backend.BusinessPartner;
import com.application.frontend.R;

public class BPAdapter extends RecyclerView.Adapter<BPAdapter.ViewHolder> {

	public interface OnPartnerActionListener {
		void onPartnerClick(BusinessPartner partner);
		void onPartnerEdit(BusinessPartner partner);
		void onPartnerDelete(BusinessPartner partner);
	}

	private final Context context;
	private final List<BusinessPartner> allPartners = new ArrayList<BusinessPartner>();
	private final List<BusinessPartner> filteredPartners = new ArrayList<BusinessPartner>();
	private final OnPartnerActionListener listener;
	private String currentQuery = "";

	public BPAdapter(Context context, List<BusinessPartner> businessPartners) {
		this(context, businessPartners, null);
	}

	public BPAdapter(Context context, List<BusinessPartner> businessPartners, OnPartnerActionListener listener) {
		this.context = context;
		this.listener = listener;
		updateData(businessPartners);
	}

	public void updateData(List<BusinessPartner> businessPartners) {
		allPartners.clear();
		if (businessPartners != null) {
			allPartners.addAll(businessPartners);
		}
		filter(currentQuery);
	}

	public void filter(String query) {
		currentQuery = query == null ? "" : query.trim().toLowerCase(Locale.getDefault());
		filteredPartners.clear();
		if (currentQuery.isEmpty()) {
			filteredPartners.addAll(allPartners);
		} else {
			for (BusinessPartner bp : allPartners) {
				String name = bp.getName() == null ? "" : bp.getName().toLowerCase(Locale.getDefault());
				String city = bp.getCity() == null ? "" : bp.getCity().toLowerCase(Locale.getDefault());
				if (name.contains(currentQuery) || city.contains(currentQuery)) {
					filteredPartners.add(bp);
				}
			}
		}
		notifyDataSetChanged();
	}

	public List<BusinessPartner> getFilteredItems() {
		return new ArrayList<BusinessPartner>(filteredPartners);
	}

	@NonNull
	@Override
	public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
		View rowView = LayoutInflater.from(context).inflate(R.layout.item_business_partner, parent, false);
		return new ViewHolder(rowView);
	}

	@Override
	public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
		final BusinessPartner partner = filteredPartners.get(position);
		holder.name.setText(partner.getName() != null ? partner.getName() : "");

		String city = partner.getCity();
		if (city != null && !city.trim().isEmpty()) {
			holder.city.setVisibility(View.VISIBLE);
			holder.city.setText(city.trim());
		} else {
			holder.city.setVisibility(View.GONE);
		}

		String comment = partner.getComment();
		if (comment != null && !comment.trim().isEmpty()) {
			holder.comment.setVisibility(View.VISIBLE);
			holder.comment.setText(comment.trim());
		} else {
			holder.comment.setVisibility(View.GONE);
		}

		holder.itemView.setOnClickListener(v -> {
			if (listener != null) {
				listener.onPartnerClick(partner);
			}
		});

		holder.itemView.setOnLongClickListener(v -> {
			showPopupMenu(holder.btnMore, partner);
			return true;
		});

		holder.btnMore.setOnClickListener(v -> showPopupMenu(v, partner));
	}

	private void showPopupMenu(View anchor, final BusinessPartner partner) {
		if (listener == null) {
			return;
		}
		PopupMenu popup = new PopupMenu(context, anchor);
		popup.getMenu().add(0, 1, 0, R.string.action_edit);
		popup.getMenu().add(0, 2, 1, R.string.action_delete);
		popup.setOnMenuItemClickListener(item -> {
			if (item.getItemId() == 1) {
				listener.onPartnerEdit(partner);
				return true;
			} else if (item.getItemId() == 2) {
				listener.onPartnerDelete(partner);
				return true;
			}
			return false;
		});
		popup.show();
	}

	@Override
	public int getItemCount() {
		return filteredPartners.size();
	}

	public static class ViewHolder extends RecyclerView.ViewHolder {
		public final TextView name;
		public final TextView city;
		public final TextView comment;
		public final ImageButton btnMore;

		public ViewHolder(@NonNull View itemView) {
			super(itemView);
			name = itemView.findViewById(R.id.tv_bp_name);
			city = itemView.findViewById(R.id.tv_bp_city);
			comment = itemView.findViewById(R.id.tv_bp_comment);
			btnMore = itemView.findViewById(R.id.btn_bp_more);
		}
	}
}
