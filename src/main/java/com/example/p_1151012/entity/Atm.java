package com.example.p_1151012.entity;

import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "atm")
public class Atm {
    @Id
    @Column(name = "account", length = 20)
    private String account;

    @Column(name = "password", length = 60, nullable = false)
    private String password;

    @Column(name = "balance", precision = 10, scale = 2, nullable = false)
    private BigDecimal balance;

    protected Atm() {}

    public String getAccount() { return account; }
    public String getPassword() { return password; }
    public BigDecimal getBalance() { return balance; }
}