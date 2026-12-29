package com.example.p_1151012.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.p_1151012.dao.MealDao;
import com.example.p_1151012.entity.Meal;

/**
 * 1. @Service：
 *    Spring 的定型註解（Stereotype Annotation），代表這是業務邏輯層元件。
 *    Spring 啟動時會掃描並將其註冊為 Bean 交由 IoC 容器管理，也方便搭配 AOP 與 @Transactional。
 *
 * 2. private final MealDao mealDao; + 建構子注入（不使用 @Autowired）：這是目前 Spring 官方明確建議的標準做法
 *    - final 確保依賴注入後不會被重新指派或意外修改，狀態更安全。
 *    - 建構子注入讓必要依賴明確，少了依賴時更容易及早發現，且在單元測試時可直接 new MealService(mockDao)。
 *    - 當類別只有一個建構子時，Spring 會自動用於注入，可省略 @Autowired。
 */
@Service
public class MealService {

    private final MealDao mealDao;

    public MealService(MealDao mealDao) {
        this.mealDao = mealDao;
    }

    /**
     * 新增單筆餐點並印出名稱與價格
     * 邏輯：呼叫 DAO 執行 INSERT，根據回傳受影響列數（rows > 0）判斷是否新增成功。
     */
    public void addMeal(String name, int price) {
    	// name == null 或 空字串 或 全空白字串
    	if (name == null || name.isBlank()) {
            System.out.println("新增餐點失敗：餐點名稱不可為空");
            return;
        }
        if (price <= 0) {
            System.out.println("新增餐點失敗：餐點價格必須要大於 0（傳入價格：" + price + "）");
            return;
        }
        // trim(): 去除前後空白，至於中間的空白是否要保留看文件說明
        String cleanName = name.trim();
        int rows = mealDao.insertMeal(cleanName, price);
        if (rows > 0) {
            System.out.println("新增餐點成功 -> 名稱：" + cleanName + "，價格：" + price);
        } else {
            System.out.println("新增餐點失敗 -> 名稱：" + cleanName);
        }
    }

    /**
     * 新增多筆餐點
     * 邏輯：
     * - 先檢查 meals 是否為 null 或空集合，避免空指標或無效迴圈。
     * - 加上 @Transactional，讓整批新增處於同一筆交易中，若中途發生例外可回滾，避免只新增一半。
     * - 逐筆呼叫 addMeal 重複利用新增與印出邏輯。
     */
    @Transactional
    public void addMeals(List<Meal> meals) {
        if (meals == null || meals.isEmpty()) {
            System.out.println("沒有可新增的餐點資料");
            return;
        }

        System.out.println("=== 開始批次新增餐點 ===");
        for (Meal meal : meals) {
        	// 因為 List 允許 null，若 meal 是 null 時，後續去呼叫 getName()/getPrice() 
        	//  會報空指針例外(NullPointerException)
            if (meal == null) {
                System.out.println("略過一筆空的餐點物件（meal 為 null）");
                continue;
            }
            addMeal(meal.getName(), meal.getPrice());
        }
        System.out.println("=== 批次新增完成 ===");
    }

    /**
     * 修改餐點價格，並印出修改前與修改後的餐點名稱與價格
     * 邏輯：
     * - 先用 getByName(name) 查詢原資料；若查不到就直接提示並結束，不執行無效更新。
     * - 保留修改前的舊價格 oldPrice，再呼叫 updatePriceByName(name, price) 更新。
     * - 更新成功後查詢修改後的資料（或搭配傳入的新價格）印出前後對比。
     */
    @Transactional
    public void updatePriceByName(String name, int price) {
        if (name == null || name.isBlank()) {
            System.out.println("修改價格失敗：餐點名稱不可為空");
            return;
        }
        if (price < 0) {
            System.out.println("修改價格失敗：餐點價格不可小於 0（傳入價格：" + price + "）");
            return;
        }

        String cleanName = name.trim();
        // 取得已存在於 DB 的舊餐點物件(一個 Meal 就是一筆資料)
        Meal beforeMeal = mealDao.getByName(cleanName);
        // 資料不存在，Meal 物件會是 null
        if (beforeMeal == null) {
            System.out.println("找不到餐點「" + cleanName + "」，無法修改價格");
            return;
        }

        // 因為是題目要求，所以要先取得舊價格
        Integer oldPrice = beforeMeal.getPrice();
        int rows = mealDao.updatePriceByName(cleanName, price);

        if (rows > 0) {
            Meal afterMeal = mealDao.getByName(cleanName);
            System.out.println("修改前 -> 名稱：" + beforeMeal.getName() + "，價格：" + oldPrice);
            if (afterMeal != null) {
                System.out.println("修改後 -> 名稱：" + afterMeal.getName() + "，價格：" + afterMeal.getPrice());
            } else {
                System.out.println("修改後 -> 名稱：" + cleanName + "，價格：" + price);
            }
        } else {
            System.out.println("修改價格失敗 -> 名稱：" + cleanName);
        }
    }

    /**
     * 查詢特定餐點價格並印出名稱與價格
     * 邏輯：呼叫 getByName(name) 查詢，有找到就印出資訊，沒找到就印出查無此餐點，最後回傳查詢結果。
     */
    public Meal getByName(String name) {
        if (name == null || name.isBlank()) {
            System.out.println("查詢失敗：餐點名稱不可為空");
            return null;
        }

        String cleanName = name.trim();
        Meal meal = mealDao.getByName(cleanName);
        if (meal != null) {
            System.out.println("查詢餐點 -> 名稱：" + meal.getName() + "，價格：" + meal.getPrice());
        } else {
            System.out.println("查無此餐點 -> 名稱：" + cleanName);
        }
        return meal;
    }

    /**
     * 查詢所有餐點價格並印出每一筆的名稱與價格
     * 邏輯：呼叫 getAll() 取得清單，先判斷是否為空集合，有資料則走迴圈逐筆印出，最後回傳清單。
     */
    public List<Meal> getAll() {
        List<Meal> meals = mealDao.getAll();
        System.out.println("=== 所有餐點清單 ===");
        if (meals == null || meals.isEmpty()) {
            System.out.println("目前沒有任何餐點資料");
        } else {
            for (Meal meal : meals) {
                System.out.println("名稱：" + meal.getName() + "，價格：" + meal.getPrice());
            }
        }
        return meals;
    }
}
