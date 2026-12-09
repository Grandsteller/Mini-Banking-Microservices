package com.example.transaction_service.dto;


public class AccountResponse {
	private int accountNO;

	public AccountResponse() {}

	public AccountResponse(int accountNO) {
		super();
		this.accountNO = accountNO;
	}

	public int getAccountNO() {
		return accountNO;
	}

	public void setAccountNO(int accountNO) {
		this.accountNO = accountNO;
	}

}

