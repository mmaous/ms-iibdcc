package com.iibdcc.ebankcommandservice.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;

public record CreateAccountRequestDTO(
        @Positive double initialBalance,
        @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency
) { }
