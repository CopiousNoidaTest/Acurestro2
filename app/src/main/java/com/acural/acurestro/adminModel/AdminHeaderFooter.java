package com.acural.acurestro.adminModel;


import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;
public class AdminHeaderFooter {

    @SerializedName("total_FooterTemplates")
    @Expose
    private Integer totalFooterTemplates;
    @SerializedName("total_HeaderTemplates")
    @Expose
    private Integer totalHeaderTemplates;
    @SerializedName("footertemplates")
    @Expose
    private List<Footertemplate> footertemplates;
    @SerializedName("headertemplates")
    @Expose
    private List<Headertemplate> headertemplates;

    public Integer getTotalFooterTemplates() {
        return totalFooterTemplates;
    }

    public void setTotalFooterTemplates(Integer totalFooterTemplates) {
        this.totalFooterTemplates = totalFooterTemplates;
    }

    public Integer getTotalHeaderTemplates() {
        return totalHeaderTemplates;
    }

    public void setTotalHeaderTemplates(Integer totalHeaderTemplates) {
        this.totalHeaderTemplates = totalHeaderTemplates;
    }

    public List<Footertemplate> getFootertemplates() {
        return footertemplates;
    }

    public void setFootertemplates(List<Footertemplate> footertemplates) {
        this.footertemplates = footertemplates;
    }

    public List<Headertemplate> getHeadertemplates() {
        return headertemplates;
    }

    public void setHeadertemplates(List<Headertemplate> headertemplates) {
        this.headertemplates = headertemplates;
    }
    public class Headertemplate {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("header_tem_id")
        @Expose
        private Integer headerTemId;
        @SerializedName("admin_id")
        @Expose
        private Integer adminId;
        @SerializedName("outlet_id")
        @Expose
        private String outletId;
        @SerializedName("from_date")
        @Expose
        private String fromDate;
        @SerializedName("to_date")
        @Expose
        private Object toDate;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("header")
        @Expose
        private Header header;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getHeaderTemId() {
            return headerTemId;
        }

        public void setHeaderTemId(Integer headerTemId) {
            this.headerTemId = headerTemId;
        }

        public Integer getAdminId() {
            return adminId;
        }

        public void setAdminId(Integer adminId) {
            this.adminId = adminId;
        }

        public String getOutletId() {
            return outletId;
        }

        public void setOutletId(String outletId) {
            this.outletId = outletId;
        }

        public String getFromDate() {
            return fromDate;
        }

        public void setFromDate(String fromDate) {
            this.fromDate = fromDate;
        }

        public Object getToDate() {
            return toDate;
        }

        public void setToDate(Object toDate) {
            this.toDate = toDate;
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

        public Header getHeader() {
            return header;
        }

        public void setHeader(Header header) {
            this.header = header;
        }

        public class Header {

            @SerializedName("id")
            @Expose
            private Integer id;
            @SerializedName("title")
            @Expose
            private String title;
            @SerializedName("content")
            @Expose
            private String content;
            @SerializedName("created_by")
            @Expose
            private Integer createdBy;
            @SerializedName("visibility")
            @Expose
            private String visibility;
            @SerializedName("created_at")
            @Expose
            private String createdAt;
            @SerializedName("updated_at")
            @Expose
            private String updatedAt;

            public Integer getId() {
                return id;
            }

            public void setId(Integer id) {
                this.id = id;
            }

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public String getContent() {
                return content;
            }

            public void setContent(String content) {
                this.content = content;
            }

            public Integer getCreatedBy() {
                return createdBy;
            }

            public void setCreatedBy(Integer createdBy) {
                this.createdBy = createdBy;
            }

            public String getVisibility() {
                return visibility;
            }

            public void setVisibility(String visibility) {
                this.visibility = visibility;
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

        }

    }

    public class Footertemplate {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("footer_tem_id")
        @Expose
        private Integer footerTemId;
        @SerializedName("admin_id")
        @Expose
        private Integer adminId;
        @SerializedName("outlet_id")
        @Expose
        private String outletId;
        @SerializedName("from_date")
        @Expose
        private Object fromDate;
        @SerializedName("to_date")
        @Expose
        private Object toDate;
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private String updatedAt;
        @SerializedName("footeroutlets")
        @Expose
        private Footeroutlets footeroutlets;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getFooterTemId() {
            return footerTemId;
        }

        public void setFooterTemId(Integer footerTemId) {
            this.footerTemId = footerTemId;
        }

        public Integer getAdminId() {
            return adminId;
        }

        public void setAdminId(Integer adminId) {
            this.adminId = adminId;
        }

        public String getOutletId() {
            return outletId;
        }

        public void setOutletId(String outletId) {
            this.outletId = outletId;
        }

        public Object getFromDate() {
            return fromDate;
        }

        public void setFromDate(Object fromDate) {
            this.fromDate = fromDate;
        }

        public Object getToDate() {
            return toDate;
        }

        public void setToDate(Object toDate) {
            this.toDate = toDate;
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

        public Footeroutlets getFooteroutlets() {
            return footeroutlets;
        }

        public void setFooteroutlets(Footeroutlets footeroutlets) {
            this.footeroutlets = footeroutlets;
        }

        public class Footeroutlets {

            @SerializedName("id")
            @Expose
            private Integer id;
            @SerializedName("title")
            @Expose
            private String title;
            @SerializedName("content")
            @Expose
            private String content;
            @SerializedName("created_by")
            @Expose
            private Integer createdBy;
            @SerializedName("visibility")
            @Expose
            private String visibility;
            @SerializedName("created_at")
            @Expose
            private String createdAt;
            @SerializedName("updated_at")
            @Expose
            private String updatedAt;

            public Integer getId() {
                return id;
            }

            public void setId(Integer id) {
                this.id = id;
            }

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public String getContent() {
                return content;
            }

            public void setContent(String content) {
                this.content = content;
            }

            public Integer getCreatedBy() {
                return createdBy;
            }

            public void setCreatedBy(Integer createdBy) {
                this.createdBy = createdBy;
            }

            public String getVisibility() {
                return visibility;
            }

            public void setVisibility(String visibility) {
                this.visibility = visibility;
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

        }

    }
}