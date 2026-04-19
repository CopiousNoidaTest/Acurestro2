package com.acural.acurestro.adminAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.model.CouponResponse;

import java.util.List;

public class CouponAdapter extends RecyclerView.Adapter<CouponAdapter.CouponViewHolder> {

    private List<CouponResponse.Datum> couponList;
    private OnCouponClickListener listener;

    public interface OnCouponClickListener {
        void onCouponClick(CouponResponse.Datum coupon);
    }

    public CouponAdapter(List<CouponResponse.Datum> couponList, OnCouponClickListener listener) {
        this.couponList = couponList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CouponViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_get_coupon, parent, false);
        return new CouponViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CouponViewHolder holder, int position) {
        CouponResponse.Datum coupon = couponList.get(position);
        holder.couponCode.setText(coupon.getCouponCode());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCouponClick(coupon);
        });
    }

    @Override
    public int getItemCount() {
        return couponList != null ? couponList.size() : 0;
    }

    public static class CouponViewHolder extends RecyclerView.ViewHolder {
        TextView couponCode;

        public CouponViewHolder(@NonNull View itemView) {
            super(itemView);
            couponCode = itemView.findViewById(R.id.tvCouponName);
        }
    }
}
