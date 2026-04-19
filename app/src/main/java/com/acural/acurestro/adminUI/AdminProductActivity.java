package com.acural.acurestro.adminUI;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.acural.acurestro.Api.ApiInterface;
import com.acural.acurestro.Api.RetrofitClient;
import com.acural.acurestro.R;
import com.acural.acurestro.adminAdapter.AdminProductAdapter;
import com.acural.acurestro.adminModel.AdminProductResponse;
import com.acural.acurestro.adminModel.CreateSubCategoryResponse;
import com.acural.acurestro.model.CategoriesResponse;
import com.acural.acurestro.model.ProductResponse;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminProductActivity extends AppCompatActivity {

    Button addItems;
    ImageView backButtonProduct;
    RecyclerView itemsProducts;
    AdminProductAdapter adapter;
    List<CreateSubCategoryResponse> subCategoryList;
    TextInputEditText selectedImageEditText;
    ImageView imgPreview; // <-- ADD THIS LINE
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private Uri selectedImageUri;
    private ApiInterface apiService;
    private static final String PREFS_NAME = "AppPrefs";
    public static final String KEY_ADMIN_ID = "admin_id";
    private ActivityResultLauncher<PickVisualMediaRequest> pickMedia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_product);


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


//        imagePickerLauncher = registerForActivityResult(
//                new ActivityResultContracts.StartActivityForResult(),
//                result -> {
//                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
//                        selectedImageUri = result.getData().getData();
//                        if (selectedImageEditText != null && selectedImageUri != null) {
//                            selectedImageEditText.setText(selectedImageUri.toString());
//                            imgPreview.setImageURI(selectedImageUri); // ✅ SHOW THUMBNAIL
//                        }
//                    }
//                }
//        );


        pickMedia =
                registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                        uri -> {
                            if (uri != null) {
                                selectedImageUri = uri;
                                if (selectedImageEditText != null) {
                                    selectedImageEditText.setText(uri.toString());
                                }
                                imgPreview.setImageURI(uri);
                            }
                        });

        addItems = findViewById(R.id.btn_add_item);
        itemsProducts = findViewById(R.id.recyclerViewItems);
        backButtonProduct = findViewById(R.id.imgProductsBack);
        apiService = RetrofitClient.getClient().create(ApiInterface.class);

        // Initialize with empty list
        subCategoryList = new ArrayList<>();

        // RecyclerView setup - MUST HAPPEN BEFORE API CALL
        itemsProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProductAdapter(this, subCategoryList);
        itemsProducts.setAdapter(adapter);

        addItems.setOnClickListener(v -> showAddItemsProductsDialog());

        backButtonProduct.setOnClickListener(v -> onBackPressed());

        // Get adminId from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminIdStr = prefs.getString(KEY_ADMIN_ID, "-1");
        int adminId = Integer.parseInt(adminIdStr);

        if (adminId == -1) {
            Toast.makeText(this, "Admin ID not found. Please login again.", Toast.LENGTH_SHORT).show();
        } else {
            fetchSubCategoriesAdminIdFromApi(adminId);
        }
    }


    private void showAddItemsProductsDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.activity_add_item);

        if (dialog.getWindow() !=null) {
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        dialog.show();

        ImageView btnItemClose = dialog.findViewById(R.id.btnItemClose);
        btnItemClose.setOnClickListener(v -> dialog.dismiss());

        TextInputEditText itemsNamee = dialog.findViewById(R.id.etItemName);
        TextInputEditText itemChildPrice = dialog.findViewById(R.id.etMRP);
        TextInputEditText subItems = dialog.findViewById(R.id.etSelectedSubCat);
        TextInputEditText costPrice = dialog.findViewById(R.id.etCostingPrice);
        TextInputEditText barCode = dialog.findViewById(R.id.etBarcode);
        TextInputEditText GST = dialog.findViewById(R.id.etGST);
        TextInputEditText productImage = dialog.findViewById(R.id.etImage);
        TextInputEditText gstType = dialog.findViewById(R.id.etGSTtYPE);
        TextInputEditText etDescription = dialog.findViewById(R.id.etDescription);
        selectedImageEditText = productImage; // so you can access in result callback
        imgPreview = dialog.findViewById(R.id.imgPreview);
        Button addItem = dialog.findViewById(R.id.btnAddItem);

        // Disable editing for subcategory field
        subItems.setFocusable(false);
        subItems.setCursorVisible(false);
        subItems.setKeyListener(null);

        // Set first subcategory by default
        if (!subCategoryList.isEmpty()) {
            subItems.setText(subCategoryList.get(0).getData().getName());
        }

        // Show subcategory dialog on click
        subItems.setOnClickListener(v -> showSubCategoryDialog(subItems));

        etDescription.setFocusable(false);
        etDescription.setCursorVisible(false);
        etDescription.setKeyListener(null);

        etDescription.setOnClickListener(v -> {
            String[] unitTypes = {"Piece", "Weight"};

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Select Unit Type");
            builder.setItems(unitTypes, (dialogInterface, which) -> {
                etDescription.setText(unitTypes[which]);
                dialogInterface.dismiss();
            });

            builder.show();
        });


//        productImage.setFocusable(false);
//        productImage.setCursorVisible(false);
//        productImage.setKeyListener(null);
//
//        productImage.setOnClickListener(v -> {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
//                        != PackageManager.PERMISSION_GRANTED) {
//                    ActivityCompat.requestPermissions(this,
//                            new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 1001);
//                } else {
//                    openGallery(); // custom method to launch image picker
//                }
//            } else {
//                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
//                        != PackageManager.PERMISSION_GRANTED) {
//                    ActivityCompat.requestPermissions(this,
//                            new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1002);
//                } else {
//                    openGallery(); // custom method
//                }
//            }
//        });



        productImage.setFocusable(false);
        productImage.setCursorVisible(false);
        productImage.setKeyListener(null);

        productImage.setOnClickListener(v -> {
            pickMedia.launch(
                    new PickVisualMediaRequest.Builder()
                            .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                            .build()
            );
        });

        addItem.setOnClickListener(v -> {
            String itemName = itemsNamee.getText().toString().trim();
            String itemPrice = itemChildPrice.getText().toString().trim();
            String selectedSubCategory = subItems.getText().toString().trim();
            String costingPrice = costPrice.getText().toString().trim();
            String barcodeValue = barCode.getText().toString().trim();
            String gstValue = GST.getText().toString().trim();
            String gstTypeValue = gstType.getText().toString().trim();
            String utType = etDescription.getText().toString().trim();

            if (utType.isEmpty()) {
                etDescription.setError("Enter Unit Type");
                return;
            }



            if (itemName.isEmpty()) {
                itemsNamee.setError("Enter Item Name");
                return;
            }
            if (itemPrice.isEmpty()) {
                itemChildPrice.setError("Enter Item Price");
                return;
            }
            if (costingPrice.isEmpty()) {
                costPrice.setError("Enter Cost Price");
                return;
            }
            if (barcodeValue.isEmpty()) {
                barCode.setError("Enter Barcode");
                return;
            }
            if (gstValue.isEmpty()) {
                GST.setError("Enter GST");
                return;
            }
            if (selectedSubCategory.isEmpty()) {
                Toast.makeText(this, "Please select a subcategory", Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
                return;
            }

            if (gstTypeValue.isEmpty()) {
                gstType.setError("Enter GST Type");
                return;
            }


            // Get subcategory object
            CreateSubCategoryResponse selectedSubCategoryObj = null;
            for (CreateSubCategoryResponse subCategory : subCategoryList) {
                if (subCategory.getData().getName().equals(selectedSubCategory)) {
                    selectedSubCategoryObj = subCategory;
                    break;
                }
            }

            if (selectedSubCategoryObj == null) {
                Toast.makeText(this, "SubCategory not found!", Toast.LENGTH_SHORT).show();
                return;
            }

            int subCategoryID = selectedSubCategoryObj.getData().getId();
            int finalCategoryID = selectedSubCategoryObj.getData().getCategoryId(); // 🎯 Direct from subcategory object


            saveItemToSubCategory(selectedSubCategory, itemName, itemPrice);
            dialog.dismiss();

            int price = Integer.parseInt(itemPrice);
            int basePrice = Integer.parseInt(costingPrice);
            int gst = Integer.parseInt(gstValue);

            // ✅ Use selected image URI string
            String imageUriStr = selectedImageUri.toString(); // 👍


            addProductToServer(itemName, finalCategoryID, subCategoryID, selectedImageUri, price, basePrice, gst, barcodeValue, price,gstTypeValue, utType,dialog);

        });
    }


    private void fetchSubCategoriesAdminIdFromApi(int adminId) {
        Log.d("SubCategoryAPI", "Calling API for adminId: " + adminId);

        Call<CategoriesResponse> call = apiService.categoryData(adminId);
        call.enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(Call<CategoriesResponse> call, Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<CategoriesResponse.Datum> categories = response.body().getData();
                    List<CreateSubCategoryResponse> allSubCategories = new ArrayList<>();

                    for (CategoriesResponse.Datum category : categories) {
                        List<CategoriesResponse.Datum.Subcategory> subCats = category.getSubcategories();

                        if (subCats != null && !subCats.isEmpty()) {
                            for (CategoriesResponse.Datum.Subcategory sub : subCats) {
                                Log.d("API_DATA", "Subcategory: " + sub.getName() + ", ID: " + sub.getId());

                                CreateSubCategoryResponse model = new CreateSubCategoryResponse();
                                CreateSubCategoryResponse.Data data = new CreateSubCategoryResponse.Data();

                                data.setId(sub.getId());
                                data.setName(sub.getName());
                                data.setCategoryId(sub.getCategoryId());
                                model.setData(data);

                                allSubCategories.add(model);
                            }
                        }
                    }

                    // Update the list and notify adapter
                    runOnUiThread(() -> {
                        subCategoryList.clear();
                        subCategoryList.addAll(allSubCategories);
                        adapter.updateList(subCategoryList); // Use the update method
                        Log.d("DATA_UPDATE", "List updated with " + subCategoryList.size() + " items");
                    });
                } else {
                    Log.e("API_ERROR", "Response unsuccessful: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<CategoriesResponse> call, Throwable t) {
                Log.e("API_FAILURE", "Error: " + t.getMessage());
                runOnUiThread(() ->
                        Toast.makeText(AdminProductActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show());
            }
        });
    }



    private void addProductToServer(String name, int categoryId, int subcategoryId, Uri imageUri, int mrp, int basePrice, int gst,
                                    String barcode, int sellingPrice,String gstType, String unitType,Dialog dialog) {
        ApiInterface apiService = RetrofitClient.getApiService();

        MultipartBody.Part imagePart = null;
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            byte[] imageBytes = getBytes(inputStream);
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageBytes);
            imagePart = MultipartBody.Part.createFormData("image", "product_image.jpg", requestFile);

            Log.d("DEBUG_IMAGE", "Image bytes: " + imageBytes.length);

            Log.d("API_REQUEST", "Image Size: " + imageBytes.length + " bytes");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Image error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        // Log the input data
        Log.d("API_REQUEST", "Name: " + name);
        Log.d("API_REQUEST", "Category ID: " + categoryId);
        Log.d("API_REQUEST", "Subcategory ID: " + subcategoryId);
        Log.d("API_REQUEST", "MRP: " + mrp);
        Log.d("API_REQUEST", "Base Price: " + basePrice);
        Log.d("API_REQUEST", "GST: " + gst);
        Log.d("API_REQUEST", "Barcode: " + barcode);
        Log.d("API_REQUEST", "Selling Price: " + sellingPrice);

        RequestBody nameBody = RequestBody.create(MediaType.parse("text/plain"), name);
        RequestBody categoryIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(categoryId));
        RequestBody subcategoryIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(subcategoryId));
        RequestBody mrpBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(mrp));
        RequestBody basePriceBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(basePrice));
        RequestBody gstBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(gst));
        RequestBody barcodeBody = RequestBody.create(MediaType.parse("text/plain"), barcode);
        RequestBody sellingPriceBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(sellingPrice));
        RequestBody gstTypeBody = RequestBody.create(MediaType.parse("text/plain"), gstType);
        RequestBody productUnitTypeBody = RequestBody.create(MediaType.parse("text/plain"), unitType);


        Call<AdminProductResponse> call = apiService.createItemAdminData(
                nameBody,
                categoryIdBody,
                subcategoryIdBody,
                imagePart,
                mrpBody,
                basePriceBody,
                gstBody,
                barcodeBody,
                sellingPriceBody,
                gstTypeBody,
                productUnitTypeBody
        );


        call.enqueue(new Callback<AdminProductResponse>() {
            @Override
            public void onResponse(Call<AdminProductResponse> call, Response<AdminProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(AdminProductActivity.this, "Product Added Successfully", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();

                    // 🔹 REFRESH product list for this subcategory
                    if (response.body().getData() != null) {
                        int subCategoryId = Integer.parseInt(response.body().getData().getSubcategoryId());
                        fetchProductsForSubCategory(subCategoryId);
                    }


                } else {
                    Toast.makeText(AdminProductActivity.this, "Failed to add product", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AdminProductResponse> call, Throwable t) {
                Toast.makeText(AdminProductActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

    }



    private void fetchProductsForSubCategory(int subCategoryId) {
        apiService.productAdminCategoryData(subCategoryId).enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ProductResponse.Datum> products = response.body().getData();
                    adapter.updateProductList(subCategoryId, products); // ✅ Refresh adapter
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                Log.e("API_FAILURE", t.getMessage());
            }
        });
    }



    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }



    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if ((requestCode == 1001 || requestCode == 1002) && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            Toast.makeText(this, "Permission denied to access images", Toast.LENGTH_SHORT).show();
        }
    }



    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];

        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }



    private void saveItemToSubCategory(String subCategory, String itemName, String itemPrice) {
        SharedPreferences prefs = getSharedPreferences("SubCategoryPrefs_Products", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();

        String json = prefs.getString(subCategory, null);
        Type type = new TypeToken<ArrayList<String>>() {}.getType();
        List<String> itemsList = gson.fromJson(json, type);

        if (itemsList == null) itemsList = new ArrayList<>();

        // ✅ Avoid duplicates
        String newItem = itemName + " - ₹" + itemPrice;
        if (!itemsList.contains(newItem)) itemsList.add(newItem);

        json = gson.toJson(itemsList);
        editor.putString(subCategory, json);
        editor.apply();
    }



    private List<CreateSubCategoryResponse> getItemsForSubCategory(String subCategory) {
        SharedPreferences prefs = getSharedPreferences("SubCategoryPrefs", MODE_PRIVATE);
        Gson gson = new Gson();
        String json = prefs.getString(subCategory, null);
        Type type = new TypeToken<ArrayList<String>>() {}.getType();
        List<CreateSubCategoryResponse> itemsList = gson.fromJson(json, type);

        if (itemsList == null) {
            itemsList = new ArrayList<>();
        }
        return itemsList;
    }


    private void showSubCategoryDialog(TextInputEditText subItems) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = LayoutInflater.from(this);
        View customView = inflater.inflate(R.layout.custom_dialog_subcategory, null);

        builder.setView(customView);
        AlertDialog dialog = builder.create();
        dialog.show();

        ListView listView = customView.findViewById(R.id.listViewSubCategory);
        ImageView btnClose = customView.findViewById(R.id.btnCloseDialog);

        // ✅ Extract only Subcategory Names
        List<String> subCategoryNames = new ArrayList<>();
        for (CreateSubCategoryResponse subCategory : subCategoryList) {
            subCategoryNames.add(subCategory.getData().getName());  // ✅ Extract Names
        }

        // ✅ Use String Adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subCategoryNames);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            subItems.setText(subCategoryNames.get(position)); // ✅ Corrected
            dialog.dismiss();
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());
    }


    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data from API when activity resumes
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String adminIdStr = prefs.getString(KEY_ADMIN_ID, "-1");
        int adminId = Integer.parseInt(adminIdStr);

        if (adminId != -1) {
            fetchSubCategoriesAdminIdFromApi(adminId);
        }
    }


    private List<CreateSubCategoryResponse> getAllSubCategories() {
        SharedPreferences prefs = getSharedPreferences("SubCategoryPrefs", MODE_PRIVATE);
        Gson gson = new Gson();
        List<CreateSubCategoryResponse> allSubCategories = new ArrayList<>();

        // ✅ Set to track unique subcategory names
        HashSet<String> uniqueSubCatNames = new HashSet<>();

        for (String key : prefs.getAll().keySet()) {
            if (!key.equals("SubCategory_list")) {
                String json = prefs.getString(key, null);
                if (json != null) {
                    Type type = new TypeToken<ArrayList<CreateSubCategoryResponse>>() {}.getType();
                    List<CreateSubCategoryResponse> subCategories = gson.fromJson(json, type);

                    for (CreateSubCategoryResponse subCat : subCategories) {
                        if (subCat != null && subCat.getData() != null && subCat.getData().getName() != null) {
                            String name = subCat.getData().getName();
                            if (!uniqueSubCatNames.contains(name)) {
                                uniqueSubCatNames.add(name);
                                allSubCategories.add(subCat);
                            }
                        } else {
                            Log.w("NULL_SUBCAT", "Skipped null subcategory or missing data: " + subCat);
                        }
                    }

                }
            }
        }
        return allSubCategories;
    }


    @Override
    public void onBackPressed() {
        Intent intent = new Intent(AdminProductActivity.this, ItemMasterActivity.class);
        startActivity(intent);
        finish();  // ✅ Activity ko properly finish karega
    }


    // Helper method to get real path from URI
    private String getRealPathFromURI(Uri uri) {
        String[] proj = { MediaStore.Images.Media.DATA };
        Cursor cursor = getContentResolver().query(uri, proj, null, null, null);
        if (cursor != null) {
            cursor.moveToFirst();
            int columnIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            String path = cursor.getString(columnIndex);
            cursor.close();
            return path;
        } else {
            return uri.getPath();
        }
    }

}