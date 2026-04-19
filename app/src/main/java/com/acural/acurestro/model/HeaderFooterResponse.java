package com.acural.acurestro.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class HeaderFooterResponse {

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

    public class Footertemplate {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("footer_template_id")
        @Expose
        private Integer footerTemplateId;
        @SerializedName("state")
        @Expose
        private String state;
        @SerializedName("city")
        @Expose
        private String city;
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
        @SerializedName("footer")
        @Expose
        private Footer footer;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getFooterTemplateId() {
            return footerTemplateId;
        }

        public void setFooterTemplateId(Integer footerTemplateId) {
            this.footerTemplateId = footerTemplateId;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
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

        public Footer getFooter() {
            return footer;
        }

        public void setFooter(Footer footer) {
            this.footer = footer;
        }

    }

    public class Footer {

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

    public class Headertemplate  {

        @SerializedName("id")
        @Expose
        private Integer id;
        @SerializedName("header_temp_id")
        @Expose
        private Integer headerTempId;
        @SerializedName("state")
        @Expose
        private String state;
        @SerializedName("city")
        @Expose
        private String city;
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
        @SerializedName("header")
        @Expose
        private Header header;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getHeaderTempId() {
            return headerTempId;
        }

        public void setHeaderTempId(Integer headerTempId) {
            this.headerTempId = headerTempId;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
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

        public Header getHeader() {
            return header;
        }

        public void setHeader(Header header) {
            this.header = header;
        }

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

