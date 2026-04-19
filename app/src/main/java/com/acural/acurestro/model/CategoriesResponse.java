package com.acural.acurestro.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CategoriesResponse {

    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("best_saller")
    @Expose
    private List<BestSaller> bestSaller;
    @SerializedName("updated_at")
    @Expose
    private String updatedAt;

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    @SerializedName("data")
    @Expose
    private List<Datum> data;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<BestSaller> getBestSaller() {
        return bestSaller;
    }

    public void setBestSaller(List<BestSaller> bestSaller) {
        this.bestSaller = bestSaller;
    }

    public List<Datum> getData() {
        return data;
    }

    public void setData(List<Datum> data) {
        this.data = data;
    }
    public class BestSaller {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("base_price")
        @Expose
        private String basePrice;
        @SerializedName("category_id")
        @Expose
        private Integer categoryId;
        @SerializedName("subcategory_id")
        @Expose
        private Integer subcategoryId;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("gst_type")
        @Expose
        private String gstType;
        @SerializedName("gst")
        @Expose
        private Integer gst;
        @SerializedName("mrp")
        @Expose
        private double mrp;
        @SerializedName("image")
        @Expose
        private String image;
        @SerializedName("barcode")
        @Expose
        private Object barcode;
        @SerializedName("selling_price")
        @Expose
        private Object sellingPrice;
        @SerializedName("coupon_code")
        @Expose
        private String couponCode;
        @SerializedName("best_saller_product")
        @Expose
        private String bestSallerProduct;

        @SerializedName("product_unit_type")
        @Expose
        private String productUnitType;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getBasePrice() {
            return basePrice;
        }

        public void setBasePrice(String basePrice) {
            this.basePrice = basePrice;
        }

        public Integer getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(Integer categoryId) {
            this.categoryId = categoryId;
        }

        public Integer getSubcategoryId() {
            return subcategoryId;
        }

        public void setSubcategoryId(Integer subcategoryId) {
            this.subcategoryId = subcategoryId;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public String getGstType() {
            return gstType;
        }

        public void setGstType(String gstType) {
            this.gstType = gstType;
        }

        public Integer getGst() {
            return gst;
        }

        public void setGst(Integer gst) {
            this.gst = gst;
        }

        public double getMrp() {
            return mrp;
        }

        public void setMrp(double mrp) {
            this.mrp = mrp;
        }

        public String getImage() {
            return image;
        }

        public void setImage(String image) {
            this.image = image;
        }

        public Object getBarcode() {
            return barcode;
        }

        public void setBarcode(Object barcode) {
            this.barcode = barcode;
        }

        public Object getSellingPrice() {
            return sellingPrice;
        }

        public String getProductUnitType() {
            return productUnitType;
        }

        public void setProductUnitType(String productUnitType) {
            this.productUnitType = productUnitType;
        }

        public void setSellingPrice(Object sellingPrice) {
            this.sellingPrice = sellingPrice;
        }

        public String getCouponCode() {
            return couponCode;
        }

        public void setCouponCode(String couponCode) {
            this.couponCode = couponCode;
        }

        public String getBestSallerProduct() {
            return bestSallerProduct;
        }

        public void setBestSallerProduct(String bestSallerProduct) {
            this.bestSallerProduct = bestSallerProduct;
        }



    }

    public class Datum {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("name")
        @Expose
        private String name;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("admin_id")
        @Expose
        private Integer adminId;
        @SerializedName("subcategories")
        @Expose
        private List<Subcategory> subcategories;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(String updatedAt) {
            this.updatedAt = updatedAt;
        }

        public Integer getAdminId() {
            return adminId;
        }

        public void setAdminId(Integer adminId) {
            this.adminId = adminId;
        }

        public List<Subcategory> getSubcategories() {
            return subcategories;
        }

        public void setSubcategories(List<Subcategory> subcategories) {
            this.subcategories = subcategories;
        }
        public class Subcategory {

            @SerializedName("id")
            @Expose
            private Integer id;
            @SerializedName("name")
            @Expose
            private String name;
            @SerializedName("category_id")
            @Expose
            private Integer categoryId;
            @SerializedName("created_at")
            @Expose
            private String createdAt;
            @SerializedName("updated_at")
            @Expose
            private String updatedAt;
            @SerializedName("user_id")
            @Expose
            private Integer userId;
            @SerializedName("products")
            @Expose
            private List<Product> products;

            public Integer getId() {
                return id;
            }

            public void setId(Integer id) {
                this.id = id;
            }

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

            public String getCreatedAt() {
                return createdAt;
            }

            public void setCreatedAt(String createdAt) {
                this.createdAt = createdAt;
            }

            public String getUpdatedAt() {
                return updatedAt;
            }

            public void setUpdatedAt(String updatedAt) {
                this.updatedAt = updatedAt;
            }

            public Integer getUserId() {
                return userId;
            }

            public void setUserId(Integer userId) {
                this.userId = userId;
            }

            public List<Product> getProducts() {
                return products;
            }

            public void setProducts(List<Product> products) {
                this.products = products;
            }
            public class Product {

                @SerializedName("id")
                @Expose
                private Integer id;
                @SerializedName("name")
                @Expose
                private String name;
                @SerializedName("base_price")
                @Expose
                private String basePrice;
                @SerializedName("category_id")
                @Expose
                private Integer categoryId;
                @SerializedName("subcategory_id")
                @Expose
                private Integer subcategoryId;
                @SerializedName("created_at")
                @Expose
                private String createdAt;
                @SerializedName("updated_at")
                @Expose
                private String updatedAt;
                @SerializedName("gst_type")
                @Expose
                private String gstType;
                @SerializedName("gst")
                @Expose
                private Integer gst;
                @SerializedName("mrp")
                @Expose
                private double mrp;
                @SerializedName("image")
                @Expose
                private String image;
                @SerializedName("barcode")
                @Expose
                private Object barcode;
                @SerializedName("selling_price")
                @Expose
                private Object sellingPrice;
                @SerializedName("coupon_code")
                @Expose
                private String couponCode;
                @SerializedName("best_saller_product")
                @Expose
                private String bestSallerProduct;

                public Integer getId() {
                    return id;
                }

                public void setId(Integer id) {
                    this.id = id;
                }

                public String getName() {
                    return name;
                }

                public void setName(String name) {
                    this.name = name;
                }

                public String getBasePrice() {
                    return basePrice;
                }

                public void setBasePrice(String basePrice) {
                    this.basePrice = basePrice;
                }

                public Integer getCategoryId() {
                    return categoryId;
                }

                public void setCategoryId(Integer categoryId) {
                    this.categoryId = categoryId;
                }

                public Integer getSubcategoryId() {
                    return subcategoryId;
                }

                public void setSubcategoryId(Integer subcategoryId) {
                    this.subcategoryId = subcategoryId;
                }

                public String getCreatedAt() {
                    return createdAt;
                }

                public void setCreatedAt(String createdAt) {
                    this.createdAt = createdAt;
                }

                public String getUpdatedAt() {
                    return updatedAt;
                }

                public void setUpdatedAt(String updatedAt) {
                    this.updatedAt = updatedAt;
                }

                public String getGstType() {
                    return gstType;
                }

                public void setGstType(String gstType) {
                    this.gstType = gstType;
                }

                public Integer getGst() {
                    return gst;
                }

                public void setGst(Integer gst) {
                    this.gst = gst;
                }

                public double getMrp() {
                    return mrp;
                }

                public void setMrp(double mrp) {
                    this.mrp = mrp;
                }

                public String getImage() {
                    return image;
                }

                public void setImage(String image) {
                    this.image = image;
                }

                public Object getBarcode() {
                    return barcode;
                }

                public void setBarcode(Object barcode) {
                    this.barcode = barcode;
                }

                public Object getSellingPrice() {
                    return sellingPrice;
                }

                public void setSellingPrice(Object sellingPrice) {
                    this.sellingPrice = sellingPrice;
                }

                public String getCouponCode() {
                    return couponCode;
                }

                public void setCouponCode(String couponCode) {
                    this.couponCode = couponCode;
                }

                public String getBestSallerProduct() {
                    return bestSallerProduct;
                }

                public void setBestSallerProduct(String bestSallerProduct) {
                    this.bestSallerProduct = bestSallerProduct;
                }

                // ✅ Add this
                @SerializedName("product_unit_type")
                @Expose
                private String productUnitType;

                // getters & setters
                public String getProductUnitType() { return productUnitType; }
                public void setProductUnitType(String productUnitType) { this.productUnitType = productUnitType; }



            }

        }


    }


}







