package com.acural.acurestro.UI;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adapter.SearchAdapter;
import com.acural.acurestro.model.ProductResponseSearch;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchProductActivity extends AppCompatActivity {

    private EditText etSearch;
    private RecyclerView rvSearchResults;
    private ImageView ivBack, ivClear;
    private SearchAdapter searchAdapter;
    private List<ProductResponseSearch> allProducts = new ArrayList<>();
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_OUTLET_ID = "outlet_id";

    private Handler searchHandler = new Handler();
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_product);

        etSearch = findViewById(R.id.etSearch);
        rvSearchResults = findViewById(R.id.rvSearchResults);
        ivBack = findViewById(R.id.ivBack);
        ivClear = findViewById(R.id.ivClear);


        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        searchAdapter = new SearchAdapter(allProducts);

        rvSearchResults.setAdapter(searchAdapter);

        ivBack.setOnClickListener(v -> finish());
        ivClear.setOnClickListener(v -> etSearch.setText(""));

        // ✅ Remove initial API call
        // ✅ Add TextWatcher with debounce
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }

                searchRunnable = () -> {
                    String query = s.toString().trim();
                    if (!query.isEmpty()) {
                        fetchProductsFromAPI(query);
                    } else {
                        allProducts.clear();
                        searchAdapter.notifyDataSetChanged(); // ✅ Clear list if search empty
                    }
                };

                searchHandler.postDelayed(searchRunnable, 500); // ✅ Debounce 500ms
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchProductsFromAPI(String query) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String outletId = prefs.getString(KEY_OUTLET_ID, "");

        Log.d("SearchAPI", "Fetching products for query: " + query);

        Call<List<ProductResponseSearch>> call = RetrofitClient.getApiService().getAllProductSearch(outletId, query);
        Log.d("SearchAPI", "Request URL: " + call.request().url());

        call.enqueue(new Callback<List<ProductResponseSearch>>() {
            @Override
            public void onResponse(Call<List<ProductResponseSearch>> call, Response<List<ProductResponseSearch>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allProducts.clear();
                    allProducts.addAll(response.body()); // ✅ Directly add response list

                    searchAdapter.notifyDataSetChanged();

                    Log.d("SearchAPI", "Total Products: " + allProducts.size());
                    for (ProductResponseSearch product : allProducts) {
                        Log.d("SearchAPI", "Product: " + product.getName() + " | Price: " + product.getMrp() + " | ID: " + product.getProductId());
                    }
                } else {
                    Log.e("SearchAPI", "Response Failed. Code: " + response.code() + " | Message: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<ProductResponseSearch>> call, Throwable t) {
                Log.e("SearchAPI", "API Call Failed: " + t.getMessage(), t);
                Toast.makeText(SearchProductActivity.this, "Failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


}
