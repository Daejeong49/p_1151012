package com.example.p_1151012.dto;

import java.util.List;

import com.example.p_1151012.entity.PersonInfo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public class CreatePersonInfoRequest {

	// @NotEmpty：驗證集合本身不為 null 且至少包含 1 個元素（避免傳入空清單 [] 或 null）
	@NotEmpty(message = "個人資訊清單不可為空")
	// @Valid：因為 PersonInfo 裡面也有屬性需要被驗證，為了觸發驗證的執行必須要加上此註解(巢狀驗證)
	@Valid
	private List<PersonInfo> persons;

	public CreatePersonInfoRequest() {
	}

	public CreatePersonInfoRequest(List<PersonInfo> persons) {
		this.persons = persons;
	}

	public List<PersonInfo> getPersons() {
		return persons;
	}

	public void setPersons(List<PersonInfo> persons) {
		this.persons = persons;
	}
}
