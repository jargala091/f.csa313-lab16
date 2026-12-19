package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * PR #2: PIT-ийн тайлангаас харсан сул талуудыг хаах нэмэлт тестүүд.
 *
 * <p>Насны анги бүрийг weekend x groupSize-ийн дөрвөн хослолоор шалгаж,
 * нэмэгдэл ба хөнгөлөлтийн дараалал, бүлгийн дээд утга, finalPrice-аас
 * насны шалгалт дамжих эсэхийг баталгаажуулна.</p>
 */
class TicketPricingMutationTest {

    private final TicketPricing tp = new TicketPricing();

    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "18, false, 1, 10000",
        "18, true, 9, 12000",
        "64, false, 10, 8500",
        "64, true, 10, 10200",
        "17, false, 9, 5000",
        "17, true, 10, 5100",
        "120, false, 10, 3400",
        "120, true, 10, 4080",
        "5, true, 10, 0",
        "0, false, 1, 0"
    })
    @DisplayName("Насны зааг бүр x weekend x groupSize хослолууд")
    void everyAgeClassWithEveryModifier(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    @Test
    @DisplayName("Маш том бүлэгт ч хөнгөлөлт 15% хэвээр")
    void largeGroupStillFifteenPercent() {
        assertEquals(8500, tp.finalPrice(40, false, 500));
    }

    @Test
    @DisplayName("Хөнгөлөлт нэмэгдлийн ДАРААХ үнээс тооцогдоно")
    void discountAppliedAfterSurcharge() {
        int weekendGroup = tp.finalPrice(40, true, 10);
        int weekendSingle = tp.finalPrice(40, true, 1);
        assertEquals(weekendSingle * 85 / 100, weekendGroup);
    }

    @Test
    @DisplayName("finalPrice хүчингүй насанд exception дамжуулна")
    void finalPriceRejectsInvalidAge() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(121, true, 10));
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(-1, false, 1));
    }

    @Test
    @DisplayName("groupSize сөрөг үед exception")
    void negativeGroupRejected() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(40, true, -3));
    }
}
