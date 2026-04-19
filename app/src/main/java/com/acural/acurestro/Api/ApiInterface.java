package com.acural.acurestro.Api;

import com.acural.acurestro.adminModel.AddStockProductResponse;
import com.acural.acurestro.adminModel.AddStockResponse;
import com.acural.acurestro.adminModel.AdminCouponResponse;
import com.acural.acurestro.adminModel.AdminFooterResponse;
import com.acural.acurestro.adminModel.AdminGetFooterResponse;
import com.acural.acurestro.adminModel.AdminGetHeaderResponse;
import com.acural.acurestro.adminModel.AdminHeaderFooter;
import com.acural.acurestro.adminModel.AdminHeaderResponse;
import com.acural.acurestro.adminModel.AdminProductResponse;
import com.acural.acurestro.adminModel.BuyerInventoryResponse;
import com.acural.acurestro.adminModel.CategoryUpdateResponse;
import com.acural.acurestro.adminModel.CouponDelete;
import com.acural.acurestro.adminModel.CouponUpdateResponse;
import com.acural.acurestro.adminModel.CreateCategoryResponse;
import com.acural.acurestro.adminModel.CreateCoupnResponse;
import com.acural.acurestro.adminModel.CreateInventoryResponse;
import com.acural.acurestro.adminModel.CreateOutletResponse;
import com.acural.acurestro.adminModel.CreateSubCategoryResponse;
import com.acural.acurestro.adminModel.CreateTableResponse;
import com.acural.acurestro.adminModel.DeleteCategoryResponse;
import com.acural.acurestro.adminModel.DeleteFooterResponse;
import com.acural.acurestro.adminModel.DeleteHeaderResponse;
import com.acural.acurestro.adminModel.DeleteProductResponse;
import com.acural.acurestro.adminModel.DeleteSubCategoryResponse;
import com.acural.acurestro.adminModel.DeleteTableResponse;
import com.acural.acurestro.adminModel.EditFooterResponse;
import com.acural.acurestro.adminModel.EditHeaderResponse;
import com.acural.acurestro.adminModel.EditTableResponse;
import com.acural.acurestro.adminModel.LoginResponseAdmin;
import com.acural.acurestro.adminModel.OutletResponse;
import com.acural.acurestro.adminModel.OutletWiseProductResponse;
import com.acural.acurestro.adminModel.PaymentCreateResponse;
import com.acural.acurestro.adminModel.PaymentDeleteResponse;
import com.acural.acurestro.adminModel.PaymentGetResponse;
import com.acural.acurestro.adminModel.PaymentUpdateResponse;
import com.acural.acurestro.adminModel.ProductDetailsResponce;
import com.acural.acurestro.adminModel.ProductUpdateResponse;
import com.acural.acurestro.adminModel.SettingResponse;
import com.acural.acurestro.adminModel.StockTransferResponse;
import com.acural.acurestro.adminModel.SubCategoriesUpdateResponse;
import com.acural.acurestro.adminModel.SupplierResponse;
import com.acural.acurestro.adminModel.UserListResponse;
import com.acural.acurestro.adminUI.OrderRequest;
import com.acural.acurestro.adminUI.UpdateOutletResponse;
import com.acural.acurestro.model.AssignTableResponse;
import com.acural.acurestro.model.CancelItemRequest;
import com.acural.acurestro.model.CancelItemResponse;
import com.acural.acurestro.model.CancelOrderResponse;
import com.acural.acurestro.model.CategoriesResponse;
import com.acural.acurestro.model.CompleteTableResponse;
import com.acural.acurestro.model.CouponResponse;
import com.acural.acurestro.model.HeaderFooterResponse;
import com.acural.acurestro.model.LoginResponse;
import com.acural.acurestro.model.ProductResponse;
import com.acural.acurestro.model.ProductResponseSearch;
import com.acural.acurestro.model.StockOutRequest;
import com.acural.acurestro.model.StockOutResponse;
import com.acural.acurestro.model.SubCategoriesResponse;
import com.acural.acurestro.model.TableResponse;
import com.acural.acurestro.model.TableResponseNew;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

public interface ApiInterface {

    @PATCH("update-table-status-free/{table_id}")
    Call<CompleteTableResponse> setTableFree(
            @Header("Authorization") String token,
            @Path("table_id") int tableId
    );



    @POST("assign-table-status")
    Call<AssignTableResponse> assignTableData(
            @Header("Authorization") String token,
            @Query("table_id") String table_id,
            @Query("status") String status,
            @Query("coustomer_name") String coustomer_name,
            @Query("user_id") String user_id,
            @Query("reserved_at") String reserved_at,
            @Query("expected_end_at") String expected_end_at,
            @Query("number_of_people") String number_of_people,
            @Query("total_amount") String total_amount,
            @Query("advance_payment") String advance_payment,
            @Query("due_payment") String due_payment
    );



    @DELETE("footers/{id}")
    Call<DeleteFooterResponse> deleteFooter(
            @Path("id") int id
    );


    @FormUrlEncoded
    @PUT("footers/{id}")
    Call<EditFooterResponse> adminEditFooter(
            @Path("id") int id,
            @Field("title") String title,
            @Field("content") String content,
            @Field("visibility") String visibility
    );



    @DELETE("headers/{id}")
    Call<DeleteHeaderResponse> deleteHeader(
            @Path("id") int id
    );


    @FormUrlEncoded
    @PUT("headers/{id}")
    Call<EditHeaderResponse> adminEditHeader(
            @Path("id") int id,
            @Field("title") String title,
            @Field("content") String content,
            @Field("visibility") String visibility
    );


    @FormUrlEncoded
    @POST("footers")
    Call<AdminFooterResponse> sendDataFooter(
            @Field("title") String title,
            @Field("content") String content,
            @Field("visibility") String visibility,
            @Field("created_by") String createdBy
    );

    @GET("footers")
    Call<List<AdminGetFooterResponse>> getAdminFooter(
            @Query("created_by") String createdBy
    );

    @GET("headers")
    Call<List<AdminGetHeaderResponse>> getAdminHeader(
            @Query("created_by") String createdBy
    );


    @FormUrlEncoded
    @POST("headers")
    Call<AdminHeaderResponse> sendDataHeader(
            @Field("title") String title,
            @Field("content") String content,
            @Field("visibility") String visibility,
            @Field("created_by") String createdBy
    );



    @GET("get-Header-footer-temp-adminWise")
    Call<AdminHeaderFooter> getAdminHeaderFooter(
            @Query("outlet_id") String outlet_id
    );

    @GET("get-Header-footer-temp-stateWise")
    Call<HeaderFooterResponse> getHeaderFooter(
            @Query("state") String state,
            @Query("city") String city
    );

    @GET("get-stockUpDetails")
    Call<BuyerInventoryResponse> getBuyerInventory(
            @Header("Authorization") String token
    );


    @GET("get-stockoutDetails")
    Call<SupplierResponse> getSupplierInventory(
            @Header("Authorization") String token
    );

    @POST("stock-transfer")
    Call<StockTransferResponse> stockTransferData(
            @Header("Authorization") String token,
            @Query("user_id") String user_id,
            @Query("from_outlet_id") String from_outlet_id,
            @Query("to_outlet_id") String to_outlet_id,
            @Query("product_id") String product_id,
            @Query("quantity") String quantity,
            @Query("reason") String reason
    );



    @POST("stock-inmovement")
    Call<AddStockProductResponse> addProductStockData(
            @Header("Authorization") String token,
            @Query("user_id") String user_id,
            @Query("outlet_id") String outlet_id,
            @Query("product_id") String product_id,
            @Query("quantity") String quantity,
            @Query("reason") String reason,
            @Query("name") String name,
            @Query("address") String address
    );


    @POST("product-inventory")
    Call<CreateInventoryResponse> createInventoryData(
            @Header("Authorization") String token,
            @Query("outlet_id") String outlet_id,
            @Query("product_id") String product_id,
            @Query("user_id") String user_id,
            @Query("product_type") String product_type,
            @Query("in_stock") String in_stock,
            @Query("minimum_stock") String minimum_stock,
            @Query("home_price") String home_price,
            @Query("online_price") String online_price,
            @Query("other_price") String other_price,
            @Query("name") String name,
            @Query("address") String address
    );

    @GET("outlet-wise-product/{outlet_id}")
    Call<OutletWiseProductResponse> getAllProducts(
            @Header("Authorization") String token,
            @Path("outlet_id") String outlet_id
    );



    @GET("get-product-Inventory")
    Call<AddStockResponse> getInventoryData(
            @Header("Authorization") String token
    );

    @DELETE("couponDelete/{id}")
    Call<CouponDelete> deleteCoupon(
            @Path("id") int payment_id
    );

    @FormUrlEncoded
    @PUT("renew/offer/{id}")
    Call<CouponUpdateResponse> adminEditCoupon(
            @Path("id") int outletId,
            @Field("offer_expiry") String offer_expiry,
            @Field("maximum_amount") String maximum_amount
    );


    @PUT("update/outlet/{id}")
    Call<UpdateOutletResponse> adminEditOutlet(
            @Header("Authorization") String token,
            @Path("id") int outletId,
            @QueryMap Map<String, String> params
    );

    @GET("getOutlets")
    Call<OutletResponse> getOutletData(
            @Header("Authorization") String token
    );

    @POST("create/outlets")
    Call<CreateOutletResponse> createOutletData(
            @Header("Authorization") String token,
            @Query("admin_id") String admin_id,
            @Query("name") String name,
            @Query("address") String address,
            @Query("city") String city,
            @Query("state") String state,
            @Query("pincode") int pincode,
            @Query("outlets_manager_name") String outlets_manager_name,
            @Query("outlets_manager_phone") String outlets_manager_phone,
            @Query("outlets_manager_email") String outlets_manager_email

    );

    @POST("coupon/create")
    Call<CreateCoupnResponse> createCouponData(
            @Query("admin_id") String admin_id,
            @Query("coupon_code") String coupon_code,
            @Query("coupon_type") String coupon_type,
            @Query("offer_expiry") String offer_expiry,
            @Query("maximum_amount") String maximum_amount,
            @Query("discount_percentage") String discount_percentage,
            @Query("total_amount") String total_amount,
            @Query("product_id") String product_id,
            @Query("product_discount_percentage") String product_discount_percentage,
            @Query("product_discount_fixed") String product_discount_fixed,
            @Query("special_discount_percentage") String special_discount_percentage,
            @Query("special_discount_total_amount") String special_discount_total_amount,
            @Query("description") String description

    );

    @FormUrlEncoded
    @PUT("tables/{id}")
    Call<EditTableResponse> adminEditTable (
            @Header("Authorization") String token,
            @Path("id") int id,
            @Field("name") String name,
            @Field("member") String member
    );

    @DELETE("tables/{id}")
    Call<DeleteTableResponse> deleteTable(
            @Header("Authorization") String token,
            @Path("id") int payment_id);


    @POST("create-table")
    Call<CreateTableResponse> createTableData(
            @Header("Authorization") String token,
            @Query("admin_id") String admin_id,
            @Query("name") String name,
            @Query("member") int member
    );


    @GET("tables")
    Call<TableResponse> getAdminTableData(
            @Header("Authorization") String token
    );

        @GET("get-current-status/tables")
    Call<TableResponseNew> getTableData(
            @Header("Authorization") String token
    );

    @GET("admin-users/{id}")
    Call<UserListResponse> getUserListData(
            @Path("id") int adminId,
            @Header("Authorization") String token
    );

    @FormUrlEncoded
    @PUT("updatepassword/{id}")
    Call<SettingResponse> adminUpdatePass (
            @Header("Authorization") String token,
            @Path("id") int id,
            @Field("newpassword") String newpassword,
            @Field("cpassword") String cpassword
    );


    @DELETE("payMethod/delete/{id}")
    Call<PaymentDeleteResponse> deletePayType(@Path("id") int payment_id);

    @FormUrlEncoded
    @PUT("payMethod/update/{id}")
    Call<PaymentUpdateResponse> updatePaymentType (
            @Path("id") int productId,
            @Field("name") String name
    );


    @POST("payMethod/create")
    Call<PaymentCreateResponse> createPaymentData(@Query("name") String name,
                                                  @Query("admin_id") int admin_id);

    @GET("payMethod/get")
    Call<PaymentGetResponse> getPaymentData(@Query("id") int id,
                                            @Query("name") String name,
                                            @Query("admin_id") int admin_id);

    @POST("login")
    Call<LoginResponse> loginData(@Query("phone") String mobile,
                                  @Query("password") String password);


    @Multipart
    @POST("add_product")
    Call<AdminProductResponse> createItemAdminData(
            @Part("name") RequestBody name,
            @Part("category_id") RequestBody category_id,
            @Part("subcategory_id") RequestBody subcategory_id,
            @Part MultipartBody.Part image,
            @Part("mrp") RequestBody mrp,
            @Part("baseprice") RequestBody baseprice,
            @Part("gst") RequestBody gst,
            @Part("barcode") RequestBody barcode,
            @Part("selling_price") RequestBody selling_price,
            @Part("gst_type") RequestBody gst_type,
            @Part("product_unit_type") RequestBody product_unit_type
    );



    @GET("get_AdminAllCoupons")
    Call<CouponResponse> getCouponData(@Query("admin_id") int adminId);




    @FormUrlEncoded
    @POST("create_SubCategory")
    Call<CreateSubCategoryResponse> createSubCategoryAdminData(
            @Field("name") String name,
            @Field("category_id") int categoryId,
            @Field("user_id") int userId
    );

    @POST("create_Category")
    Call<CreateCategoryResponse> createCategoryAdminData(
            @Query("name") String name,
            @Query("admin_id") int admin_id
    );


    @POST("admin_login")
    Call<LoginResponseAdmin> loginAdminData(@Query("email") String email,
                                            @Query("password") String password);


    @POST("oder-scyn")
    Call<ResponseBody> syncOrders(@Body OrderRequest orderRequest);


    @HTTP(method = "DELETE", path = "delete-ordet-item", hasBody = true)
    Call<CancelItemResponse> cancelItemOrders(@Body CancelItemRequest body);


    // Cancel entire order
    @POST("order-cancle")
    Call<CancelOrderResponse> cancelOrder(@Query("order_no") String orderNo);

    @GET("get/productDetails/{productId}")
    Call<ProductDetailsResponce> productDetails(@Query("productId") int productId);

    @GET("getCategory/{categoryId}")
        Call<CategoriesResponse> categoryData(@Path("categoryId") int categoryId);


    @GET("getSubcategory/{subcategoryId}")
        Call<SubCategoriesResponse> subCategoryData(@Path("subcategoryId") int subcategoryId);


    @GET("getproduct/{productcategoryId}")
    Call<ProductResponse> productCategoryData(
            @Path("productcategoryId") int productcategoryId,
            @Query("outlet_id") String outletId
    );

    @GET("getproductwebpanal/{productcategoryId}")
    Call<ProductResponse> productAdminCategoryData(
            @Path("productcategoryId") int productcategoryId
    );

    @GET("find-product")
    Call<List<ProductResponseSearch>> getAllProductSearch(
            @Query("outlet_id") String outletId,
            @Query("name") String name);



    @POST("create")
    Call<AdminCouponResponse> adminCouponData(@Query("admin_id") int admin_id,
                                              @Query("coupon_code") String coupon_code,
                                              @Query("coupon_type") String coupon_type,
                                              @Query("offer_expiry") int offer_expiry);



    @FormUrlEncoded
    @PUT("update/product/{id}")
    Call<ProductUpdateResponse> adminProductUpdate (
            @Path("id") int subCategoryId,
            @Field("name") String name,
            @Field("mrp") String mrp,
            @Field("gst") String gst,
            @Field("category_id") String category_id,
            @Field("subcategory_id") String subcategory_id,
            @Field("gst_type") String gst_type,
            @Field("product_unit_type") String product_unit_type,
            @Field("coupon_code") String coupon_code,
            @Field("selling_price") String selling_price,
            @Field("base_price") String base_price,
            @Field("image") String image
    );

    @Multipart
    @POST("admin/product/update")
    Call<ProductUpdateResponse> adminProductUpdate(
            @Part("product_id") RequestBody productId,
            @Part("name") RequestBody name,
            @Part("mrp") RequestBody mrp,
            @Part("gst") RequestBody gst,
            @Part("category_id") RequestBody categoryId,
            @Part("subcategory_id") RequestBody subcategoryId,
            @Part("gst_type") RequestBody gstType,
            @Part("product_unit_type") RequestBody productUnitType,
            @Part("selling_price") RequestBody sellingPrice,
            @Part("base_price") RequestBody basePrice,
            @Part MultipartBody.Part image  // ✅ Yeh important
    );



    @FormUrlEncoded
    @PUT("update/SubCategory/{id}")
    Call<SubCategoriesUpdateResponse> adminSubCategoriesUpdate (
            @Path("id") int subCategoryId,
            @Field("name") String name,
            @Field("user_id") String user_id,
            @Field("category_id") int category_id
    );


    @FormUrlEncoded
    @PUT("categories/{id}")
    Call<CategoryUpdateResponse> adminCategoriesUpdate (
            @Path("id") int productId,
            @Field("name") String name
    );

    @DELETE("product/{id}")
    Call<DeleteProductResponse> adminDeleteProduct(@Path("id") int product_id);

    @DELETE("category/{id}")
    Call<DeleteCategoryResponse> adminDeleteCategory(@Path("id") int category_id);


    @DELETE("subcategory/{id}")
    Call<DeleteSubCategoryResponse> adminDeleteSubCategory(@Path("id") int subcategory_id);

    @POST("stock-outmovement")
    Call<StockOutResponse> stockOutData(@Body StockOutRequest request);


    @POST("merge-tables")
    Call<ResponseBody> mergeTables(
            @Header("Authorization") String token,
            @Body Map<String, Object> body
    );
    @POST("change-order-table")
    Call<ResponseBody> getChangetTable(
            @Header("Authorization") String token,
            @Body Map<String, Object> body
    );
}
