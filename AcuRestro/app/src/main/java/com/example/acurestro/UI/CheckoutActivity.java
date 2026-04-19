package com.example.acurestro.UI;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.example.acurestro.DatabaseHelper;
import com.example.acurestro.R;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckoutActivity extends AppCompatActivity {
//correct
    TextView checkoutTotal, subTotal, tvdiscountAmt;
    EditText discountAmt, phoneNo;
    private Button btnTakeAway, btnDineIn, upi, online, swiggy, zomato, cash, card, magicpin, split, wallet, Continue, partialAmount;
    Button five, ten, fifteen, twenty, twentyFive, thirty, custom;
    CardView close;
    RadioButton percentage, amountDiscount;
    private Button selectedOrderType = null;
    private Button selectedPaymentMethod = null;
    private double totalPrice = 0.0;
    private Map<Integer, String[]> selectedProducts = new HashMap<>();

    // ✅ Database Helper ka Instance
    DatabaseHelper databaseHelper;

    // ✅ Currency Formatter with commas
    private final DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        Continue = findViewById(R.id.btnContinue);
        subTotal = findViewById(R.id.tvSubTotal);
        checkoutTotal = findViewById(R.id.tvCheckTotal);
        tvdiscountAmt = findViewById(R.id.tvDiscount);
        discountAmt = findViewById(R.id.edtdiscountAmount);
        percentage = findViewById(R.id.rbtnPercentage);
        amountDiscount = findViewById(R.id.rbtnAmount);
        partialAmount = findViewById(R.id.btnPartialAmount);

        btnTakeAway = findViewById(R.id.btnTakeAway);
        btnDineIn = findViewById(R.id.btnDineIn);
        upi = findViewById(R.id.btnUPI);
        online = findViewById(R.id.btnOnline);
        swiggy = findViewById(R.id.btnSwiggy);
        zomato = findViewById(R.id.btnZomato);
        cash = findViewById(R.id.btnCash);
        card = findViewById(R.id.btnCard);
        magicpin = findViewById(R.id.btnMagicPin);
        split = findViewById(R.id.btnSplit);
        wallet = findViewById(R.id.btnWallet);
        close= findViewById(R.id.cardClose);
        five = findViewById(R.id.btn5);
        ten = findViewById(R.id.btn10);
        fifteen = findViewById(R.id.btn15);
        twenty = findViewById(R.id.btn20);
        twentyFive = findViewById(R.id.btn25);
        thirty = findViewById(R.id.btn30);
        custom = findViewById(R.id.btnCustom);

        databaseHelper = new DatabaseHelper(this);

        handlePendingOrderData();

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // ✅ Receiving data from CartActivity
        if (getIntent().getSerializableExtra("selectedProducts") != null) {
            selectedProducts = (Map<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");
        }

        // ✅ Safely parse received total price
        String receivedTotalPrice = getIntent().getStringExtra("totalPrice");
        if (receivedTotalPrice != null) {
            totalPrice = parseCurrency(receivedTotalPrice);
            subTotal.setText("₹" + currencyFormat.format(totalPrice)); // Display with ₹ and commas
            checkoutTotal.setText("₹" + currencyFormat.format(totalPrice)); // Display with ₹ and commas
        }

        Continue.setOnClickListener(v -> showCustomerDetailsDialog());


        percentage.setOnClickListener(v -> {
            findViewById(R.id.layoutPercentageOptions).setVisibility(View.VISIBLE);
            discountAmt.setVisibility(View.GONE);
        });

        amountDiscount.setOnClickListener(v -> {
            discountAmt.setVisibility(View.VISIBLE);
            findViewById(R.id.layoutPercentageOptions).setVisibility(View.GONE);
        });

        btnTakeAway.setOnClickListener(v -> selectOrderType(btnTakeAway));
        btnDineIn.setOnClickListener(v -> selectOrderType(btnDineIn));

        upi.setOnClickListener(v -> selectPaymentMethod(upi));
        online.setOnClickListener(v -> selectPaymentMethod(online));
        swiggy.setOnClickListener(v -> selectPaymentMethod(swiggy));
        zomato.setOnClickListener(v -> selectPaymentMethod(zomato));
        cash.setOnClickListener(v -> selectPaymentMethod(cash));
        card.setOnClickListener(v -> selectPaymentMethod(card));
        magicpin.setOnClickListener(v -> selectPaymentMethod(magicpin));
        split.setOnClickListener(v -> selectPaymentMethod(split));
        wallet.setOnClickListener(v -> selectPaymentMethod(wallet));

        // ✅ Continue Button Click with Conditions
        Continue.setOnClickListener(v -> {
            phoneNo = findViewById(R.id.etPhone);
            if (selectedOrderType == null) {
                Toast.makeText(this, "Please select Dine-In or Takeaway", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedPaymentMethod == null) {
                Toast.makeText(this, "Please select a Payment Method", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ If both conditions pass, open the dialog
            showCustomerDetailsDialog();
        });

        partialAmount.setOnClickListener(v -> showPartialPaymentDialog());

        setDiscountButtonListener(five, 5);
        setDiscountButtonListener(ten, 10);
        setDiscountButtonListener(fifteen, 15);
        setDiscountButtonListener(twenty, 20);
        setDiscountButtonListener(twentyFive, 25);
        setDiscountButtonListener(thirty, 30);

        custom.setOnClickListener(v -> {
            String customDiscount = discountAmt.getText().toString();
            if (!customDiscount.isEmpty()) {
                applyPercentageDiscount(Double.parseDouble(customDiscount));
            }
        });

        discountAmt.setOnEditorActionListener((v, actionId, event) -> {
            String enteredAmount = discountAmt.getText().toString();
            if (!enteredAmount.isEmpty()) {
                applyAmountDiscount(Double.parseDouble(enteredAmount));
            }
            return true;
        });

        // ✅ Listen to changes in discountAmt EditText
        discountAmt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                applyAmountDiscount();
            }
        });

        partialAmount.setOnClickListener(v -> showPartialPaymentDialog());
        custom.setOnClickListener(v -> showCustomDiscountDialog());
    }



    private void handlePendingOrderData() {
        SharedPreferences sharedPreferences = getSharedPreferences("OrderPrefs", MODE_PRIVATE);
        boolean isFromPending = sharedPreferences.getBoolean("FROM_PENDING", false);

        if (isFromPending) {
            String totalAmount = sharedPreferences.getString("TOTAL_AMOUNT", "");

            if (totalAmount != null && !totalAmount.isEmpty()) {
                totalPrice = parseCurrency(totalAmount);
                subTotal.setText("₹" + currencyFormat.format(totalPrice));
                checkoutTotal.setText("₹" + currencyFormat.format(totalPrice));
            }

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("FROM_PENDING", false);
            editor.apply();
        }
    }


    private void showCustomDiscountDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialogue_custom_percentage, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        EditText edtCustomDiscount = dialogView.findViewById(R.id.edtCustomDiscount);
        Button btnApplyCustomDiscount = dialogView.findViewById(R.id.btnApplyCustomDiscount);

        btnApplyCustomDiscount.setOnClickListener(v -> {
            String discountText = edtCustomDiscount.getText().toString().trim();

            if (!discountText.isEmpty()) {
                try {
                    double customPercentage = Double.parseDouble(discountText);

                    if (customPercentage < 0 || customPercentage > 100) {
                        edtCustomDiscount.setError("Enter a valid percentage (0-100)");
                        return;
                    }

                    applyPercentageDiscount(customPercentage); // ✅ Custom discount apply karega
                    dialog.dismiss();
                } catch (NumberFormatException e) {
                    edtCustomDiscount.setError("Invalid percentage");
                }
            } else {
                edtCustomDiscount.setError("Enter a discount percentage");
            }
        });
    }

    // ✅ Apply Discount on Amount Input
    private void applyAmountDiscount() {
        String enteredAmount = discountAmt.getText().toString().trim();

        if (!enteredAmount.isEmpty()) {
            try {
                double discountValue = Double.parseDouble(enteredAmount);

                if (discountValue < 0) {
                    discountAmt.setError("Discount cannot be negative");
                    return;
                }

                double newTotal = totalPrice - discountValue;
                if (newTotal < 0) newTotal = 0;

                checkoutTotal.setText("₹" + currencyFormat.format(newTotal)); // Display with ₹ and commas
                tvdiscountAmt.setText("₹" + currencyFormat.format(discountValue)); // Display with ₹ and commas

            } catch (NumberFormatException e) {
                discountAmt.setError("Invalid amount");
            }
        } else {
            tvdiscountAmt.setText("₹" + currencyFormat.format(0)); // Display with ₹ and commas
            checkoutTotal.setText("₹" + currencyFormat.format(totalPrice)); // Display with ₹ and commas
        }
    }


    // ✅ Function to remove ₹ symbol and parse the numeric value safely
    private double parseCurrency(String price) {
        try {
            return Double.parseDouble(price.replaceAll("[^\\d.]", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }



    private void setDiscountButtonListener(Button button, double percentage) {
        button.setOnClickListener(v -> applyPercentageDiscount(percentage));
    }

    private void applyPercentageDiscount(double percentage) {
        double discount = (totalPrice * percentage) / 100;
        double newTotal = totalPrice - discount;
        checkoutTotal.setText("₹" + currencyFormat.format(newTotal)); // Display with ₹ and commas
        tvdiscountAmt.setText("₹" + currencyFormat.format(discount)); // Display with ₹ and commas
    }

    private void applyAmountDiscount(double amount) {
        double newTotal = totalPrice - amount;
        if (newTotal < 0) newTotal = 0;
        checkoutTotal.setText("₹" + currencyFormat.format(newTotal)); // Display with ₹ and commas
        tvdiscountAmt.setText("₹" + currencyFormat.format(amount)); // Display with ₹ and commas
    }


    public void showCustomerDetailsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_customer_details, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();

        // **Initialize Views**
        ImageView btnClose = dialogView.findViewById(R.id.btnClose);
        EditText name = dialogView.findViewById(R.id.etName);
        EditText phone = dialogView.findViewById(R.id.etPhone);
        EditText searchBox = dialogView.findViewById(R.id.etSearchPhone);
        Button completeCheckout = dialogView.findViewById(R.id.btnCompleteCheckout);
        Button skip = dialogView.findViewById(R.id.btnSkip);
        ListView listView = dialogView.findViewById(R.id.listView);

        // **Database Helper**
        DatabaseHelper dbHelper = new DatabaseHelper(dialogView.getContext());

        // **List for Storing Filtered Data**
        List<String[]> customers = new ArrayList<>();
        List<String> customerPhones = new ArrayList<>();

        // **ListView Adapter**
        ArrayAdapter<String> adapter = new ArrayAdapter<>(dialogView.getContext(), android.R.layout.simple_list_item_1, customerPhones);
        listView.setAdapter(adapter);
        listView.setVisibility(View.GONE); // Initially hide ListView

        // **Search Functionality**
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();

                if (!query.isEmpty()) {
                    customers.clear();
                    customerPhones.clear();
                    customers.addAll(dbHelper.getFilteredCustomers(query));

                    for (String[] customer : customers) {
                        customerPhones.add(customer[1]); // Adding phone numbers
                    }

                    adapter.notifyDataSetChanged();

                    // **Show ListView only when data is available**
                    if (!customerPhones.isEmpty()) {
                        listView.setVisibility(View.VISIBLE);
                    } else {
                        listView.setVisibility(View.GONE);
                    }
                } else {
                    listView.setVisibility(View.GONE);
                }
            }

            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });

        // **On Item Click -> Set Data in EditText**
        listView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedPhone = adapter.getItem(position);

            for (String[] customer : customers) {
                if (customer[1].equals(selectedPhone)) {
                    name.setText(customer[0]);  // ✅ Auto-fill Name
                    phone.setText(customer[1]); // ✅ Auto-fill Phone
                    break;
                }
            }

            // **Hide ListView After Selection**
            listView.setVisibility(View.GONE);
        });

        // **Close Dialog on Close Button Click**
        btnClose.setOnClickListener(v -> dialog.dismiss());

        // **Handle "Complete Checkout" Click**
        completeCheckout.setOnClickListener(v -> {
            String customerName = name.getText().toString().trim();
            String customerPhone = phone.getText().toString().trim();

            if (customerName.isEmpty()) {
                Toast.makeText(dialogView.getContext(), "Please enter customer name", Toast.LENGTH_SHORT).show();
            } else if (customerPhone.isEmpty()) {
                Toast.makeText(dialogView.getContext(), "Please enter customer phone number", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.insertCustomer(customerName, customerPhone);
                Toast.makeText(dialogView.getContext(), "Customer Saved Successfully", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(dialogView.getContext(), ReciptActivity.class);
                intent.putExtra("customerName", customerName);
                intent.putExtra("customerPhone", customerPhone);
                intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
                intent.putExtra("paymentMethod", selectedPaymentMethod.getText().toString());
                intent.putExtra("checkoutTotal", checkoutTotal.getText().toString());
                dialogView.getContext().startActivity(intent);
                dialog.dismiss();
            }
        });

        // **Handle "Skip" Click**
        skip.setOnClickListener(v -> {
            Intent intent = new Intent(dialogView.getContext(), ReciptActivity.class);
            intent.putExtra("customerName", name.getText().toString().trim());
            intent.putExtra("customerPhone", phone.getText().toString().trim());
            intent.putExtra("selectedProducts", (HashMap<Integer, String[]>) selectedProducts);
            intent.putExtra("paymentMethod", selectedPaymentMethod.getText().toString());
            intent.putExtra("checkoutTotal", checkoutTotal.getText().toString());
            dialogView.getContext().startActivity(intent);
            dialog.dismiss();
        });
    }

    private void selectOrderType(Button selectedButton) {
        if (selectedOrderType != null) {
            resetButtonUI(selectedOrderType);
        }
        selectedOrderType = selectedButton;
        applySelectedUI(selectedOrderType);
    }

    private void selectPaymentMethod(Button selectedButton) {
        if (selectedPaymentMethod != null) {
            resetButtonUI(selectedPaymentMethod);
        }
        selectedPaymentMethod = selectedButton;
        applySelectedUI(selectedPaymentMethod);
    }

    private void applySelectedUI(Button button) {
        button.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.darkGreen));
        button.setTextColor(Color.WHITE);
    }

    private void resetButtonUI(Button button) {
        button.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.white));
        button.setTextColor(Color.BLACK);
    }

    public void showPartialPaymentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.partial_payment_dialog, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        // Find Views
        Button btnSubmit = dialogView.findViewById(R.id.btnpartialSubmit);
        TextView totalAmount = dialogView.findViewById(R.id.btnTotalAmount);
        EditText etAmount = dialogView.findViewById(R.id.edtAmount);

        totalAmount.setText("₹" + currencyFormat.format(totalPrice)); // Display with ₹ and commas

        // Handle Submit Click
        btnSubmit.setOnClickListener(v -> {
            String enteredAmount = etAmount.getText().toString().trim();
            if (!enteredAmount.isEmpty()) {
                Toast.makeText(this, "Partial Amount: ₹" + enteredAmount, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                etAmount.setError("Please enter amount");
            }
        });
    }

}