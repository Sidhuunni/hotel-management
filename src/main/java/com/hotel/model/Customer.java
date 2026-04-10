package com.hotel.model;

public class Customer {
    private int customerId;
    private String name;
    private String phone;
    private String email;
    private String idProof;

    public Customer() {}

    public Customer(int customerId, String name, String phone, String email, String idProof) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.idProof = idProof;
    }

    public String toFileString() {
        return customerId + "|" + name + "|" + phone + "|" + email + "|" + idProof;
    }

    public static Customer fromFileString(String line) {
        String[] parts = line.split("\\|");
        return new Customer(
            Integer.parseInt(parts[0].trim()),
            parts[1].trim(),
            parts[2].trim(),
            parts[3].trim(),
            parts.length > 4 ? parts[4].trim() : ""
        );
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getIdProof() { return idProof; }
    public void setIdProof(String idProof) { this.idProof = idProof; }

    @Override
    public String toString() {
        return "Customer #" + customerId + " - " + name + " | " + phone;
    }
}
