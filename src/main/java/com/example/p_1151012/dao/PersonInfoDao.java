package com.example.p_1151012.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.example.p_1151012.entity.PersonInfo;

public interface PersonInfoDao extends JpaRepository<PersonInfo, String> {

	// 1. 新增單筆個人資訊
	@Modifying
	@Transactional
	@Query(value = "INSERT INTO person_info (id, user_name, user_age, city) "//
			+ " VALUES (:id, :userName, :userAge, :city)", nativeQuery = true)
	public int insertPersonInfo(//
			@Param("id") String id, //
			@Param("userName") String userName,//
			@Param("userAge") int userAge, //
			@Param("city") String city);

	// 2. 透過 id 更新 user_name、user_age、city（預設值 null 或 0 則維持原值不更新）
	/*
	 * """ 是 Java 15 正式引入的「文字區塊（Text Blocks）」語法，開頭一個 """ 代表多行字串開始，
	 * 結尾一個 """ 代表多行字串結束，好處
	 * 1. 不用一直寫 + 和 \n 換行拼接
	 * 2. 保留縮排與排版，閱讀更清楚
	 */
	// WHEN :userName IS NULL OR TRIM(:userName) = ''：如果傳進來的 userName 是 null，或是去掉前後空白後變成空字串 ''
	// THEN user_name：那就把資料庫裡原本的 user_name 再寫回去（等於不更新）
	// ELSE TRIM(:userName)：否則就用去掉前後空白後的新 userName 更新
	@Modifying
	@Transactional
	@Query(value = """
			UPDATE person_info
			SET
			    user_name = CASE
			        WHEN :userName IS NULL OR TRIM(:userName) = '' THEN user_name
			        ELSE TRIM(:userName)
			    END,
			    user_age = CASE
			        WHEN :userAge = 0 THEN user_age
			        ELSE :userAge
			    END,
			    city = CASE
			        WHEN :city IS NULL THEN city
			        ELSE TRIM(:city)
			    END
			WHERE id = :id
			""", nativeQuery = true)
	public int updatePersonInfoById(//
			@Param("id") String id, //
			@Param("userName") String userName,//
			@Param("userAge") int userAge, //
			@Param("city") String city);

	// 3. 取得所有個人資訊
	@Query(value = "SELECT * FROM person_info", nativeQuery = true)
	public List<PersonInfo> getAll();

	// 4. 透過 id 取得對應的個人資訊
	@Query(value = "SELECT * FROM person_info WHERE id = :id", nativeQuery = true)
	public PersonInfo getById(@Param("id") String id);

	// 5. 找出年紀大於輸入條件的所有資訊
	@Query(value = "SELECT * FROM person_info WHERE user_age > :age", nativeQuery = true)
	public List<PersonInfo> findByAgeGreaterThan(@Param("age") int age);
}