package com.walleditor.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static com.walleditor.validation.WallField.LENGTH;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Проверка длины стены")
class LengthValidationTest {

    // TODO-04. Уточнить у Анны П. и методологов, достаточно ли условия «длина > 0» или нужны пределы.
    // Зафиксировать исход для 1 мм. Для новых пределов проверить границы и соседние значения в мм, см и м.
    @DisplayName("V05 · Проверить, что стена без проёмов проходит валидацию при малой положительной длине")
    @ParameterizedTest(name = "{0} · {1} {2}")
    @CsvSource(textBlock = """
            # Сценарий,                 Единица,      Длина,  Толщина,  Высота
            Малая положительная длина,  MILLIMETERS,  1,      510,      3000
            Малая положительная длина,  CENTIMETERS,  0.1,    51,       300
            Малая положительная длина,  METERS,       0.001,  0.51,     3
            """)
    void acceptsPositiveLength(String scenario, LengthUnit unit, double length,
                               double thickness, double height) {
        WallParameters wall = new WallParameters()
                .setMaterial(Material.BRICK)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(0)
                .setLoadBearing(false);
        ValidationResult result = WallValidator.validate(wall);

        assertTrue(result.isValid());
        assertEquals(0, result.getErrors().size());
    }

    @DisplayName("V05 · Проверить отказ с ошибкой LENGTH при нулевой или отрицательной длине стены")
    @ParameterizedTest(name = "{0} · {1} {2}")
    @CsvSource(textBlock = """
            # Сценарий,           Единица,      Длина,   Толщина,  Высота
            Отрицательная длина,  MILLIMETERS,  -1,      510,      3000
            Нулевая длина,        MILLIMETERS,  0,       510,      3000
            Отрицательная длина,  CENTIMETERS,  -0.1,    51,       300
            Нулевая длина,        CENTIMETERS,  0,       51,       300
            Отрицательная длина,  METERS,       -0.001,  0.51,     3
            Нулевая длина,        METERS,       0,       0.51,     3
            """)
    void rejectsNonPositiveLength(String scenario, LengthUnit unit, double length,
                                  double thickness, double height) {
        WallParameters wall = new WallParameters()
                .setMaterial(Material.BRICK)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(0)
                .setLoadBearing(false);
        ValidationResult result = WallValidator.validate(wall);

        assertFalse(result.isValid());
        // TODO-07. Уточнить у Анны П. и Сергея В., проверяется ли доля проёмов при длине <= 0.
        // Зафиксировать ожидаемые ошибки для нулевой и отрицательной длины и сверять полный список в V05.
        assertEquals(
                List.of(new ValidationError(LENGTH, "Длина должна быть больше нуля")),
                result.getErrors());
    }
}
