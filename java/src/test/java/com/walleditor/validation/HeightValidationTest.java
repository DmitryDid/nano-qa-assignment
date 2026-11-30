package com.walleditor.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static com.walleditor.validation.WallField.HEIGHT;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Проверка высоты стены")
class HeightValidationTest {

    @DisplayName("V04 · Проверить, что стена проходит валидацию на нижней и верхней границах высоты")
    @ParameterizedTest(name = "{0} · {1} {2}")
    @CsvSource(textBlock = """
            # Сценарий,      Единица,      Высота,  Толщина,  Длина,  Ширина проёмов
            Нижняя граница,  MILLIMETERS,  2000,    510,      5000,   1500
            Верхняя граница, MILLIMETERS,  6000,    510,      5000,   1500
            Нижняя граница,  CENTIMETERS,  200,     51,       500,    150
            Верхняя граница, CENTIMETERS,  600,     51,       500,    150
            Нижняя граница,  METERS,       2,       0.51,     5,      1.5
            Верхняя граница, METERS,       6,       0.51,     5,      1.5
            """)
    void acceptsBoundaryHeights(String scenario, LengthUnit unit, double height,
                                double thickness, double length, double openingsWidth) {
        WallParameters wall = new WallParameters()
                .setMaterial(Material.BRICK)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(openingsWidth)
                .setLoadBearing(false);
        ValidationResult result = WallValidator.validate(wall);

        assertTrue(result.isValid());
        assertEquals(0, result.getErrors().size());
    }

    @DisplayName("V04 · Проверить отказ с ошибкой HEIGHT при высоте ниже минимума или выше максимума")
    @ParameterizedTest(name = "{0} · {1} {2}")
    @CsvSource(textBlock = """
            # Сценарий,      Единица,      Высота,  Толщина,  Длина,  Ширина проёмов
            Ниже минимума,   MILLIMETERS,  1999,    510,      5000,   1500
            Выше максимума,  MILLIMETERS,  6001,    510,      5000,   1500
            Ниже минимума,   CENTIMETERS,  199.9,   51,       500,    150
            Выше максимума,  CENTIMETERS,  600.1,   51,       500,    150
            Ниже минимума,   METERS,       1.999,   0.51,     5,      1.5
            Выше максимума,  METERS,       6.001,   0.51,     5,      1.5
            """)
    void rejectsHeightsOutsideRange(String scenario, LengthUnit unit, double height,
                                    double thickness, double length, double openingsWidth) {
        WallParameters wall = new WallParameters()
                .setMaterial(Material.BRICK)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(openingsWidth)
                .setLoadBearing(false);
        ValidationResult result = WallValidator.validate(wall);

        assertFalse(result.isValid());
        assertEquals(
                List.of(new ValidationError(HEIGHT, "Высота должна быть от 2000 до 6000 мм")),
                result.getErrors());
    }
}
