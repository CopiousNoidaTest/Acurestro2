package com.acural.acurestro.UI;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.R;
import com.acural.acurestro.adapter.NewTableAdapterDetail;

import java.util.Collections;

public class NewTableDetailActivity extends AppCompatActivity {

    RecyclerView rvDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_table_detail);
        LinearLayout mainContent1 = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(mainContent1, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {

                Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());

                int bottomPadding = Math.max(systemBarsInsets.bottom, imeInsets.bottom);

                v.setPadding(
                        systemBarsInsets.left,
                        systemBarsInsets.top,
                        systemBarsInsets.right,
                        bottomPadding
                );

                return WindowInsetsCompat.CONSUMED;
            }
        });
        int tableId = getIntent().getIntExtra("SELECTED_TABLE_ID", -1);

//        rvDetails = findViewById(R.id.rvNewTableDetail);
//        rvDetails.setLayoutManager(new GridLayoutManager(this, 2));
//
//        NewTableAdapterDetail adapter =
//                new NewTableAdapterDetail(this, Collections.singletonList(tableId));
//
//        rvDetails.setAdapter(adapter);




        rvDetails = findViewById(R.id.rvNewTableDetail);

// 🔥 Detect phone vs tablet
        boolean isPhone =
                getResources().getConfiguration().smallestScreenWidthDp < 600;

        if (isPhone) {
            // 📱 PHONE → single centered card
            rvDetails.setLayoutManager(new GridLayoutManager(this, 1));
        } else {
            // 📲 TABLET → 2 column grid (NO CHANGE)
            rvDetails.setLayoutManager(new GridLayoutManager(this, 2));
        }

        NewTableAdapterDetail adapter =
                new NewTableAdapterDetail(this, Collections.singletonList(tableId));

        rvDetails.setAdapter(adapter);

    }
}
