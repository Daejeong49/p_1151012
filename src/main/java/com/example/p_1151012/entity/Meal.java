package com.example.p_1151012.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * '@' 符號叫做「註解」（Annotation）。你可以把它想像成貼在程式碼上的「便利貼」或「標籤」，
 *  用來告訴 Spring Boot 框架該如何處理這段程式，而不需要你手動寫一大堆設定檔<br>
 * @Entity 與 @Table(name = "meal")：標記這是一個 JPA 實體類別，並明確對應到資料庫的 meal 資料表，
 * 字串 meal 是表的名稱
 */
@Entity
@Table(name = "meal")
public class Meal {

	// @Id：因為你的 SQL 設定 PRIMARY KEY (name)，所以必須在 name 欄位加上 @Id
    // 對應 PRIMARY KEY (`name`) 與 varchar(20) NOT NULL，字串 name 是欄位名稱
    @Id
    @Column(name = "name", length = 20, nullable = false)
    private String name;

    /*
     * Integer: 因為資料表定義 price 允許為 NULL（DEFAULT NULL）， Java 的基本型別 int 
     * 無法存放 null 值（會報錯），改用包裝類別 Integer 才能安全對應資料庫的 NULL
     */
    // 對應 `price` int DEFAULT NULL
    @Column(name = "price")
    private Integer price;

    // 預設建構方法: JPA 規範要求必須有一個無參數建構方法，若無帶有參數的建構方法時，可省略
    public Meal() {
    }

    // Getters & Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }
}

