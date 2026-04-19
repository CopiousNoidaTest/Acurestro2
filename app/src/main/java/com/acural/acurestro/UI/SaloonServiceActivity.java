package com.acural.acurestro.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adapter.SaloonAdapter;

import java.util.HashMap;

public class SaloonServiceActivity extends AppCompatActivity {

    RecyclerView saloon;
    ImageView back;
    Button backSaloon, next;
 
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saloon_service);

        saloon = findViewById(R.id.recyclerSaloon);
        backSaloon= findViewById(R.id.btnBack);
        back= findViewById(R.id.imgSaloonBack);
        next= findViewById(R.id.btnNext);

        // ✅ Get selectedProducts from intent
        HashMap<Integer, String[]> selectedProducts =
                (HashMap<Integer, String[]>) getIntent().getSerializableExtra("selectedProducts");

        // ✅ Setup adapter
        if (selectedProducts != null && !selectedProducts.isEmpty()) {
            SaloonAdapter adapter = new SaloonAdapter(this, selectedProducts);
            saloon.setLayoutManager(new LinearLayoutManager(this));
            saloon.setAdapter(adapter);
        }

        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent= new Intent(SaloonServiceActivity.this, ReciptActivity.class);
                startActivity(intent);

            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               onBackPressed();
            }
        });
    }

}
