package com.acural.acurestro.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.PaymentGetResponse;

import java.util.List;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder> {

    private Context context;
    private List<PaymentGetResponse.Datum> paymentList;
    private OnItemClickListener listener;
    private int selectedPosition = -1;  // <- add this

    public interface OnItemClickListener {
        void onItemClick(PaymentGetResponse.Datum payment);
    }

    public PaymentAdapter(Context context, List<PaymentGetResponse.Datum> paymentList, OnItemClickListener listener) {
        this.context = context;
        this.paymentList = paymentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        PaymentGetResponse.Datum payment = paymentList.get(position);
        holder.button.setText(payment.getName());

        // 3 colors to use instead of darkGreen
        int[] selectedColors = new int[] {
                R.color.payment_color_3,
                R.color.payment_color_2,
                R.color.test2
        };

        if (position == selectedPosition) {
            // Cycle through selected colors
            int selectedColorResId = selectedColors[position % selectedColors.length];
            holder.button.setBackgroundTintList(ContextCompat.getColorStateList(context, selectedColorResId));
            holder.button.setTextColor(ContextCompat.getColor(context, R.color.white));
        } else {
            // Default look for unselected buttons
            holder.button.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.white));
            holder.button.setTextColor(ContextCompat.getColor(context, R.color.black));
        }

        holder.button.setOnClickListener(v -> {
            selectedPosition = holder.getAdapterPosition(); // always safe way
            notifyDataSetChanged(); // refresh view
            listener.onItemClick(payment);
        });
    }


    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    public PaymentGetResponse.Datum getSelectedPayment() {
        if (selectedPosition >= 0 && selectedPosition < paymentList.size()) {
            return paymentList.get(selectedPosition);
        }
        return null;
    }

    public void setSelectedPayment(PaymentGetResponse.Datum payment) {
        for (int i = 0; i < paymentList.size(); i++) {
            if (paymentList.get(i).getId() == payment.getId()) {
                selectedPosition = i;
                notifyDataSetChanged();
                break;
            }
        }
    }


    static class PaymentViewHolder extends RecyclerView.ViewHolder {
        AppCompatButton button;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            button = itemView.findViewById(R.id.button);
        }
    }
}
