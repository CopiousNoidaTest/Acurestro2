package com.acural.acurestro.adminModel;

public class CustomerSync {

    private String customer_name;
    private String customer_email;
    private String customer_phone;
    private String customer_address;
    private String customer_message;
    private String customer_birthdate;
    private String customer_anniversary;

    public CustomerSync(String customer_name, String customer_email, String customer_phone,
                        String customer_address, String customer_message,
                        String customer_birthdate, String customer_anniversary) {

        this.customer_name = customer_name;
        this.customer_email = customer_email;
        this.customer_phone = customer_phone;
        this.customer_address = customer_address;
        this.customer_message = customer_message;
        this.customer_birthdate = customer_birthdate;
        this.customer_anniversary = customer_anniversary;
    }
}
