package com.acural.acurestro.adminModel;

import com.acural.acurestro.model.ProductResponse;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CreateSubCategoryResponse {

    private List<ProductResponse.Datum> products;

    @SerializedName("message")
    @Expose
    private String message;

    @SerializedName("data")
    @Expose
    private Data data;

    @SerializedName("status")
    @Expose
    private Integer status;

    public List<ProductResponse.Datum> getProducts() {
        return products;
    }

    public void setProducts(List<ProductResponse.Datum> products) {
        this.products = products;
    }

    public CreateSubCategoryResponse() {}

    // 👇 Custom constructor to use in adapter logic
    public CreateSubCategoryResponse(Integer id, String name, Integer categoryId) {
        this.data = new Data();
        this.data.setId(id);
        this.data.setName(name);
        this.data.setCategoryId(categoryId);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public static class Data {

        @SerializedName("name")
        @Expose
        private String name;

        @SerializedName("category_id")
        @Expose
        private Integer categoryId;

        @SerializedName("user_id")
        @Expose
        private String userId;

        @SerializedName("updated_at")
        @Expose
        private String updatedAt;

        @SerializedName("created_at")
        @Expose
        private String createdAt;

        @SerializedName("id")
        @Expose
        private Integer id;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Integer categoryId) {
            this.categoryId = categoryId;
        }

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }



    }
}
