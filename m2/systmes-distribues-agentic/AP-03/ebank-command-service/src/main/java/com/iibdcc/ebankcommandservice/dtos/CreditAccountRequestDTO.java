package com.iibdcc.ebankcommandservice.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record CreditAccountRequestDTO(
        @NotBlank String accountId,
        @Positive double amount,
        @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency
) { }
