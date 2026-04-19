package com.example.acurestro.Api;


import com.example.acurestro.model.CategoriesResponse;
import com.example.acurestro.model.LoginResponse;
import com.example.acurestro.model.ProductResponse;
import com.example.acurestro.model.SubCategoriesResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiInterface {


    @POST("login")
    Call<LoginResponse> loginData(@Query("phone") String mobile,
                                  @Query("password") String password);


    @GET("getCategory/{categoryId}")
    Call<CategoriesResponse> categoryData(@Path("categoryId") int categoryId);


    @GET("getSubcategory/{subcategoryId}")
    Call<SubCategoriesResponse> subCategoryData(@Path("subcategoryId") int subcategoryId);


    @GET("getproduct/{productcategoryId}")
    Call<ProductResponse> productCategoryData(@Path("productcategoryId") int productcategoryId);

}
