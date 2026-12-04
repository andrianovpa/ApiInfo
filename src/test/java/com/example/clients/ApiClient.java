package com.example.clients;

import com.example.constants.Endpoints;
import com.example.models.TransferCalculateRequestBody;
import com.example.specs.Specifications;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;

import java.util.Locale;

import static io.restassured.RestAssured.given;

// Клиент для отправки HTTP-запросов к методам API и фиксации шагов в Allure
public class ApiClient {

    @Step("Поиск страны по фильтру filter.term = {term}")
    public ValidatableResponse getCountriesByFilterTerm(String term) {
        return given()
                .spec(Specifications.requestSpec(Endpoints.COUNTRIES))
                .queryParam("filter.term", term)
                .when()
                .get()
                .then();
    }

    @Step("Расчет комиссии перевода для страны = {request.countryCode}")
    public ValidatableResponse transferCalculate(TransferCalculateRequestBody body) {
        return given()
                .spec(Specifications.requestSpec(Endpoints.TRANSFER_CALCULATE))
                .body(body)
                .when()
                .post()
                .then();
    }

    @Step("Поиск отделений по координатам lat={lat}, lon={lon} в радиусе {radius} м")
    public ValidatableResponse searchPosByLocation(double lat, double lon, int radius) {
        // Используем Locale.US, чтобы разделителем дробной части всегда была точка, а не запятая
        String locationParam = String.format(Locale.US, "%f,%f", lat, lon);

        return given()
                .spec(Specifications.requestSpec(Endpoints.POSES_SEARCH))
                .queryParam("location", locationParam)
                .queryParam("radius", radius)
                .when()
                .get()
                .then();
    }
}
