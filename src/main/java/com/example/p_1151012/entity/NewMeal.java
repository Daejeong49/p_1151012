package com.example.p_1151012.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "new_meal")
@IdClass(NewMealId.class) // 指定複合主鍵類別
public class NewMeal {

	@Id
	@Column(name = "name", length = 20, nullable = false)
	private String name;

	@Id
	@Column(name = "cooking_style", length = 20, nullable = false)
	private String cookingStyle;

	@Column(name = "price")
	private Integer price;

	// JPA 規範必須有無參數建構子
	public NewMeal() {
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCookingStyle() {
		return cookingStyle;
	}

	public void setCookingStyle(String cookingStyle) {
		this.cookingStyle = cookingStyle;
	}

	public Integer getPrice() {
		return price;
	}

	public void setPrice(Integer price) {
		this.price = price;
	}

}
