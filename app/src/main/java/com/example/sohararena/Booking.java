package com.example.sohararena;


public class Booking {
    private String bookingId;
    private String ownerUid;
    private String customerName;
    private String phone;
    private String court;
    private String date;
    private int hours;
    private double pricePerHour;
    private double totalAmount;

    public Booking() { }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCourt() { return court; }
    public void setCourt(String court) { this.court = court; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getHours() { return hours; }
    public void setHours(int hours) { this.hours = hours; }

    public double getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(double pricePerHour) { this.pricePerHour = pricePerHour; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
}