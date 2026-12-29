package com.example.p_1151012.dao;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.p_1151012.entity.Atm;

public interface AtmDao extends JpaRepository<Atm, String> {

    @Modifying
    @Query(value = """
        INSERT INTO atm (account, password, balance)
        VALUES (:account, :hash, 0.00)
        """, nativeQuery = true)
    int insertAccount(@Param("account") String account, @Param("hash") String hash);

    @Query(value = """
        SELECT account, password, balance FROM atm WHERE account = :account
        """, nativeQuery = true)
    Optional<Atm> selectAccount(@Param("account") String account);

    @Query(value = """
        SELECT account, password, balance FROM atm
        WHERE account = :account FOR UPDATE
        """, nativeQuery = true)
    Optional<Atm> selectAccountForUpdate(@Param("account") String account);

    @Modifying
    @Query(value = """
        UPDATE atm SET password = :hash WHERE account = :account
        """, nativeQuery = true)
    int updatePassword(@Param("account") String account, @Param("hash") String hash);

    @Modifying
    @Query(value = """
        UPDATE atm SET balance = :balance WHERE account = :account
        """, nativeQuery = true)
    int updateBalance(
        @Param("account") String account, @Param("balance") BigDecimal balance
    );
}