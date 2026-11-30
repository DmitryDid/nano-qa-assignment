package com.walleditor.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static com.walleditor.validation.WallField.THICKNESS;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Проверка толщины стены")
class ThicknessValidationTest {

    @DisplayName("V01 · Проверить, что граничная толщина допустима для выбранного материала")
    @ParameterizedTest(name = "{0} · {1} · {2} · толщина {3}")
    @CsvSource(textBlock = """
            # Сценарий,       Единица,      Материал,          Толщина,  Высота,  Длина,  Ширина проёмов
            Нижняя граница,   MILLIMETERS,  CONCRETE,          100,      3000,    5000,   1500
            Нижняя граница,   MILLIMETERS,  BRICK,             120,      3000,    5000,   1500
            Верхняя граница,  MILLIMETERS,  BRICK,             770,      3000,    5000,   1500
            Нижняя граница,   MILLIMETERS,  AERATED_CONCRETE,  75,       3000,    5000,   1500
            Верхняя граница,  MILLIMETERS,  AERATED_CONCRETE,  500,      3000,    5000,   1500
            Нижняя граница,   MILLIMETERS,  WOOD,              50,       3000,    5000,   1500
            Верхняя граница,  MILLIMETERS,  WOOD,              300,      3000,    5000,   1500
            Нижняя граница,   CENTIMETERS,  CONCRETE,          10,       300,     500,    150
            Нижняя граница,   CENTIMETERS,  BRICK,             12,       300,     500,    150
            Верхняя граница,  CENTIMETERS,  BRICK,             77,       300,     500,    150
            Нижняя граница,   CENTIMETERS,  AERATED_CONCRETE,  7.5,      300,     500,    150
            Верхняя граница,  CENTIMETERS,  AERATED_CONCRETE,  50,       300,     500,    150
            Нижняя граница,   CENTIMETERS,  WOOD,              5,        300,     500,    150
            Верхняя граница,  CENTIMETERS,  WOOD,              30,       300,     500,    150
            Нижняя граница,   METERS,       CONCRETE,          0.1,      3,       5,      1.5
            Нижняя граница,   METERS,       BRICK,             0.12,     3,       5,      1.5
            Верхняя граница,  METERS,       BRICK,             0.77,     3,       5,      1.5
            Нижняя граница,   METERS,       AERATED_CONCRETE,  0.075,    3,       5,      1.5
            Верхняя граница,  METERS,       AERATED_CONCRETE,  0.5,      3,       5,      1.5
            Нижняя граница,   METERS,       WOOD,              0.05,     3,       5,      1.5
            Верхняя граница,  METERS,       WOOD,              0.3,      3,       5,      1.5
            """)
    void acceptsMaterialThicknessBounds(String scenario, LengthUnit unit, Material material, double thickness,
                                        double height, double length, double openingsWidth) {
        WallParameters wall = new WallParameters()
                .setMaterial(material)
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

    // TODO-05. После согласования значения ширины для стены без проёмов применить его в V02 и V03.
    // Повторить проверки толщины с этим значением в мм, см и м.
    // TODO-10. После исправления BUG-01 прогнать V02 и V07 в мм, см и м.
    // Точные минимумы 160, 250 и 200 мм должны проходить для бетона, кирпича и газобетона соответственно.
    @DisplayName("V02 · Проверить допуск несущей стены на минимуме и выше, а ненесущей ниже минимума для несущих")
    @ParameterizedTest(name = "{0} · {1} · {2} · толщина {3} · несущая {4}")
    @CsvSource(textBlock = """
            # Сценарий,     Единица,      Материал,          Толщина,  Несущая,  Высота,  Длина
            На минимуме,    MILLIMETERS,  CONCRETE,          160,      true,     3000,    5000
            Выше минимума,  MILLIMETERS,  CONCRETE,          161,      true,     3000,    5000
            Ниже минимума,  MILLIMETERS,  CONCRETE,          159,      false,    3000,    5000
            На минимуме,    MILLIMETERS,  BRICK,             250,      true,     3000,    5000
            Выше минимума,  MILLIMETERS,  BRICK,             251,      true,     3000,    5000
            Ниже минимума,  MILLIMETERS,  BRICK,             249,      false,    3000,    5000
            На минимуме,    MILLIMETERS,  AERATED_CONCRETE,  200,      true,     3000,    5000
            Выше минимума,  MILLIMETERS,  AERATED_CONCRETE,  201,      true,     3000,    5000
            Ниже минимума,  MILLIMETERS,  AERATED_CONCRETE,  199,      false,    3000,    5000
            На минимуме,    CENTIMETERS,  CONCRETE,          16,       true,     300,     500
            Выше минимума,  CENTIMETERS,  CONCRETE,          16.1,     true,     300,     500
            Ниже минимума,  CENTIMETERS,  CONCRETE,          15.9,     false,    300,     500
            На минимуме,    CENTIMETERS,  BRICK,             25,       true,     300,     500
            Выше минимума,  CENTIMETERS,  BRICK,             25.1,     true,     300,     500
            Ниже минимума,  CENTIMETERS,  BRICK,             24.9,     false,    300,     500
            На минимуме,    CENTIMETERS,  AERATED_CONCRETE,  20,       true,     300,     500
            Выше минимума,  CENTIMETERS,  AERATED_CONCRETE,  20.1,     true,     300,     500
            Ниже минимума,  CENTIMETERS,  AERATED_CONCRETE,  19.9,     false,    300,     500
            На минимуме,    METERS,       CONCRETE,          0.16,     true,     3,       5
            Выше минимума,  METERS,       CONCRETE,          0.161,    true,     3,       5
            Ниже минимума,  METERS,       CONCRETE,          0.159,    false,    3,       5
            На минимуме,    METERS,       BRICK,             0.25,     true,     3,       5
            Выше минимума,  METERS,       BRICK,             0.251,    true,     3,       5
            Ниже минимума,  METERS,       BRICK,             0.249,    false,    3,       5
            На минимуме,    METERS,       AERATED_CONCRETE,  0.2,      true,     3,       5
            Выше минимума,  METERS,       AERATED_CONCRETE,  0.201,    true,     3,       5
            Ниже минимума,  METERS,       AERATED_CONCRETE,  0.199,    false,    3,       5
            """)
    void acceptsThicknessForWallType(String scenario, LengthUnit unit, Material material,
                                     double thickness, boolean loadBearing,
                                     double height, double length) {
        WallParameters wall = new WallParameters()
                .setMaterial(material)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(0)
                .setLoadBearing(loadBearing);
        ValidationResult result = WallValidator.validate(wall);

        assertTrue(result.isValid());
        assertEquals(0, result.getErrors().size());
    }

    @DisplayName("V03 · Проверить, что бетонная стена толщиной ровно 1000 мм на пределе движка проходит валидацию")
    @ParameterizedTest(name = "{0} · {1} {2}")
    @CsvSource(textBlock = """
            # Тип стены,  Единица,      Толщина,  Несущая,  Высота,  Длина
            Ненесущая,    MILLIMETERS,  1000,     false,    3000,    5000
            Несущая,      MILLIMETERS,  1000,     true,     3000,    5000
            Ненесущая,    CENTIMETERS,  100,      false,    300,     500
            Несущая,      CENTIMETERS,  100,      true,     300,     500
            Ненесущая,    METERS,       1,        false,    3,       5
            Несущая,      METERS,       1,        true,     3,       5
            """)
    void acceptsThicknessAtRenderingLimit(String wallType, LengthUnit unit, double thickness, boolean loadBearing,
                                          double height, double length) {
        WallParameters wall = new WallParameters()
                .setMaterial(Material.CONCRETE)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(0)
                .setLoadBearing(loadBearing);
        ValidationResult result = WallValidator.validate(wall);

        assertTrue(result.isValid());
        assertEquals(0, result.getErrors().size());
    }

    @DisplayName("V01 · Проверить отказ с ошибкой THICKNESS при выходе за границы диапазона материала")
    @ParameterizedTest(name = "{0} · {1} · {2} · толщина {3}")
    @CsvSource(textBlock = """
            # Сценарий,      Единица,      Материал,          Толщина,  Минимум в мм,  Максимум в мм,  Высота,  Длина,  Ширина проёмов
            Ниже минимума,   MILLIMETERS,  CONCRETE,          99,       100,           1200,           3000,    5000,   1500
            Ниже минимума,   MILLIMETERS,  BRICK,             119,      120,           770,            3000,    5000,   1500
            Выше максимума,  MILLIMETERS,  BRICK,             771,      120,           770,            3000,    5000,   1500
            Ниже минимума,   MILLIMETERS,  AERATED_CONCRETE,  74,       75,            500,            3000,    5000,   1500
            Выше максимума,  MILLIMETERS,  AERATED_CONCRETE,  501,      75,            500,            3000,    5000,   1500
            Ниже минимума,   MILLIMETERS,  WOOD,              49,       50,            300,            3000,    5000,   1500
            Выше максимума,  MILLIMETERS,  WOOD,              301,      50,            300,            3000,    5000,   1500
            Ниже минимума,   CENTIMETERS,  CONCRETE,          9.9,      100,           1200,           300,     500,    150
            Ниже минимума,   CENTIMETERS,  BRICK,             11.9,     120,           770,            300,     500,    150
            Выше максимума,  CENTIMETERS,  BRICK,             77.1,     120,           770,            300,     500,    150
            Ниже минимума,   CENTIMETERS,  AERATED_CONCRETE,  7.4,      75,            500,            300,     500,    150
            Выше максимума,  CENTIMETERS,  AERATED_CONCRETE,  50.1,     75,            500,            300,     500,    150
            Ниже минимума,   CENTIMETERS,  WOOD,              4.9,      50,            300,            300,     500,    150
            Выше максимума,  CENTIMETERS,  WOOD,              30.1,     50,            300,            300,     500,    150
            Ниже минимума,   METERS,       CONCRETE,          0.099,    100,           1200,           3,       5,      1.5
            Ниже минимума,   METERS,       BRICK,             0.119,    120,           770,            3,       5,      1.5
            Выше максимума,  METERS,       BRICK,             0.771,    120,           770,            3,       5,      1.5
            Ниже минимума,   METERS,       AERATED_CONCRETE,  0.074,    75,            500,            3,       5,      1.5
            Выше максимума,  METERS,       AERATED_CONCRETE,  0.501,    75,            500,            3,       5,      1.5
            Ниже минимума,   METERS,       WOOD,              0.049,    50,            300,            3,       5,      1.5
            Выше максимума,  METERS,       WOOD,              0.301,    50,            300,            3,       5,      1.5
            """)
    void rejectsThicknessOutsideMaterialBounds(String scenario, LengthUnit unit, Material material,
                                               double thickness, int minimumMm, int maximumMm,
                                               double height, double length, double openingsWidth) {
        WallParameters wall = new WallParameters()
                .setMaterial(material)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(openingsWidth)
                .setLoadBearing(false);
        ValidationResult result = WallValidator.validate(wall);

        assertFalse(result.isValid());
        String message = "Толщина должна быть от %d до %d мм".formatted(minimumMm, maximumMm);
        assertEquals(List.of(new ValidationError(THICKNESS, message)), result.getErrors());
    }

    @DisplayName("V02 · Проверить отказ с ошибкой THICKNESS при толщине несущей стены ниже минимума")
    @ParameterizedTest(name = "{0} · {1} · {2} · толщина {3}")
    @CsvSource(textBlock = """
            # Сценарий,     Единица,      Материал,          Толщина,  Минимум в мм,  Высота,  Длина
            Ниже минимума,  MILLIMETERS,  CONCRETE,          159,      160,           3000,    5000
            Ниже минимума,  MILLIMETERS,  BRICK,             249,      250,           3000,    5000
            Ниже минимума,  MILLIMETERS,  AERATED_CONCRETE,  199,      200,           3000,    5000
            Ниже минимума,  CENTIMETERS,  CONCRETE,          15.9,     160,           300,     500
            Ниже минимума,  CENTIMETERS,  BRICK,             24.9,     250,           300,     500
            Ниже минимума,  CENTIMETERS,  AERATED_CONCRETE,  19.9,     200,           300,     500
            Ниже минимума,  METERS,       CONCRETE,          0.159,    160,           3,       5
            Ниже минимума,  METERS,       BRICK,             0.249,    250,           3,       5
            Ниже минимума,  METERS,       AERATED_CONCRETE,  0.199,    200,           3,       5
            """)
    void rejectsLoadBearingThicknessBelowMinimum(String scenario, LengthUnit unit, Material material,
                                                 double thickness, int minimumMm,
                                                 double height, double length) {
        WallParameters wall = new WallParameters()
                .setMaterial(material)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(0)
                .setLoadBearing(true);
        ValidationResult result = WallValidator.validate(wall);

        assertFalse(result.isValid());
        String message = "Несущая стена из этого материала должна быть не тоньше %d мм".formatted(minimumMm);
        assertEquals(List.of(new ValidationError(THICKNESS, message)), result.getErrors());
    }

    @DisplayName("V03 · Проверить отказ с ошибкой THICKNESS при превышении предела движка в 1000 мм для бетонной стены")
    @ParameterizedTest(name = "{0} · {1} {2}")
    @CsvSource(textBlock = """
            # Тип стены,  Единица,      Толщина,  Несущая,  Высота,  Длина
            Ненесущая,    MILLIMETERS,  1001,     false,    3000,    5000
            Несущая,      MILLIMETERS,  1001,     true,     3000,    5000
            Ненесущая,    CENTIMETERS,  100.1,    false,    300,     500
            Несущая,      CENTIMETERS,  100.1,    true,     300,     500
            Ненесущая,    METERS,       1.001,    false,    3,       5
            Несущая,      METERS,       1.001,    true,     3,       5
            """)
    void rejectsThicknessAboveRenderingLimit(String wallType, LengthUnit unit, double thickness, boolean loadBearing,
                                             double height, double length) {
        WallParameters wall = new WallParameters()
                .setMaterial(Material.CONCRETE)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(0)
                .setLoadBearing(loadBearing);
        ValidationResult result = WallValidator.validate(wall);

        assertFalse(result.isValid());
        // TODO-03. Согласовать с Анной П. и Сергеем В. приоритет пределов 1000 и 1200 мм для бетона.
        // После ответа добавить 1100 и 1201 мм в V03 и сверить согласованный результат в мм, см и м.
        assertEquals(List.of(THICKNESS), result.getErrors().stream().map(ValidationError::field).toList(),
                result.getErrors()::toString);
    }
}
