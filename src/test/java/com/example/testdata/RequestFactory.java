package com.example.testdata;

import com.example.models.TransferCalculateRequestBody;

import java.math.BigDecimal;

public final class RequestFactory {

    private RequestFactory() {}

    // Формирует тело запроса с тестовыми параметрами и переданным кодом страны (незаполненные поля уйдут как null)
    public static TransferCalculateRequestBody createBodyWithCountry(String countryCode) {
        return TransferCalculateRequestBody.builder()
                .senderBankId(10400)
                .countryCode(countryCode)
                .acceptedCurrency("RUB")
                .withdrawCurrency("RUB")
                .amount(new BigDecimal("1000.00"))
                .build();
    }
}
