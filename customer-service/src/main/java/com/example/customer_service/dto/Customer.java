package com.example.customer_service.dto;

public class Customer {

    private String eventId;
    private String username;
    private String fullName;
    private long accountId;
    public long getAccountId() {
		return accountId;
	}

	public void setAccountId(long accountId) {
		this.accountId = accountId;
	}

	public Customer() {
    }

    public Customer(String eventId, String username, String fullName) {
        this.eventId = eventId;
        this.username = username;
        this.fullName = fullName;
    }

    // Getters and Setters

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}