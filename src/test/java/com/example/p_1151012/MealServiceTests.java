package com.example.p_1151012;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.p_1151012.dao.MealDao;
import com.example.p_1151012.entity.Meal;
import com.example.p_1151012.service.MealService;

/**
 * MealService 單元測試： 透過 Mockito 模擬 MealDao，專注測試 MealService 自身的防呆條件、 流程判斷與 DAO
 * 呼叫行為，不依賴真實資料庫或 Spring 容器啟動。
 */
/*
 * 使用 Mockito 的核心目的，是讓你在寫單元測試（Unit Test）時，把「正在測試的類別」和 「它所依賴的其他元件（例如 DAO、外部
 * API、金流或寄信服務）」隔離開來。以剛才的 MealService 來說， 它依賴 MealDao 去跟資料庫互動。如果不用 Mockito，要測
 * MealService 就得準備真實的 MySQL 資料庫與測試資料，不僅速度慢，還可能因為資料庫連線、資料殘留或測試順序而失敗。
 */
/*
 * @ExtendWith(MockitoExtension.class)：讓 JUnit 5 啟用 Mockito 註解支援（如 @Mock），
 * 不需要啟動整個 Spring 容器。
 */
@ExtendWith(MockitoExtension.class)
public class MealServiceTests {

	// 模擬 DAO 介面，由 Mockito 產生假物件
	@Mock
	private MealDao mealDao;

	// 真正要測試的目標類別
	private MealService mealService;

	// @BeforeEach: 每個測試方法執行前會先執行的方法
	@BeforeEach
	void setUp() {
		// 每個測試方法執行前都建立新的 MealService 實例，避免測試彼此殘留狀態
		// 這也驗證了建構子注入（不使用 @Autowired）在單元測試時的便利性
		mealService = new MealService(mealDao);
	}

	// 測試輔助方法：快速建立 Meal 物件，減少重複建構程式碼
	private Meal createMeal(String name, Integer price) {
		Meal meal = new Meal();
		meal.setName(name);
		meal.setPrice(price);
		return meal;
	}

	// ==================== addMeal 測試 ====================

	/*
	 * @DisplayName: 替測試類別或測試方法設定一個「人類易讀的顯示名稱」，讓測試報告、IDE 測試面板 或 CI/CD 紀錄看起來更清楚
	 */
	@Test
	@DisplayName("新增單筆餐點 - 參數合法且新增成功（會去除前後空白）")
	public void addMeal_success() {
		// when(...).thenReturn(...)（Stubbing 模擬回傳）：假裝 mealDao 查到或新增/更新了資料，控制測試情境。
		// 設定當 insertMeal("牛肉麵", 150) 被呼叫時，模擬影響 1 筆資料列
		when(mealDao.insertMeal("牛肉麵", 150)).thenReturn(1);

		// 傳入前後有空白的名稱與合法價格
		mealService.addMeal("  牛肉麵  ", 150);

		/* - verify: Mockito 的「行為驗證（Verification）」語法，用來檢查測試執行完後，mealDao 
		 * 這個模擬物件到底有沒有照你的預期被呼叫，這行程式碼就是驗證確實有呼叫 insertMeal 
		 * 且傳入的是 trim 後的 "牛肉麵" 與 150
		 * - times(1)：剛好被呼叫 1 次
		 */
		verify(mealDao, times(1)).insertMeal("牛肉麵", 150);
	}

	@Test
	@DisplayName("新增單筆餐點 - 名稱為空白時應攔截且不呼叫 DAO")
	public void addMeal_blankName_shouldNotInsert() {
		// 名稱只有空白，應在防呆階段直接 return
		mealService.addMeal("   ", 100);

		/* - never()：完全不被呼叫（等同 times(0)），驗證 insertMeal 完全沒有被呼叫
		 * - anyString()：Mockito 的參數匹配器（Argument Matcher），意思是「第一個參數只要是 String（含 null）都可以算符合」。
		 * - anyInt()：同樣是參數匹配器，意思是「第二個參數只要是 int 都可以算符合」。
		 */
		// 不管傳什麼 String 和什麼 int，mealDao.insertMeal(...) 這支方法在這次測試中都絕對不能被呼叫
		// 半次！」，因為測試的餐點名稱是全空白字串，不符合
		verify(mealDao, never()).insertMeal(anyString(), anyInt());
	}

	@Test
	@DisplayName("新增單筆餐點 - 價格小於 0 時應攔截且不呼叫 DAO")
	public void addMeal_negativePrice_shouldNotInsert() {
		// 價格為負數（-10），應在防呆階段直接 return
		mealService.addMeal("滷肉飯", -10);

		// 驗證不會寫入資料庫
		verify(mealDao, never()).insertMeal(anyString(), anyInt());
	}

	// ==================== addMeals 測試 ====================

	@Test
	@DisplayName("新增多筆餐點 - 正常清單（含一筆 null 元素時會略過並繼續處理其他筆）")
	public void addMeals_withValidMealsAndNullItem() {
		Meal m1 = createMeal("排骨飯", 120);
		Meal m2 = createMeal("紅茶", 30);

		when(mealDao.insertMeal("排骨飯", 120)).thenReturn(1);
		when(mealDao.insertMeal("紅茶", 30)).thenReturn(1);

		// 清單中間放一筆 null，測試迴圈防呆是否能安全略過而不拋出 NullPointerException
		mealService.addMeals(Arrays.asList(m1, null, m2));

		// 驗證合法的兩筆都有被新增，且總共只呼叫 insertMeal 2 次
		verify(mealDao, times(1)).insertMeal("排骨飯", 120);
		verify(mealDao, times(1)).insertMeal("紅茶", 30);
		verify(mealDao, times(2)).insertMeal(anyString(), anyInt());
	}

	@Test
	@DisplayName("新增多筆餐點 - 清單為空時不呼叫 DAO")
	public void addMeals_emptyList_shouldNotInsert() {
		mealService.addMeals(Collections.emptyList());

		verify(mealDao, never()).insertMeal(anyString(), anyInt());
	}

	// ==================== updatePriceByName 測試 ====================

	@Test
	@DisplayName("修改餐點價格 - 餐點存在且更新成功（會先查舊資料、更新、再查新資料）")
	public void updatePriceByName_success() {
		Meal before = createMeal("雞腿飯", 110);
		Meal after = createMeal("雞腿飯", 130);

		// 第一次呼叫 getByName 回傳修改前的雞腿飯（110），第二次呼叫回傳修改後的（130）
		when(mealDao.getByName("雞腿飯")).thenReturn(before, after);
		when(mealDao.updatePriceByName("雞腿飯", 130)).thenReturn(1);

		mealService.updatePriceByName("雞腿飯", 130);

		// 驗證查詢 2 次、更新 1 次
		verify(mealDao, times(2)).getByName("雞腿飯");
		verify(mealDao, times(1)).updatePriceByName("雞腿飯", 130);
	}

	@Test
	@DisplayName("修改餐點價格 - 查無餐點時不執行更新")
	public void updatePriceByName_mealNotFound_shouldNotUpdate() {
		// 模擬資料庫查不到該餐點
		when(mealDao.getByName("不存在餐點")).thenReturn(null);

		mealService.updatePriceByName("不存在餐點", 120);

		// 查過一次但沒有找到，因此不應該執行 updatePriceByName
		verify(mealDao, times(1)).getByName("不存在餐點");
		verify(mealDao, never()).updatePriceByName(anyString(), anyInt());
	}

	@Test
	@DisplayName("修改餐點價格 - 價格為負數時直接攔截且不查也不改")
	public void updatePriceByName_negativePrice_shouldNotUpdate() {
		mealService.updatePriceByName("雞腿飯", -50);

		// 參數防呆在最前面，因此連查詢與更新都不會執行
		verify(mealDao, never()).getByName(anyString());
		verify(mealDao, never()).updatePriceByName(anyString(), anyInt());
	}

	// ==================== getByName 測試 ====================

	@Test
	@DisplayName("查詢特定餐點 - 有找到資料並回傳 Meal")
	public void getByName_found() {
		Meal expected = createMeal("炒飯", 90);
		when(mealDao.getByName("炒飯")).thenReturn(expected);

		Meal actual = mealService.getByName("炒飯");

		// 驗證回傳物件內容符合預期
		assertNotNull(actual);
		assertEquals("炒飯", actual.getName());
		assertEquals(90, actual.getPrice());
		verify(mealDao, times(1)).getByName("炒飯");
	}

	@Test
	@DisplayName("查詢特定餐點 - 名稱為 null 時回傳 null 且不查 DB")
	public void getByName_nullName_shouldReturnNull() {
		Meal actual = mealService.getByName(null);

		assertNull(actual);
		verify(mealDao, never()).getByName(anyString());
	}

	// ==================== getAll 測試 ====================

	@Test
	@DisplayName("查詢所有餐點 - 回傳多筆餐點清單")
	public void getAll_returnsMeals() {
		List<Meal> mockList = Arrays.asList(createMeal("水餃", 70), createMeal("酸辣湯", 45));
		when(mealDao.getAll()).thenReturn(mockList);

		List<Meal> result = mealService.getAll();

		assertEquals(2, result.size());
		assertEquals("水餃", result.get(0).getName());
		verify(mealDao, times(1)).getAll();
	}

	@Test
	@DisplayName("查詢所有餐點 - 無資料時回傳空清單")
	public void getAll_emptyList() {
		when(mealDao.getAll()).thenReturn(Collections.emptyList());

		List<Meal> result = mealService.getAll();

		assertNotNull(result);
		assertTrue(result.isEmpty());
		verify(mealDao, times(1)).getAll();
	}
}
