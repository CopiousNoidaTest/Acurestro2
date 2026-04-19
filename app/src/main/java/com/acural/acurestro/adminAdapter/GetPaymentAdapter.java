package com.acural.acurestro.adminAdapter;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminModel.PaymentDeleteResponse;
import com.acural.acurestro.adminModel.PaymentGetResponse;
import com.acural.acurestro.adminModel.PaymentUpdateResponse;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GetPaymentAdapter extends RecyclerView.Adapter<GetPaymentAdapter.PaymentViewHolder> {

    private List<PaymentGetResponse.Datum> paymentList;

    public GetPaymentAdapter(List<PaymentGetResponse.Datum> paymentList) {
        this.paymentList = paymentList;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_get_payment, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        PaymentGetResponse.Datum item = paymentList.get(position);
        holder.paymentType.setText(item.getName());

        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();

            // Dialog show
            Dialog dialog = new Dialog(context);
            dialog.setContentView(R.layout.modify_payment_type);
            dialog.setCancelable(true);

            // Show dialog first to access window
            dialog.show();

            // 👇 After showing dialog, set width to 90% of screen width
            Window window = dialog.getWindow();
            if (window != null) {
                DisplayMetrics metrics = new DisplayMetrics();
                ((Activity) context).getWindowManager().getDefaultDisplay().getMetrics(metrics);
                int width = (int) (metrics.widthPixels * 0.90);  // 90% of screen width
                window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                window.setBackgroundDrawableResource(android.R.color.transparent);
            }

            TextInputEditText updatedingPaymentType = dialog.findViewById(R.id.edtPaymentType);
            Button updatePayType = dialog.findViewById(R.id.btnPaymentUpdate);
            Button DeletePayType = dialog.findViewById(R.id.btnPaymentDelete);
            LinearLayout closeDialog = dialog.findViewById(R.id.closeDialog);

            // Set old name
            updatedingPaymentType.setText(item.getName());

            // Close icon click
            closeDialog.setOnClickListener(view -> dialog.dismiss());

            // Update button click
            updatePayType.setOnClickListener(view -> {
                String updatedName = updatedingPaymentType.getText().toString().trim();

                if (updatedName.isEmpty()) {
                    updatedingPaymentType.setError("Enter valid name");
                    return;
                }

                Log.d("UpdatePayment", "Updating ID: " + item.getId() + " with name: " + updatedName);

                ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);

                Call<PaymentUpdateResponse> call = apiInterface.updatePaymentType(item.getId(), updatedName);

                call.enqueue(new Callback<PaymentUpdateResponse>() {
                    @Override
                    public void onResponse(Call<PaymentUpdateResponse> call, Response<PaymentUpdateResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            PaymentUpdateResponse updateResponse = response.body();

                            Log.d("UpdatePayment", "Success: " + updateResponse.getMessage());
                            Toast.makeText(context, updateResponse.getMessage(), Toast.LENGTH_SHORT).show();

                            // Local update
                            item.setName(updatedName);
                            notifyItemChanged(holder.getAdapterPosition());

                            dialog.dismiss();
                        } else {
                            Log.e("UpdatePayment", "Failed response: " + response.code());
                            Toast.makeText(context, "Update failed!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<PaymentUpdateResponse> call, Throwable t) {
                        Log.e("UpdatePayment", "Network error: " + t.getMessage(), t);
                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            });

            DeletePayType.setOnClickListener(view -> {
                ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);

                int paymentId = item.getId();  // jis ID ko delete karna hai

                Log.d("DeletePayment", "Deleting ID: " + paymentId);

                Call<PaymentDeleteResponse> deleteCall = apiInterface.deletePayType(paymentId);

                deleteCall.enqueue(new Callback<PaymentDeleteResponse>() {
                    @Override
                    public void onResponse(Call<PaymentDeleteResponse> call, Response<PaymentDeleteResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            PaymentDeleteResponse deleteResponse = response.body();

                            Log.d("DeletePayment", "Success: " + deleteResponse.getMessage());
                            Toast.makeText(context, deleteResponse.getMessage(), Toast.LENGTH_SHORT).show();

                            // RecyclerView se item hatao
                            paymentList.remove(holder.getAdapterPosition());
                            notifyItemRemoved(holder.getAdapterPosition());
                            notifyItemRangeChanged(holder.getAdapterPosition(), paymentList.size());

                            dialog.dismiss();
                        } else {
                            Log.e("DeletePayment", "Failed response: " + response.code());
                            Toast.makeText(context, "Delete failed!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<PaymentDeleteResponse> call, Throwable t) {
                        Log.e("DeletePayment", "Network error: " + t.getMessage(), t);
                        Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            });

            dialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    public static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView paymentType;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            paymentType = itemView.findViewById(R.id.tvPaymentType);
        }
    }
}
