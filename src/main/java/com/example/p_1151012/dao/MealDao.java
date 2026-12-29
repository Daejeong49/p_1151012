package com.example.p_1151012.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.p_1151012.entity.Meal;

/**
 * 1. 必須是 interface（介面）：不是 class。Spring Boot 啟動時會自動幫你產生這個介面的實作物件<br>
 * 2. JpaRepository<Meal, String> 的兩個泛型參數：<br>
 * 2.1 第一個參數 Meal：你要操作的 Entity 類別名稱<br>
 * 2.2 第二個參數 String：該 Entity 主鍵（@Id）的資料型別。因為主鍵 name 是 String， 所以這裡必須填 String<br>
 * 3. @Repository 註解：雖然只要繼承了 JpaRepository，Spring 就會自動識別它，但加上 @Repository
 * 可以讓程式碼語意更明確，也能啟用 Spring 的資料庫例外轉換機制
 */
@Repository
public interface MealDao extends JpaRepository<Meal, String> {

	/*
	 * 1. @Modifying：告訴 Spring Data JPA 這是一條會修改資料（INSERT / UPDATE / DELETE）的語句，
	 *  而不是查詢（SELECT），加上 @Modifying 的方法回傳值只能是 void、int 或 Integer <br>
	 * 
	 * 2. @Transactional：資料庫寫入操作必須在交易（Transaction）內執行，否則會拋出 
	 *  TransactionRequiredException <br>
	 * 
	 * 3. 回傳值 int：代表這次 SQL 執行後「受影響的資料筆數」（成功新增 1 筆就會回傳 1）<br>
	 * 
	 * 4. :name（寫在 SQL 裡）：代表一個「佔位符（命名參數）」，意思是「這裡先留個空位，
	 * 等一下會把叫做 name 的值填進來」<br>
	 * 
	 * 5. @Param("name")（寫在 Java 參數前）：代表「貼標籤」，告訴 Spring Data JPA：
	 * 「把後面這個 Java 變數的值，對應到 SQL 裡叫做 name 的佔位符」<br>
	 * 
	 * 6. nativeQuery = true 與 false（預設值）的差別，在於你寫的查詢語句是給「資料庫」直接看，
	 * 還是給「JPA（Java 物件）」看。true 時語法中的對象是表和欄位名稱，false 時語法中的對象是類別
	 * 和屬性名稱
	 */
	@Modifying
	@Transactional
	@Query(value = "INSERT ignore INTO meal (name, price) VALUES (:name, :price)", nativeQuery = true)
	public int insertMeal(@Param("name") String name, @Param("price") Integer price);
	
	// 2. 修改餐點價格
    @Modifying
    @Transactional
    @Query(value = "UPDATE meal SET price = :price WHERE name = :name", nativeQuery = true)
    public int updatePriceByName(@Param("name") String name, @Param("price") int price);
    
    /*
     *  加上數字（例如 ?1、?2）叫做「位置參數（Positional Parameter）」，意思是按照 Java 
     *  方法參數的順序來對應填空:<br>
     *  ?1：代表填入 Java 方法中第 1 個參數的值（也就是 String name）<br>
     *  ?2：代表填入 Java 方法中第 2 個參數的值（也就是 int price）
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE meal SET price = ?2 WHERE name = ?1", nativeQuery = true)
    public int updatePriceByName1(//
    		String name, // <-- 第 1 個參數，對應 SQL 裡的 ?1
    		int price // <-- 第 2 個參數，對應 SQL 裡的 ?2
    		);

    // 3. 查詢特定餐點（回傳 Meal 物件方便同時取得名稱與價格）
    @Query(value = "SELECT name, price FROM meal WHERE name = :name", nativeQuery = true)
    public Meal getByName(@Param("name") String name);
    
    // nativeQuery = true 時，* 可以代表所有欄位
    @Query(value = "SELECT * FROM meal WHERE name = :name", nativeQuery = true)
    public Meal getByName1(@Param("name") String name);

    // 4. 查詢所有餐點: 多筆資料預設集合是 List 
    @Query(value = "SELECT name, price FROM meal", nativeQuery = true)
    public List<Meal> getAll();
}
