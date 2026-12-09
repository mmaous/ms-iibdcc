package com.iibdcc.ebankqueryservice.dtos;

import java.util.List;

public record BankAccountsResponse(List<BankAccountView> accounts) {
}
