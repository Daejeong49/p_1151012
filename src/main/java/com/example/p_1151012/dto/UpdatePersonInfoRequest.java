package com.example.p_1151012.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdatePersonInfoRequest {

	/*
	 * - @JsonAlias 是 Jackson（Java 常用的 JSON 序列化/反序列化函式庫）的註解，作用是在 「反序列化」（JSON 轉 Java
	 * 物件）時，為欄位提供額外的別名支援<br> - 當 Jackson 把 JSON 字串解析成這個 Java 物件時，JSON 裡的欄位名稱只要是 "id"
	 * 或 "userId"， 都能成功對應並賦值給 this.id - 要匹配的字串有多個時，要使用大括號將這些字串框起來，一個時大括號可省略
	 */
	@JsonAlias({ "userId" })
	// @NotBlank：更新時必須提供有效的 id，不可為 null、空字串或純空白
	@NotBlank(message = "id 不可為空")
	// @Size(max = 50)：限制 id 長度不可超過 50 個字元
	@Size(max = 50, message = "id 長度不可超過 50 個字元")
	private String id;

	// @Size(max = 50)：更新時若提供 userName，長度不可超過 50 個字元（未提供或 null 則交由 DAO 判斷不更新）
	@Size(max = 50, message = "userName 長度不可超過 50 個字元")
	private String userName;

	// @Min(value = 0)：驗證年齡不可小於 0（0 代表未指定/不更新或 0 歲，皆可通過此驗證）
	@Min(value = 0, message = "年齡不可小於 0")
	private int userAge;

	// @Size(max = 50)：更新時若提供 city，長度不可超過 50 個字元
	@Size(max = 50, message = "city 長度不可超過 50 個字元")
	private String city;

	public UpdatePersonInfoRequest() {
	}

	public UpdatePersonInfoRequest(String id, String userName, int userAge, String city) {
		this.id = id;
		this.userName = userName;
		this.userAge = userAge;
		this.city = city;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public int getUserAge() {
		return userAge;
	}

	public void setUserAge(int userAge) {
		this.userAge = userAge;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}
}
