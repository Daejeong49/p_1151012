package com.example.p_1151012.service;

import java.math.BigDecimal;
import java.sql.SQLException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.p_1151012.dao.AtmDao;
import com.example.p_1151012.dto.AtmDto;
import com.example.p_1151012.dto.AtmDto.BalanceResponse;
import com.example.p_1151012.dto.AtmDto.MoneyResponse;
import com.example.p_1151012.entity.Atm;

@Service
public class AtmService {
    private static final BigDecimal MAX_BALANCE = new BigDecimal("99999999.99");
    private final AtmDao dao;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AtmService(AtmDao dao) {
        this.dao = dao;
    }

    @Transactional
    public BalanceResponse addInfo(String account, String password) {
        validateCredentials(account, password);
        try {
            dao.insertAccount(account, encoder.encode(password));
        } catch (DataIntegrityViolationException e) {
            for (Throwable cause = e; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && sql.getErrorCode() == 1062) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "帳號已存在");
                }
            }
            throw e;
        }
        return new BalanceResponse(account, new BigDecimal("0.00"));
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalanceByAccount(String account, String password) {
        Atm atm = authenticate(account, password, false);
        return new BalanceResponse(atm.getAccount(), atm.getBalance());
    }

    @Transactional
    public BalanceResponse updatePasswordByAccount(
        String account, String password, String newPassword
    ) {
        validatePassword(newPassword);
        Atm atm = authenticate(account, password, true);
        dao.updatePassword(atm.getAccount(), encoder.encode(newPassword));
        return new BalanceResponse(atm.getAccount(), atm.getBalance());
    }

    @Transactional
    public MoneyResponse deposit(String account, String password, BigDecimal amount) {
        validateAmount(amount);
        Atm atm = authenticate(account, password, true);

        BigDecimal newBalance = atm.getBalance().add(amount);
        if (newBalance.compareTo(MAX_BALANCE) > 0) {
            throw badRequest("存款後餘額超過上限");
        }

        dao.updateBalance(atm.getAccount(), newBalance);
        return new MoneyResponse(atm.getAccount(), amount, newBalance);
    }

    @Transactional
    public MoneyResponse withdraw(String account, String password, BigDecimal amount) {
        validateAmount(amount);
        Atm atm = authenticate(account, password, true);

        if (atm.getBalance().compareTo(amount) < 0) {
            throw badRequest("餘額不足");
        }

        BigDecimal newBalance = atm.getBalance().subtract(amount);
        dao.updateBalance(atm.getAccount(), newBalance);
        return new MoneyResponse(atm.getAccount(), amount, newBalance);
    }

    private Atm authenticate(String account, String password, boolean lockForUpdate) {
        validateCredentials(account, password);
        Atm atm = (lockForUpdate
            ? dao.selectAccountForUpdate(account)
            : dao.selectAccount(account))
            .orElseThrow(this::invalidCredentials);

        if (!encoder.matches(password, atm.getPassword())) {
            throw invalidCredentials();
        }
        return atm;
    }

    private void validateCredentials(String account, String password) {
        if (account == null || !account.matches(AtmDto.ACCOUNT)) {
            throw badRequest("帳號格式錯誤");
        }
        validatePassword(password);
    }

    private void validatePassword(String password) {
        if (password == null || !password.matches(AtmDto.PASSWORD)) {
            throw badRequest("密碼格式錯誤");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0
            || amount.scale() > 2 || amount.compareTo(MAX_BALANCE) > 0) {
            throw badRequest("金額必須大於 0、最多兩位小數，且不得超過上限");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "帳號或密碼錯誤");
    }
}