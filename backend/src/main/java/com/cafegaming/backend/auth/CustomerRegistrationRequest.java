package com.cafegaming.backend.auth;

public class CustomerRegistrationRequest {
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String password;
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String v) { customerName = v; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String v) { customerPhone = v; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String v) { customerEmail = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v; }
}
