package com.walleditor.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static com.walleditor.validation.WallField.OPENINGS_WIDTH;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Проверка суммарной ширины проёмов")
class OpeningsWidthValidationTest {

    // TODO-05. Уточнить у Анны П. и Сергея В., допустима ли ширина 0 для стены без проёмов.
    // Зафиксировать ожидаемый допуск или отказ и сверить этот сценарий в мм, см и м.
    // TODO-06. Согласовать с Анной П. и Сергеем В. точность и правило округления при сравнении с 60%.
    // После согласования уточнить шаг и повторить проверку трёх точек вокруг 60% в мм, см и м.
    @DisplayName("V06 · Проверить, что стена проходит валидацию при ширине проёмов от 0 до 60% длины включительно")
    @ParameterizedTest(name = "Доля {0} · {1} · длина {2} · суммарная ширина {3}")
    @CsvSource(textBlock = """
            # Доля,    Единица,      Длина,  Суммарная ширина,  Толщина,  Высота
                0%,    MILLIMETERS,  5000,   0,                 510,      3000
            59.98%,    MILLIMETERS,  5000,   2999,              510,      3000
               60%,    MILLIMETERS,  5000,   3000,              510,      3000
               50%,    MILLIMETERS,  6000,   3000,              510,      3000
               60%,    MILLIMETERS,  6000,   3600,              510,      3000
                0%,    CENTIMETERS,  500,    0,                 51,       300
            59.98%,    CENTIMETERS,  500,    299.9,             51,       300
               60%,    CENTIMETERS,  500,    300,               51,       300
               50%,    CENTIMETERS,  600,    300,               51,       300
               60%,    CENTIMETERS,  600,    360,               51,       300
                0%,    METERS,       5,      0,                 0.51,     3
            59.98%,    METERS,       5,      2.999,             0.51,     3
               60%,    METERS,       5,      3,                 0.51,     3
               50%,    METERS,       6,      3,                 0.51,     3
               60%,    METERS,       6,      3.6,               0.51,     3
            """)
    void acceptsOpeningsWithinLimit(String openingsShare, LengthUnit unit, double length, double openingsWidth,
                                    double thickness, double height) {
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

    @DisplayName("V06 · Проверить отказ с ошибкой OPENINGS_WIDTH при отрицательной ширине проёмов")
    @ParameterizedTest(name = "{0} · {1} · длина {2} · суммарная ширина {3}")
    @CsvSource(textBlock = """
            # Сценарий,            Единица,      Длина,  Суммарная ширина,  Толщина,  Высота
            Отрицательная ширина,  MILLIMETERS,  5000,   -1,                510,      3000
            Отрицательная ширина,  CENTIMETERS,  500,    -0.1,              51,       300
            Отрицательная ширина,  METERS,       5,      -0.001,            0.51,     3
            """)
    void rejectsNegativeOpeningsWidth(String scenario, LengthUnit unit, double length, double openingsWidth,
                                      double thickness, double height) {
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
        // TODO-05. Согласовать с Анной П. и Сергеем В., должна ли отрицательная ширина давать OPENINGS_WIDTH независимо от доли.
        // Зафиксировать ожидаемые ошибки и сверить этот список в мм, см и м.
        assertEquals(
                List.of(new ValidationError(OPENINGS_WIDTH, "Ширина проёмов не может быть отрицательной")),
                result.getErrors());
    }

    @DisplayName("V06 · Проверить отказ с ошибкой OPENINGS_WIDTH при суммарной ширине проёмов больше 60% длины")
    @ParameterizedTest(name = "{0} · {1} · длина {2} · суммарная ширина {3}")
    @CsvSource(textBlock = """
            # Сценарий,                         Единица,      Длина,  Суммарная ширина,  Толщина,  Высота
            Превышение 60% при большей ширине,  MILLIMETERS,  5000,   3001,              510,      3000
            Превышение 60% при меньшей длине,   MILLIMETERS,  4999,   3000,              510,      3000
            Превышение 60% при большей ширине,  CENTIMETERS,  500,    300.1,             51,       300
            Превышение 60% при меньшей длине,   CENTIMETERS,  499.9,  300,               51,       300
            Превышение 60% при большей ширине,  METERS,       5,      3.001,             0.51,     3
            Превышение 60% при меньшей длине,   METERS,       4.999,  3,                 0.51,     3
            """)
    void rejectsOpeningsExceedingLimit(String scenario, LengthUnit unit, double length, double openingsWidth,
                                       double thickness, double height) {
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
                List.of(new ValidationError(OPENINGS_WIDTH, "Проёмы не могут занимать больше 60% длины стены")),
                result.getErrors());
    }
}
