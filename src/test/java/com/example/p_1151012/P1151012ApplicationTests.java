package com.example.p_1151012;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.p_1151012.dao.MealDao;
import com.example.p_1151012.entity.Meal;
import com.example.p_1151012.service.MealService;

@SpringBootTest
class P1151012ApplicationTests {
	
	/*
	 * 託管(反轉控制、IoC): Spring Boot 在啟動時，就已經在背景（IoC 容器）自動幫你建立好 MealDao 的
	 * 實作物件(繼承了 JpaRepository)<br>
	 * 
	 * 依賴注入: 看到 @Autowired 後，Spring 就會自動去倉庫裡找出型別
	 * 符合 MealDao 的物件，並直接塞進這個變數裡（透過 Java 的反射機制），這整個過程就是標準的 
	 * DI（Dependency Injection，依賴注入）
	 */
	@Autowired
    private MealDao mealDao;
	
	@Autowired
    private MealService mealService;

	@Test
	void contextLoads() {
	}
	
	@Test
	public void insertMealTest() {
		// 1. 執行原生 SQL 新增資料
        int affectedRows = mealDao.insertMeal("排骨飯", 110);

        // 2. 驗證是否成功寫入 1 筆資料
        assertEquals(1, affectedRows);

        // 3. 驗證資料庫裡確實能查到這筆資料
        // findById: JPA 的語法
        // Optional<Meal>: 把 Meal 用 Optional 包起來的原因是強制讓使用者要處理從資料庫取回的資料是 NULL
        Optional<Meal> savedMeal = mealDao.findById("排骨飯");
        assertTrue(savedMeal.isPresent());
        // savedMeal.get():取得的是整筆資料(對應到類別 Meal)
        assertEquals(110, savedMeal.get().getPrice());
	}
	
	@Test
	public void addMealServiceTest() {
		mealService.addMeal(null, -100);
	}

}
