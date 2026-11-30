package com.walleditor.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Проверка сочетаний параметров и неконечных размеров стены")
class WallCombinationTest {

    // TODO-02. Уточнить у Анны П. и методологов, допустима ли несущая стена из дерева и какая толщина разрешена.
    // Зафиксировать правило и добавить проверки для несущего дерева в мм, см и м с согласованным исходом.
    @DisplayName("V07 · Проверить допуск стены при одновременном достижении допустимых границ")
    @ParameterizedTest(name = "{0} · {1} · {2} · толщина {3}")
    @CsvSource(textBlock = """
            # Тип стены,  Единица,      Материал,          Толщина,  Высота,  Длина,  Ширина проёмов,  Несущая
            Ненесущая,    MILLIMETERS,  CONCRETE,          100,      2000,    5000,   3000,            false
            Несущая,      MILLIMETERS,  CONCRETE,          160,      2000,    5000,   0,               true
            Ненесущая,    MILLIMETERS,  BRICK,             120,      2000,    5000,   3000,            false
            Несущая,      MILLIMETERS,  BRICK,             250,      2000,    5000,   0,               true
            Ненесущая,    MILLIMETERS,  AERATED_CONCRETE,  75,       2000,    5000,   3000,            false
            Несущая,      MILLIMETERS,  AERATED_CONCRETE,  200,      2000,    5000,   0,               true
            Ненесущая,    MILLIMETERS,  WOOD,              50,       2000,    5000,   3000,            false
            Ненесущая,    CENTIMETERS,  CONCRETE,          10,       200,     500,    300,             false
            Несущая,      CENTIMETERS,  CONCRETE,          16,       200,     500,    0,               true
            Ненесущая,    CENTIMETERS,  BRICK,             12,       200,     500,    300,             false
            Несущая,      CENTIMETERS,  BRICK,             25,       200,     500,    0,               true
            Ненесущая,    CENTIMETERS,  AERATED_CONCRETE,  7.5,      200,     500,    300,             false
            Несущая,      CENTIMETERS,  AERATED_CONCRETE,  20,       200,     500,    0,               true
            Ненесущая,    CENTIMETERS,  WOOD,              5,        200,     500,    300,             false
            Ненесущая,    METERS,       CONCRETE,          0.1,      2,       5,      3,               false
            Несущая,      METERS,       CONCRETE,          0.16,     2,       5,      0,               true
            Ненесущая,    METERS,       BRICK,             0.12,     2,       5,      3,               false
            Несущая,      METERS,       BRICK,             0.25,     2,       5,      0,               true
            Ненесущая,    METERS,       AERATED_CONCRETE,  0.075,    2,       5,      3,               false
            Несущая,      METERS,       AERATED_CONCRETE,  0.2,      2,       5,      0,               true
            Ненесущая,    METERS,       WOOD,              0.05,     2,       5,      3,               false
            """)
    void acceptsWallsAtSeveralAllowedBounds(String wallType, LengthUnit unit, Material material,
                                            double thickness, double height, double length, double openingsWidth, boolean loadBearing) {
        WallParameters wall = new WallParameters()
                .setMaterial(material)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(openingsWidth)
                .setLoadBearing(loadBearing);
        ValidationResult result = WallValidator.validate(wall);

        assertTrue(result.isValid());
        assertEquals(0, result.getErrors().size());
    }

    @DisplayName("V08 · Проверить отказ при одновременном нарушении нескольких ограничений")
    @ParameterizedTest(name = "{0} · {1}")
    @CsvSource(textBlock = """
            # Сценарий,                               Единица,      Толщина,  Высота,  Длина,  Ширина проёмов
            Толщина и высота выше пределов · BUG-02,  MILLIMETERS,  1200,     20000,   5000,   1500
            Длина + толщина,                          MILLIMETERS,  119,      3000,    0,      0
            Ширина проёмов + толщина,                 MILLIMETERS,  119,      3000,    5000,   -1
            Высота + длина,                           MILLIMETERS,  510,      6001,    0,      0
            Высота + ширина проёмов,                  MILLIMETERS,  510,      6001,    5000,   -1
            Длина + ширина проёмов,                   MILLIMETERS,  510,      3000,    0,      -1
            Высота + длина + толщина,                 MILLIMETERS,  119,      6001,    0,      0
            Высота + ширина проёмов + толщина,        MILLIMETERS,  119,      6001,    5000,   -1
            Длина + ширина проёмов + толщина,         MILLIMETERS,  119,      3000,    0,      -1
            Высота + длина + ширина проёмов,          MILLIMETERS,  510,      6001,    0,      -1
            Все четыре размера,                       MILLIMETERS,  119,      6001,    0,      -1
            Толщина и высота выше пределов · BUG-02,  CENTIMETERS,  120,      2000,    500,    150
            Длина + толщина,                          CENTIMETERS,  11.9,     300,     0,      0
            Ширина проёмов + толщина,                 CENTIMETERS,  11.9,     300,     500,    -0.1
            Высота + длина,                           CENTIMETERS,  51,       600.1,   0,      0
            Высота + ширина проёмов,                  CENTIMETERS,  51,       600.1,   500,    -0.1
            Длина + ширина проёмов,                   CENTIMETERS,  51,       300,     0,      -0.1
            Высота + длина + толщина,                 CENTIMETERS,  11.9,     600.1,   0,      0
            Высота + ширина проёмов + толщина,        CENTIMETERS,  11.9,     600.1,   500,    -0.1
            Длина + ширина проёмов + толщина,         CENTIMETERS,  11.9,     300,     0,      -0.1
            Высота + длина + ширина проёмов,          CENTIMETERS,  51,       600.1,   0,      -0.1
            Все четыре размера,                       CENTIMETERS,  11.9,     600.1,   0,      -0.1
            Толщина и высота выше пределов · BUG-02,  METERS,       1.2,      20,      5,      1.5
            Длина + толщина,                          METERS,       0.119,    3,       0,      0
            Ширина проёмов + толщина,                 METERS,       0.119,    3,       5,      -0.001
            Высота + длина,                           METERS,       0.51,     6.001,   0,      0
            Высота + ширина проёмов,                  METERS,       0.51,     6.001,   5,      -0.001
            Длина + ширина проёмов,                   METERS,       0.51,     3,       0,      -0.001
            Высота + длина + толщина,                 METERS,       0.119,    6.001,   0,      0
            Высота + ширина проёмов + толщина,        METERS,       0.119,    6.001,   5,      -0.001
            Длина + ширина проёмов + толщина,         METERS,       0.119,    3,       0,      -0.001
            Высота + длина + ширина проёмов,          METERS,       0.51,     6.001,   0,      -0.001
            Все четыре размера,                       METERS,       0.119,    6.001,   0,      -0.001
            """)
    void rejectsWallsWithSeveralViolations(String scenario, LengthUnit unit,
                                           double thickness, double height, double length, double openingsWidth) {
        WallParameters wall = new WallParameters()
                .setMaterial(Material.BRICK)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(openingsWidth)
                .setLoadBearing(false);
        ValidationResult result = WallValidator.validate(wall);

        // TODO-07. Согласовать, какие ошибки возвращаются вместе и как выбрать причину при нарушениях одного поля.
        // Задать полный ожидаемый набор ошибок для каждого сценария V08 и сравнивать его с результатом.
        assertFalse(result.isValid(), () -> "Ожидается отказ при нарушениях в сценарии «" + scenario + "»");
    }

    @DisplayName("V09 · Проверить отказ, если один из размеров стены равен NaN или положительной бесконечности")
    @ParameterizedTest(name = "{0} · {1}")
    @CsvSource(textBlock = """
            # Сценарий,            Единица,      Толщина,  Высота,  Длина,     Ширина проёмов
            NaN в толщине,         MILLIMETERS,  NaN,      3000,    5000,      1500
            NaN в высоте,          MILLIMETERS,  510,      NaN,     5000,      1500
            NaN в длине,           MILLIMETERS,  510,      3000,    NaN,       1500
            NaN в ширине проёмов,  MILLIMETERS,  510,      3000,    5000,      NaN
            Бесконечная длина,     MILLIMETERS,  510,      3000,    Infinity,  1500
            """)
    void rejectsNonFiniteDimensions(String scenario, LengthUnit unit,
                                    double thickness, double height, double length, double openingsWidth) {
        WallParameters wall = new WallParameters()
                .setMaterial(Material.BRICK)
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(openingsWidth)
                .setLoadBearing(false);
        ValidationResult result = WallValidator.validate(wall);

        // TODO-09. Согласовать с Сергеем В., на каком уровне проверять NaN и бесконечность и какой нужен ответ.
        // Зафиксировать контракт и сверять согласованную реакцию во всех пяти сценариях V09 на этом уровне.
        assertFalse(result.isValid(), () -> "Ожидается отказ в сценарии «" + scenario + "»");
    }
}
