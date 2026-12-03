package dojo.supermarket.example;

import dojo.supermarket.model.Product;
import dojo.supermarket.model.ProductUnit;
import dojo.supermarket.model.Receipt;
import dojo.supermarket.model.SpecialOfferType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** KAN-25 – Khuyến mãi FIVE_FOR_AMOUNT (5 cái giá combo). Đặc tả: mã FIVE_FOR_AMOUNT_xx. */
@DisplayName("FIVE_FOR_AMOUNT – 5 sản phẩm giá combo")
class FiveForAmountTest extends CheckoutFixture {

    /** Giá trị biên quanh ngưỡng 5 (4, 5, 6) và ngưỡng 10 (10, 11). */
    @ParameterizedTest(name = "{0}: mua {1} tuýp giá 1.79, combo 5 tuýp 7.49 → tổng {2}")
    @CsvSource({
            "FIVE_FOR_AMOUNT_01, 4,  7.16",
            "FIVE_FOR_AMOUNT_02, 5,  7.49",
            "FIVE_FOR_AMOUNT_03, 6,  9.28",
            "FIVE_FOR_AMOUNT_04, 10, 14.98",
            "FIVE_FOR_AMOUNT_05, 11, 16.77"
    })
    void eachProductWithComboOffer(String testCaseId, int quantity, double expectedTotal) {
        Product toothpaste = product("toothpaste", ProductUnit.EACH, 1.79);
        teller.addSpecialOffer(SpecialOfferType.FIVE_FOR_AMOUNT, toothpaste, 7.49);
        cart.addItemQuantity(toothpaste, quantity);

        assertEquals(expectedTotal, checkout().getTotalPrice(), DELTA);
    }

    @Test
    @DisplayName("FIVE_FOR_AMOUNT_06: khuyến mãi gắn cho sản phẩm khác → không được giảm")
    void offerOnOtherProductGivesNoDiscount() {
        Product toothpaste = product("toothpaste", ProductUnit.EACH, 1.79);
        Product other = product("other", ProductUnit.EACH, 5.00);
        teller.addSpecialOffer(SpecialOfferType.FIVE_FOR_AMOUNT, other, 7.49);
        cart.addItemQuantity(toothpaste, 5);

        Receipt receipt = checkout();

        assertEquals(8.95, receipt.getTotalPrice(), DELTA);
        assertTrue(receipt.getDiscounts().isEmpty());
    }


    /** PTGTB bổ sung: EACH 9, 14, 15 cái; KILO 4.9, 5.0, 10.0 kg (QT5). */
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 5 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "FIVE_FOR_AMOUNT_07, EACH, 1.00, 4.00, 9, 8.0",
            "FIVE_FOR_AMOUNT_08, EACH, 1.00, 4.00, 14, 12.0",
            "FIVE_FOR_AMOUNT_09, EACH, 1.00, 4.00, 15, 12.0",
            "FIVE_FOR_AMOUNT_10, KILO, 1.00, 4.00, 4.9, 4.90",
            "FIVE_FOR_AMOUNT_11, KILO, 1.00, 4.00, 5, 4.0",
            "FIVE_FOR_AMOUNT_14, KILO, 1.00, 4.00, 10, 8.0"
    })
    void additionalQuantityBoundaries(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.FIVE_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
    }

    /** PTGTB bổ sung: KILO có phần dư quanh 5 và 10 kg. KHÔNG ĐẠT trên mã gốc (KAN-52). */
    @org.junit.jupiter.api.Disabled("KAN-52: vi phạm QT5 – phần lẻ kg ngoài combo không được tính tiền")
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 5 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "FIVE_FOR_AMOUNT_12, KILO, 1.00, 4.00, 5.1, 4.10",
            "FIVE_FOR_AMOUNT_13, KILO, 1.00, 4.00, 9.9, 8.90",
            "FIVE_FOR_AMOUNT_15, KILO, 1.00, 4.00, 10.1, 8.10"
    })
    void kiloRemainderBoundaries(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.FIVE_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
    }

    /** PVTĐ/PTGTB giá combo: thấp hơn giá mua lẻ 5 đơn vị đúng 0.01 → được áp combo (QT5). */
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 5 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "COMBO_PRICE_07, EACH, 1.00, 4.99, 5, 4.99",
            "COMBO_PRICE_10, KILO, 1.00, 4.99, 5, 4.99"
    })
    void comboPriceJustBelowRetail(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.FIVE_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
    }

    /** PTGTB giá combo: cao hơn giá mua lẻ 5 đơn vị 0.01 → không áp combo (QT6). KHÔNG ĐẠT trên mã gốc (KAN-44). */
    @org.junit.jupiter.api.Disabled("KAN-44: vi phạm QT6 – combo đắt hơn giá lẻ vẫn được áp, khách trả nhiều hơn")
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 5 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "COMBO_PRICE_09, EACH, 1.00, 5.01, 5, 5.0",
            "COMBO_PRICE_12, KILO, 1.00, 5.01, 5, 5.0"
    })
    void comboPriceJustAboveRetail(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.FIVE_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
        assertTrue(receipt.getDiscounts().isEmpty(), "QT6: combo không rẻ hơn giá lẻ nhưng hóa đơn vẫn có dòng giảm giá");
    }

    /** PTGTB giá combo: bằng đúng giá mua lẻ 5 đơn vị → không áp combo, hóa đơn không có dòng giảm (QT6, hiểu theo nghĩa chặt). KHÔNG ĐẠT trên mã gốc. */
    @org.junit.jupiter.api.Disabled("Chưa có mã Jira: vi phạm QT6 (nghĩa chặt) – combo bằng giá lẻ vẫn tạo dòng giảm 0.00")
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 5 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "COMBO_PRICE_08, EACH, 1.00, 5.00, 5, 5.0",
            "COMBO_PRICE_11, KILO, 1.00, 5.00, 5, 5.0"
    })
    void comboPriceEqualToRetail(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.FIVE_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
        assertTrue(receipt.getDiscounts().isEmpty(), "QT6: combo không rẻ hơn giá lẻ nhưng hóa đơn vẫn có dòng giảm giá");
    }
}
