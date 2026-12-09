package com.iibdcc.ebankqueryservice.dtos;

import java.util.List;

public record AccountStatementResponse(List<AccountTransactionView> transactions) {
}
