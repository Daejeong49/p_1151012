package com.example.p_1151012.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.p_1151012.entity.NewMeal;
import com.example.p_1151012.entity.NewMealId;

// JpaRepository<> 中的第2個泛型參數要改成管理多個主鍵欄位的類別名稱
public interface NewMealDao extends JpaRepository<NewMeal, NewMealId>{

}
