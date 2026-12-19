package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * TicketPricing-ийн тестүүд.
 *
 * <p>Эхний 8 тест starter-ээс ирсэн (регресс болгож хадгалсан).
 * Дараагийнх нь test-design.md-ийн T01-T22 төлөвлөгөөг спецификациас хэрэгжүүлсэн.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    // ---------- Starter-ийн тестүүд (регресс) ----------

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ---------- Спецификацийн тестүүд (test-design.md) ----------

    @ParameterizedTest(name = "basePrice({0}) -> IllegalArgumentException")
    @ValueSource(ints = {-1, 121})
    @DisplayName("T01-T02: хүчингүй насны зааг")
    void basePriceRejectsAgeOutsideRange(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    @DisplayName("T03-T10: насны ангиудын зааг утгууд")
    void basePriceAtAgeBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @Test
    @DisplayName("T11: groupSize 0 үед exception (weekday)")
    void finalPriceRejectsEmptyGroup() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(40, false, 0));
    }

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "40, false, 1, 10000",
        "40, false, 9, 10000",
        "40, false, 10, 8500",
        "40, true, 1, 12000",
        "10, true, 1, 6000",
        "90, true, 1, 4800",
        "2, true, 1, 0",
        "40, true, 10, 10200",
        "10, true, 10, 5100",
        "6, false, 10, 4250",
        "65, true, 9, 4800"
    })
    @DisplayName("T12-T22: эцсийн үнэ спецификациар")
    void finalPriceMatchesSpecification(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }
}
