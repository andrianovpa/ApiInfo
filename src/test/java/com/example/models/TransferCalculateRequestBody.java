package com.example.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// Тело POST-запроса для расчета комиссии (незаполненные поля сериализуются как null)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferCalculateRequestBody {

    // Обязательные тестовые параметры (5 полей)
    private Integer senderBankId;       // ID банка-отправителя
    private String countryCode;         // Код страны получателя
    private String acceptedCurrency;    // Код валюты приема
    private String withdrawCurrency;    // Код валюты выдачи
    private BigDecimal amount;          // Сумма перевода

    // Опциональные параметры (6 полей, передаются как null)
    private String recipientBankId;     // Идентификатор банка-получателя для адресных переводов
    private String operationType;       // Тип операции для расчета комиссии
    private Integer amountType;         // Тип суммы
    private Boolean feeCurrency;        // Код валюты комиссии
    private String lang;                // Не понял что за поле
    private String values;              // Additional values for generic operations type
}
