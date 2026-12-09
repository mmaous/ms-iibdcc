package com.iibdcc.ebankqueryservice;

import com.iibdcc.ebankqueryservice.controllers.AccountQueryController;
import com.iibdcc.ebankqueryservice.dtos.AccountStatementResponse;
import com.iibdcc.ebankqueryservice.dtos.AccountTransactionView;
import com.iibdcc.ebankqueryservice.dtos.BankAccountsResponse;
import com.iibdcc.ebankqueryservice.dtos.BankAccountView;
import com.iibdcc.ebankqueryservice.entities.TransactionType;
import com.iibdcc.ebankqueryservice.queries.GetAccountStatement;
import com.iibdcc.ebankqueryservice.queries.GetAllAccounts;
import com.iibdcc.enums.AccountStatus;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.modelling.saga.ResourceInjector;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.serialization.SerializedObject;
import org.axonframework.serialization.jackson3.Jackson3Serializer;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CollectionQuerySerializationTest {

    private final Jackson3Serializer serializer = Jackson3Serializer.defaultSerializer();

    @Test
    void bankAccountsResponseRoundTripsTypedViewsThroughJackson3() {
        BankAccountView view = new BankAccountView(
                "acc-1", 1000.0, "MAD", AccountStatus.ACTIVATED, Instant.parse("2026-01-01T00:00:00Z")
        );
        BankAccountsResponse response = new BankAccountsResponse(new ArrayList<>(List.of(view)));

        SerializedObject<byte[]> serialized = serializer.serialize(response, byte[].class);
        Object deserialized = serializer.deserialize(serialized);

        BankAccountsResponse converted = ResponseTypes.instanceOf(BankAccountsResponse.class).convert(deserialized);
        assertEquals(1, converted.accounts().size());
        assertInstanceOf(BankAccountView.class, converted.accounts().getFirst());
        assertEquals(view, converted.accounts().getFirst());
    }

    @Test
    void accountStatementResponseRoundTripsTypedViewsThroughJackson3() {
        AccountTransactionView tx = new AccountTransactionView(
                "tx-1", "acc-1", Instant.parse("2026-01-01T00:00:00Z"), 250.0, "MAD", TransactionType.CREDIT
        );
        AccountStatementResponse response = new AccountStatementResponse(new ArrayList<>(List.of(tx)));

        SerializedObject<byte[]> serialized = serializer.serialize(response, byte[].class);
        Object deserialized = serializer.deserialize(serialized);

        AccountStatementResponse converted = ResponseTypes.instanceOf(AccountStatementResponse.class).convert(deserialized);
        assertEquals(1, converted.transactions().size());
        assertInstanceOf(AccountTransactionView.class, converted.transactions().getFirst());
        assertEquals(tx, converted.transactions().getFirst());
    }

    @Test
    void controllerUnwrapsCollectionResponses() {
        QueryGateway queryGateway = mock(QueryGateway.class);
        ResourceInjector resourceInjector = mock(ResourceInjector.class);
        AccountQueryController controller = new AccountQueryController(queryGateway, resourceInjector);

        BankAccountView account = new BankAccountView(
                "acc-1", 500.0, "MAD", AccountStatus.ACTIVATED, Instant.parse("2026-01-01T00:00:00Z")
        );
        AccountTransactionView tx = new AccountTransactionView(
                "tx-1", "acc-1", Instant.parse("2026-01-01T00:00:00Z"), 500.0, "MAD", TransactionType.CREDIT
        );

        when(queryGateway.query(any(GetAllAccounts.class), eq(ResponseTypes.instanceOf(BankAccountsResponse.class))))
                .thenReturn(CompletableFuture.completedFuture(new BankAccountsResponse(List.of(account))));
        when(queryGateway.query(any(GetAccountStatement.class), eq(ResponseTypes.instanceOf(AccountStatementResponse.class))))
                .thenReturn(CompletableFuture.completedFuture(new AccountStatementResponse(List.of(tx))));

        List<BankAccountView> accounts = controller.allAccounts().join();
        List<AccountTransactionView> statement = controller.accountStatement("acc-1");

        assertEquals(List.of(account), accounts);
        assertEquals(List.of(tx), statement);
    }
}
