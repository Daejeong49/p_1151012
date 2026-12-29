package com.example.p_1151012.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * 1. 當資料表有兩個以上的主鍵時，JPA 規定必須建立一個專門代表主鍵的類別，並實作 
 * Serializable 與 equals() / hashCode() 方法<br>
 * 2. Serializable（序列化）:為了讓這個主鍵物件可以被「轉換成位元組（Bytes）」進行儲存與網路傳輸
 */
@SuppressWarnings("serial")
public class NewMealId implements Serializable {

	// 把 Entity NewMeal 中有加上 @Id 的所有屬性放到這
	private String name;

	private String cookingStyle;

	// 必須有無參數建構子
	public NewMealId() {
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

	// 複合主鍵類別必須覆寫 equals 與 hashCode: 用來比較主鍵是否相同
	/*
	 * • 如果不覆寫會怎樣：在 Java 中，如果沒有覆寫 equals() 和 hashCode()，預設會去比較兩個物件
	 * 的記憶體位址。這會導致即使你建立兩個內容一模一樣的 new NewMealId("雞腿", "油炸")，Java 
	 * 也會認為它們是不同的東西(每一個 new 都會給一個新的記憶體位址)，進而造成：<br>
	 * 1. 無法在快取中命中同一筆資料（重複發送不必要的 SQL 查詢）<br>
	 * 2. 在 Set 集合中無法正確過濾重複的資料，甚至導致資料更新異常或髒讀（Dirty Read）
	 */
	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		NewMealId that = (NewMealId) o;
		return Objects.equals(name, that.name) && Objects.equals(cookingStyle, that.cookingStyle);
	}

	@Override
	public int hashCode() {
		return Objects.hash(name, cookingStyle);
	}

}
