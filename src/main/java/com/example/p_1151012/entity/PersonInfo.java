package com.example.p_1151012.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "person_info")
public class PersonInfo {

	@Id
	@Column(name = "id", length = 50, nullable = false)
	// @NotBlank：驗證字串不為 null、長度大於 0，且去除前後空白後至少要有 1 個非空白字元
	@NotBlank(message = "id 不可為空")
	// @Size(max = 50)：驗證字串長度不可超過 50 個字元（若為 null 則跳過，由其他註解負責非空檢查）
	@Size(max = 50, message = "id 長度不可超過 50 個字元")
	private String id;

	@Column(name = "user_name", length = 50, nullable = false)
	// @NotBlank：驗證姓名不可為 null、空字串或純空白字元
	@NotBlank(message = "userName 不可為空")
	// @Size(max = 50)：驗證姓名長度上限為 50 個字元，與資料表欄位長度一致
	@Size(max = 50, message = "userName 長度不可超過 50 個字元")
	private String userName;

	@Column(name = "user_age", nullable = false)
	// @Min(value = 0)：驗證數值必須大於或等於 0（允許 0 歲，若小於 0 則驗證失敗）
	@Min(value = 0, message = "年齡不可小於 0")
	private int userAge;

	@Column(name = "city", length = 50)
	// @Size(max = 50)：city 為選填欄位，有傳值時限制長度不可超過 50 個字元
	@Size(max = 50, message = "city 長度不可超過 50 個字元")
	private String city;

	public PersonInfo() {
	}

	public PersonInfo(String id, String userName, int userAge, String city) {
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