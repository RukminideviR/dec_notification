package com.dec.notifications.dto;


public class LoginResponse {

    private boolean success;
    private String message;
    private int attemptsLeft;
    private boolean accountLocked;
    private boolean otpRequired;

    public LoginResponse(boolean success, String message,
                         int attemptsLeft, boolean accountLocked, boolean otpRequired) {
        this.success = success;
        this.message = message;
        this.attemptsLeft = attemptsLeft;
        this.accountLocked = accountLocked;
        this.otpRequired = otpRequired;
    }

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public int getAttemptsLeft() {
		return attemptsLeft;
	}

	public void setAttemptsLeft(int attemptsLeft) {
		this.attemptsLeft = attemptsLeft;
	}

	public boolean isAccountLocked() {
		return accountLocked;
	}

	public void setAccountLocked(boolean accountLocked) {
		this.accountLocked = accountLocked;
	}

	public boolean isOtpRequired() {
		return otpRequired;
	}

	public void setOtpRequired(boolean otpRequired) {
		this.otpRequired = otpRequired;
	}

   
}

