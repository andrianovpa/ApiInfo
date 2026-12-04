package com.example.specs;

import com.example.constants.Urls;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

public final class Specifications {

    private Specifications() {}

    // Базовая спецификация запроса: URL стенда, JSON-формат, логирование URI и прикрепление данных в Allure
    public static RequestSpecification requestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(Urls.BASE_URL)
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .log(LogDetail.URI)
                .build();
    }

    // Спецификация запроса с указанием конкретного эндпоинта (наследует базовые настройки)
    public static RequestSpecification requestSpec(String basePath) {
        return new RequestSpecBuilder()
                .addRequestSpecification(requestSpec())
                .setBasePath(basePath)
                .build();
    }

    // Базовая проверка ответа: ожидание HTTP 200 OK и логирование статуса
    public static ResponseSpecification responseSpec200() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .log(LogDetail.STATUS)
                .build();
    }
}
