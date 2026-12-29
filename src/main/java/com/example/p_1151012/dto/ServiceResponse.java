package com.example.p_1151012.dto;

public class ServiceResponse<T> {

	private int statusCode;
	
	private String message;
	
	private T data;

	public ServiceResponse() {
	}

	public ServiceResponse(int statusCode, String message) {
		this.statusCode = statusCode;
		this.message = message;
	}

	public ServiceResponse(int statusCode, String message, T data) {
		this.statusCode = statusCode;
		this.message = message;
		this.data = data;
	}

	public static <T> ServiceResponse<T> success(String message, T data) {
		return new ServiceResponse<>(200, message, data);
	}

	public static <T> ServiceResponse<T> success(String message) {
		return new ServiceResponse<>(200, message, null);
	}

	public static <T> ServiceResponse<T> badRequest(String message) {
		return new ServiceResponse<>(400, message, null);
	}

	public static <T> ServiceResponse<T> notFound(String message) {
		return new ServiceResponse<>(404, message, null);
	}

	public int getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
}
