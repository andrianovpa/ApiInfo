package com.example.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

// Модель элемента из массива items при поиске отделений (игнорируем лишние поля ответа)
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PosItem {

    private Integer id;
    private String name;
    private String address;
    private Location location;

    // Вложенный объект координат точки из JSON
    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {
        private Double lat;
        private Double lon;
    }
}
