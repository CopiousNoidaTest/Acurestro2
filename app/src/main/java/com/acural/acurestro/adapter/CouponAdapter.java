package com.acural.acurestro.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.CouponResponse;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.List;

public class CouponAdapter extends RecyclerView.Adapter<CouponAdapter.CouponViewHolder> {

    private List<CouponResponse.Datum> couponList;
    private String selectedCouponCode;
    private OnCouponSelectedListener listener;

    public CouponAdapter(List<CouponResponse.Datum> couponList, int selectedPosition, OnCouponSelectedListener listener) {
        this.couponList = couponList;
        this.listener = listener;

        if (selectedPosition >= 0 && selectedPosition < couponList.size()) {
            this.selectedCouponCode = couponList.get(selectedPosition).getCouponCode();
        } else {
            this.selectedCouponCode = null;
        }
    }

    @NonNull
    @Override
    public CouponViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_coupon, parent, false);
        return new CouponViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CouponViewHolder holder, int position) {
        CouponResponse.Datum item = couponList.get(position);

        holder.couponCode.setText(item.getCouponCode());

        String discountText;
        if ("fixed".equalsIgnoreCase(item.getCouponType())) {
            discountText = "₹" + item.getFixedDiscount();
            holder.savings.setText("Save up to " + discountText);
        } else if ("percentage".equalsIgnoreCase(item.getCouponType())) {
            discountText = item.getDiscountPercentage() + "%";
            holder.savings.setText("Save up to " + discountText);
        } else {
            discountText = "Special Offer";
            holder.savings.setText(discountText);
        }

        holder.description.setText(item.getDescription());
        holder.expiryDate.setText("Expires on: " + item.getOfferExpiry());

        // Set checkbox checked only if coupon code matches selectedCouponCode
        holder.checkBox.setChecked(item.getCouponCode().equals(selectedCouponCode));

        holder.checkBox.setOnClickListener(v -> {
            if (!item.getCouponCode().equals(selectedCouponCode)) {
                selectedCouponCode = item.getCouponCode();
                notifyDataSetChanged();

                if (listener != null) {
                    listener.onCouponSelected(discountText);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return couponList.size();
    }

    public class CouponViewHolder extends RecyclerView.ViewHolder {
        TextView couponCode, savings, description, expiryDate;
        MaterialCheckBox checkBox;

        public CouponViewHolder(@NonNull View itemView) {
            super(itemView);
            couponCode = itemView.findViewById(R.id.tvCouponCode);
            savings = itemView.findViewById(R.id.tvSavings);
            description = itemView.findViewById(R.id.tvDescription);
            expiryDate = itemView.findViewById(R.id.tvExpiry);
            checkBox = itemView.findViewById(R.id.tvCheckbox);
        }
    }

    public interface OnCouponSelectedListener {
        void onCouponSelected(String discountText);
    }

    public int getSelectedPosition() {
        for (int i = 0; i < couponList.size(); i++) {
            if (couponList.get(i).getCouponCode().equals(selectedCouponCode)) {
                return i;
            }
        }
        return 0; // default
    }

    public CouponResponse.Datum getSelectedCoupon() {
        for (CouponResponse.Datum item : couponList) {
            if (item.getCouponCode().equals(selectedCouponCode)) {
                return item;
            }
        }
        return null;
    }

    public void updateList(List<CouponResponse.Datum> newList) {
        this.couponList = newList;
        notifyDataSetChanged();
    }
}
