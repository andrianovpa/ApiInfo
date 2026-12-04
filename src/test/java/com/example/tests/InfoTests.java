package com.example.tests;

import com.example.clients.ApiClient;
import com.example.models.PosItem;
import com.example.models.TransferCalculateRequestBody;
import com.example.specs.Specifications;
import com.example.testdata.RequestFactory;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Feature("API поиска отделений и расчета комиссий")
public class InfoTests {

    private final ApiClient apiClient = new ApiClient();

    @Test
    @Story("Расчет комиссии")
    @DisplayName("Получение кода страны и проверка наличия acceptedTotalFee в ответе")
    public void testFindCountryAndTransferCalculate () {
        String countryName = "Армения";

        // Запрашиваем список стран с фильтром по названию и вытаскиваем countryCode для точного совпадения
        String countryCode = apiClient.getCountriesByFilterTerm(countryName)
                .spec(Specifications.responseSpec200())
                .extract()
                .jsonPath()
                .param("searchName", countryName)
                .getString("items.find { it.name == searchName }.countryCode");

        assertNotNull(countryCode, "Не удалось получить код страны для: " + countryName);

        // Собираем тело запроса с полученным кодом страны и обязательными null-полями
        TransferCalculateRequestBody requestBody = RequestFactory.createBodyWithCountry(countryCode);

        // Отправляем запрос, проверяем статус 200 и забираем значение комиссии из первого элемента массива fees
        BigDecimal acceptedTotalFee = apiClient.transferCalculate(requestBody)
                .spec(Specifications.responseSpec200())
                .body("fees[0].acceptedTotalFee", notNullValue())
                .extract()
                .jsonPath()
                .getObject("fees[0].acceptedTotalFee", BigDecimal.class);

        assertNotNull(acceptedTotalFee, "В ответе отсутствует значение acceptedTotalFee");
        Allure.addAttachment("acceptedTotalFee", String.valueOf(acceptedTotalFee));
    }

    @Test
    @Story("Геопоиск отделений")
    @DisplayName("Поиск ближайшего отделения к заданному адресу и сверка адреса")
    public void testFindNearestPosAndCheckAddress() {
        // Координаты тестового адреса (г. Балашиха, ул. Дмитриева, 34) и радиус поиска в метрах
        double targetLat = 55.834846;
        double targetLon = 37.934417;
        int radius = 5000;
        String expectedAddress = "Московская область, Балашиха, Советская, 13";

        // Получаем все точки в заданном радиусе и маппим массив items в список моделей PosItem
        List<PosItem> items = apiClient.searchPosByLocation(targetLat, targetLon, radius)
                .spec(Specifications.responseSpec200())
                .extract()
                .jsonPath()
                .getList("items", PosItem.class);

        assertFalse(items.isEmpty(), "Список отделений в радиусе " + radius + " м пуст");

        // Вычисляем поправочный коэффициент для долготы на текущей широте
        double cosLat = Math.cos(Math.toRadians(targetLat));

        // Ищем точку с минимальным расстоянием от опорных координат по теореме Пифагора (Math.hypot)
        PosItem nearestPos = items.stream()
                .filter(p -> p.getLocation() != null
                        && p.getLocation().getLat() != null
                        && p.getLocation().getLon() != null)
                .min(Comparator.comparingDouble(p -> Math.hypot(
                        p.getLocation().getLat() - targetLat,
                        (p.getLocation().getLon() - targetLon) * cosLat
                )))
                .orElseThrow(() -> new AssertionError("В ответе нет ни одной точки с заполненными координатами"));

        Allure.addAttachment("Ближайшее отделение",
                "ID: " + nearestPos.getId() + ", Адрес: " + nearestPos.getAddress());

        // Сверяем адрес найденной ближайшей точки с ожидаемым
        assertEquals(expectedAddress, nearestPos.getAddress(),
                "Адрес ближайшего отделения не совпадает с ожидаемым");
    }
}
