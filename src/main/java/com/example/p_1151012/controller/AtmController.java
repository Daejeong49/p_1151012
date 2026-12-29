package com.example.p_1151012.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.p_1151012.dto.AtmDto.*;
import com.example.p_1151012.service.AtmService;

@RestController
@RequestMapping("/atm")
public class AtmController {
    private final AtmService service;

    public AtmController(AtmService service) {
        this.service = service;
    }

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public BalanceResponse addInfo(@Valid @RequestBody Credentials req) {
        return service.addInfo(req.account(), req.password());
    }

    @PostMapping("/balance")
    public BalanceResponse getBalanceByAccount(@Valid @RequestBody Credentials req) {
        return service.getBalanceByAccount(req.account(), req.password());
    }

    @PatchMapping("/password")
    public BalanceResponse updatePasswordByAccount(@Valid @RequestBody ChangePassword req) {
        return service.updatePasswordByAccount(
            req.account(), req.password(), req.newPassword()
        );
    }

    @PostMapping("/deposit")
    public MoneyResponse deposit(@Valid @RequestBody MoneyRequest req) {
        return service.deposit(req.account(), req.password(), req.amount());
    }

    @PostMapping("/withdraw")
    public MoneyResponse withdraw(@Valid @RequestBody MoneyRequest req) {
        return service.withdraw(req.account(), req.password(), req.amount());
    }
}