package com.example.p_1151012.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.p_1151012.dao.PersonInfoDao;
import com.example.p_1151012.dto.CreatePersonInfoRequest;
import com.example.p_1151012.dto.ServiceResponse;
import com.example.p_1151012.dto.UpdatePersonInfoRequest;
import com.example.p_1151012.entity.PersonInfo;

@Service
public class PersonInfoService {

	private final PersonInfoDao personInfoDao;

	public PersonInfoService(PersonInfoDao personInfoDao) {
		this.personInfoDao = personInfoDao;
	}

	/*
	 * - Spring 預設只有在遇到以下兩種例外時，才會自動觸發資料庫交易 rollback：
	 * 1. RuntimeException  2. Error <br>
	 * 
	 * - 如果不指定 rollbackFor = Exception.class，當方法內 寫入/更新/刪除 資料庫後，接著拋出一個受檢
	 * 例外（如 IOException 或自訂的 BusinessException extends Exception），Spring 
	 * 預設""不會""回溯，導致前面已經執行的 SQL 變更可能被保留下來，造成資料不一致。
	 */
	// 1. 創建 1 ~ 多筆資訊（只能新增新資訊，回傳被創建的資訊與訊息）
	@Transactional(rollbackFor = Exception.class)
	public ServiceResponse<List<PersonInfo>> createPersonInfos(CreatePersonInfoRequest request) {
		List<PersonInfo> createdList = new ArrayList<>();
		List<String> skippedIds = new ArrayList<>();
		List<String> invalidIds = new ArrayList<>();

		for (PersonInfo item : request.getPersons()) {
			if (item == null) {
				invalidIds.add("(null 物件)");
				continue;
			}

			String cleanId = item.getId().strip();
			String cleanName = item.getUserName().strip();
			String cleanCity = (item.getCity() == null) ? null : item.getCity().strip();
			int userAge = item.getUserAge();

			// 只能新增新資訊：若 id 已存在則跳過
			PersonInfo existing = personInfoDao.getById(cleanId);
			if (existing != null) {
				skippedIds.add(cleanId);
				continue;
			}

			int rows = personInfoDao.insertPersonInfo(cleanId, cleanName, userAge, cleanCity);
			if (rows > 0) {
				createdList.add(new PersonInfo(cleanId, cleanName, userAge, cleanCity));
			}
		}

		StringBuilder msgBuilder = new StringBuilder();
		msgBuilder.append("成功建立 ").append(createdList.size()).append(" 筆個人資訊");
		if (!skippedIds.isEmpty()) {
			msgBuilder.append("；略過已存在的 id：").append(skippedIds);
		}
		if (!invalidIds.isEmpty()) {
			msgBuilder.append("；資料不合法略過：").append(invalidIds);
		}
		String message = msgBuilder.toString();

		if (createdList.isEmpty()) {
			return ServiceResponse.badRequest(message);
		}
		return ServiceResponse.success(message, createdList);
	}

	// 2. 透過 id 更新 userName、userAge、city（預設值 null 或 0 由 DAO 的 CASE WHEN 判斷不更新）
	@Transactional(rollbackFor = Exception.class)
	public ServiceResponse<PersonInfo> updateById(UpdatePersonInfoRequest request) {
		String cleanId = request.getId().strip();
		int userAge = request.getUserAge();

		PersonInfo current = personInfoDao.getById(cleanId);
		if (current == null) {
			return ServiceResponse.notFound("更新失敗：找不到 id 為「" + cleanId + "」的資料");
		}

		int rows = personInfoDao.updatePersonInfoById(cleanId, request.getUserName(), userAge, request.getCity());
		if (rows > 0) {
			PersonInfo updated = personInfoDao.getById(cleanId);
			return ServiceResponse.success("更新成功", updated);
		}

		return ServiceResponse.badRequest("更新失敗 -> id: " + cleanId);
	}

	// 3. 取得所有資訊
	public ServiceResponse<List<PersonInfo>> getAll() {
		List<PersonInfo> list = personInfoDao.getAll();
		if (list == null || list.isEmpty()) {
			return ServiceResponse.success("目前沒有任何個人資訊", List.of());
		}
		return ServiceResponse.success("查詢成功，共 " + list.size() + " 筆個人資訊", list);
	}

	// 4. 透過 id 取得對應的個人資訊
	public ServiceResponse<PersonInfo> getById(String id) {
		if (id == null || id.isBlank()) {
			return ServiceResponse.badRequest("查詢失敗：id 不可為空");
		}

		String cleanId = id.strip();
		PersonInfo info = personInfoDao.getById(cleanId);
		if (info != null) {
			return ServiceResponse.success("查詢成功", info);
		}

		return ServiceResponse.notFound("查無此 id 的個人資訊：" + cleanId);
	}

	// 5. 找出年紀大於輸入條件的所有資訊
	public ServiceResponse<List<PersonInfo>> getByAgeGreaterThan(int age) {
		List<PersonInfo> list = personInfoDao.findByAgeGreaterThan(age);
		if (list == null || list.isEmpty()) {
			return ServiceResponse.success("查無年紀大於 " + age + " 的個人資訊", List.of());
		}
		return ServiceResponse.success("查詢成功，共找到 " + list.size() + " 筆年紀大於 " + age + " 的資料", list);
	}
}