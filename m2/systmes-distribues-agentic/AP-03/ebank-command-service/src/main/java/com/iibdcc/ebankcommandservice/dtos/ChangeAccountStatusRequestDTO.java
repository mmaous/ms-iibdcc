package com.iibdcc.ebankcommandservice.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.iibdcc.enums.AccountStatus;

public record ChangeAccountStatusRequestDTO(
        @NotBlank String accountId,
        @NotNull AccountStatus status
) { }
