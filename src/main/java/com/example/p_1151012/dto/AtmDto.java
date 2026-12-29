package com.example.p_1151012.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public final class AtmDto {
    private AtmDto() {}

    public static final String ACCOUNT = "[A-Za-z0-9_]{3,8}";
    public static final String PASSWORD = "[A-Za-z0-9_]{8,16}";

    public record Credentials(
        @NotNull @Pattern(regexp = ACCOUNT) String account,
        @NotNull @Pattern(regexp = PASSWORD) String password
    ) {}

    public record ChangePassword(
        @NotNull @Pattern(regexp = ACCOUNT) String account,
        @NotNull @Pattern(regexp = PASSWORD) String password,
        @NotNull @Pattern(regexp = PASSWORD) String newPassword
    ) {}

    public record MoneyRequest(
        @NotNull @Pattern(regexp = ACCOUNT) String account,
        @NotNull @Pattern(regexp = PASSWORD) String password,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2)
        BigDecimal amount
    ) {}

    public record BalanceResponse(String account, BigDecimal balance) {}

    public record MoneyResponse(String account, BigDecimal amount, BigDecimal balance) {}
}