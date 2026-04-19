package com.acural.acurestro.model;


import com.google.gson.annotations.SerializedName;

import java.util.List;

public class TableResponseNew {

    private String status;
    private int total_tables;
    private List<Table> tables;

//    @SerializedName("merged_tables")
//    private List<Table.MergedTable> tablesMerge;

    public List<Table> getTables() {
        return tables;
    }

//    public List<Table.MergedTable> getTablesMerge() {
//        return tablesMerge;
//    }

    public static class Table {

        private int id;

        @SerializedName("table_name")
        private String tableName;

        private int chairs;
        private String status;

        // IMPORTANT: use String
        private String users;

        private int people;

        @SerializedName("coustomer_name")
        private String customerName;

        // IMPORTANT: String (because "300.00")
        @SerializedName("total_amount")
        private String totalAmount;

        @SerializedName("advance_payment")
        private String advancePayment;

        @SerializedName("due_payment")
        private String duePayment;

        @SerializedName("reserved_at")
        private String reservedAt;

        @SerializedName("expected_end_at")
        private String expectedEndAt;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getTableName() {
            return tableName;
        }

        public void setTableName(String tableName) {
            this.tableName = tableName;
        }

        public int getChairs() {
            return chairs;
        }

        public void setChairs(int chairs) {
            this.chairs = chairs;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getUsers() {
            return users;
        }

        public void setUsers(String users) {
            this.users = users;
        }

        public int getPeople() {
            return people;
        }

        public void setPeople(int people) {
            this.people = people;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public String getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(String totalAmount) {
            this.totalAmount = totalAmount;
        }

        public String getAdvancePayment() {
            return advancePayment;
        }

        public void setAdvancePayment(String advancePayment) {
            this.advancePayment = advancePayment;
        }

        public String getDuePayment() {
            return duePayment;
        }

        public void setDuePayment(String duePayment) {
            this.duePayment = duePayment;
        }

        public String getReservedAt() {
            return reservedAt;
        }

        public void setReservedAt(String reservedAt) {
            this.reservedAt = reservedAt;
        }

        public String getExpectedEndAt() {
            return expectedEndAt;
        }

        public void setExpectedEndAt(String expectedEndAt) {
            this.expectedEndAt = expectedEndAt;
        }

//        public static class MergedTable extends Table {
//
//            @SerializedName("Mgr_id")
//            private String mgrId;
//
//            @SerializedName("Mgr_status")
//            private String mrgStatus;
//            @SerializedName("table_1_id")
//            private int table1Id;
//
//            @SerializedName("table_2_id")
//            private int table2Id;
//
//            @SerializedName("user_id")
//            private int userId;
//
//            private String name;
//
//            // IMPORTANT: String
//            private String members;
//
//            @SerializedName("created_at")
//            private String createdAt;
//
//            @SerializedName("updated_at")
//            private String updatedAt;
//
//            public String getMgrId() {
//                return mgrId;
//            }
//
//            public void setMgrId(String mgrId) {
//                this.mgrId = mgrId;
//            }
//            public String getMrgStatus() {
//                return mrgStatus;
//            }
//
//            public void setMrgStatus(String mrgStatus) {
//                this.mrgStatus = mrgStatus;
//            }
//
//
//            public int getTable1Id() {
//                return table1Id;
//            }
//
//            public void setTable1Id(int table1Id) {
//                this.table1Id = table1Id;
//            }
//
//            public int getTable2Id() {
//                return table2Id;
//            }
//
//            public void setTable2Id(int table2Id) {
//                this.table2Id = table2Id;
//            }
//
//            public int getUserId() {
//                return userId;
//            }
//
//            public void setUserId(int userId) {
//                this.userId = userId;
//            }
//
//            public String getName() {
//                return name;
//            }
//
//            public void setName(String name) {
//                this.name = name;
//            }
//
//            public String getMembers() {
//                return members;
//            }
//
//            public void setMembers(String members) {
//                this.members = members;
//            }
//
//            public String getCreatedAt() {
//                return createdAt;
//            }
//
//            public void setCreatedAt(String createdAt) {
//                this.createdAt = createdAt;
//            }
//
//            public String getUpdatedAt() {
//                return updatedAt;
//            }
//
//            public void setUpdatedAt(String updatedAt) {
//                this.updatedAt = updatedAt;
//            }
//        }

    }


}
