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

/** KAN-24 – Khuyến mãi TWO_FOR_AMOUNT (2 cái giá combo). Đặc tả: mã TWO_FOR_AMOUNT_xx. */
@DisplayName("TWO_FOR_AMOUNT – 2 sản phẩm giá combo")
class TwoForAmountTest extends CheckoutFixture {

    /** Giá trị biên quanh ngưỡng 2 (1, 2, 3) + phân vùng nhiều combo (4). */
    @ParameterizedTest(name = "{0}: mua {1} hộp giá 0.69, combo 2 hộp 0.99 → tổng {2}")
    @CsvSource({
            "TWO_FOR_AMOUNT_01, 1, 0.69",
            "TWO_FOR_AMOUNT_02, 2, 0.99",
            "TWO_FOR_AMOUNT_03, 3, 1.68",
            "TWO_FOR_AMOUNT_04, 4, 1.98"
    })
    void eachProductWithComboOffer(String testCaseId, int quantity, double expectedTotal) {
        Product cherryTomatoes = product("cherry tomatoes", ProductUnit.EACH, 0.69);
        teller.addSpecialOffer(SpecialOfferType.TWO_FOR_AMOUNT, cherryTomatoes, 0.99);
        cart.addItemQuantity(cherryTomatoes, quantity);

        assertEquals(expectedTotal, checkout().getTotalPrice(), DELTA);
    }

    @Test
    @DisplayName("TWO_FOR_AMOUNT_05: khuyến mãi gắn cho sản phẩm khác → không được giảm")
    void offerOnOtherProductGivesNoDiscount() {
        Product cherryTomatoes = product("cherry tomatoes", ProductUnit.EACH, 0.69);
        Product other = product("other", ProductUnit.EACH, 5.00);
        teller.addSpecialOffer(SpecialOfferType.TWO_FOR_AMOUNT, other, 0.99);
        cart.addItemQuantity(cherryTomatoes, 2);

        Receipt receipt = checkout();

        assertEquals(1.38, receipt.getTotalPrice(), DELTA);
        assertTrue(receipt.getDiscounts().isEmpty());
    }

    // Dự kiến FAIL trên code gốc (thực tế = 5.00) → lỗi KAN-44.
    // Sau khi chạy và ghi nhận kết quả vào Excel, bỏ comment dòng @Disabled bên dưới trước khi push.
    @org.junit.jupiter.api.Disabled("KAN-44: lỗi thật của code gốc – khuyến mãi làm tăng giá")
    @Test
    @DisplayName("TWO_FOR_AMOUNT_06: giá combo (5.00) cao hơn mua lẻ (2 x 1.00) → khách không trả quá 2.00")
    void comboMustNotIncreasePrice() {
        Product pen = product("pen", ProductUnit.EACH, 1.00);
        teller.addSpecialOffer(SpecialOfferType.TWO_FOR_AMOUNT, pen, 5.00);
        cart.addItemQuantity(pen, 2);

        double total = checkout().getTotalPrice();

        assertTrue(total <= 2.00 + DELTA, "Khuyến mãi làm tăng giá: tổng = " + total);
    }

    /** PTGTB bổ sung: EACH 5–9 cái (2–4 combo, dư 1); KILO đúng ngưỡng hoặc dưới ngưỡng 2 kg (QT5). */
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 2 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "TWO_FOR_AMOUNT_07, EACH, 1.00, 1.50, 5, 4.0",
            "TWO_FOR_AMOUNT_08, EACH, 1.00, 1.50, 6, 4.50",
            "TWO_FOR_AMOUNT_09, EACH, 1.00, 1.50, 7, 5.50",
            "TWO_FOR_AMOUNT_10, EACH, 1.00, 1.50, 8, 6.0",
            "TWO_FOR_AMOUNT_11, EACH, 1.00, 1.50, 9, 7.0",
            "TWO_FOR_AMOUNT_12, KILO, 1.00, 1.50, 1.9, 1.90",
            "TWO_FOR_AMOUNT_13, KILO, 1.00, 1.50, 2, 1.50",
            "TWO_FOR_AMOUNT_16, KILO, 1.00, 1.50, 4, 3.0",
            "TWO_FOR_AMOUNT_19, KILO, 1.00, 1.50, 6, 4.50",
            "TWO_FOR_AMOUNT_22, KILO, 1.00, 1.50, 8, 6.0"
    })
    void additionalQuantityBoundaries(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.TWO_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
    }

    /** PTGTB bổ sung: KILO có phần dư ngay trên / dưới ngưỡng 2, 4, 6, 8 kg. KHÔNG ĐẠT trên mã gốc (KAN-52). */
    @org.junit.jupiter.api.Disabled("KAN-52: vi phạm QT5 – phần lẻ kg ngoài combo không được tính tiền")
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 2 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "TWO_FOR_AMOUNT_14, KILO, 1.00, 1.50, 2.1, 1.60",
            "TWO_FOR_AMOUNT_15, KILO, 1.00, 1.50, 3.9, 3.40",
            "TWO_FOR_AMOUNT_17, KILO, 1.00, 1.50, 4.1, 3.10",
            "TWO_FOR_AMOUNT_18, KILO, 1.00, 1.50, 5.9, 4.90",
            "TWO_FOR_AMOUNT_20, KILO, 1.00, 1.50, 6.1, 4.60",
            "TWO_FOR_AMOUNT_21, KILO, 1.00, 1.50, 7.9, 6.40"
    })
    void kiloRemainderBoundaries(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.TWO_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
    }

    /** PVTĐ/PTGTB giá combo: thấp hơn giá mua lẻ 2 đơn vị đúng 0.01 → được áp combo (QT5). */
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 2 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "COMBO_PRICE_01, EACH, 1.00, 1.99, 2, 1.99",
            "COMBO_PRICE_04, KILO, 1.00, 1.99, 2, 1.99"
    })
    void comboPriceJustBelowRetail(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.TWO_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
    }

    /** PTGTB giá combo: cao hơn giá mua lẻ 2 đơn vị 0.01 → không áp combo (QT6). KHÔNG ĐẠT trên mã gốc (KAN-44). */
    @org.junit.jupiter.api.Disabled("KAN-44: vi phạm QT6 – combo đắt hơn giá lẻ vẫn được áp, khách trả nhiều hơn")
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 2 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "COMBO_PRICE_03, EACH, 1.00, 2.01, 2, 2.0",
            "COMBO_PRICE_06, KILO, 1.00, 2.01, 2, 2.0"
    })
    void comboPriceJustAboveRetail(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.TWO_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
        assertTrue(receipt.getDiscounts().isEmpty(), "QT6: combo không rẻ hơn giá lẻ nhưng hóa đơn vẫn có dòng giảm giá");
    }

    /** PTGTB giá combo: bằng đúng giá mua lẻ 2 đơn vị → không áp combo, hóa đơn không có dòng giảm (QT6, hiểu theo nghĩa chặt). KHÔNG ĐẠT trên mã gốc. */
    @org.junit.jupiter.api.Disabled("Chưa có mã Jira: vi phạm QT6 (nghĩa chặt) – combo bằng giá lẻ vẫn tạo dòng giảm 0.00")
    @ParameterizedTest(name = "{0}: {1} giá {2}, combo 2 giá {3}, số lượng {4} → tổng {5}")
    @CsvSource({
            "COMBO_PRICE_02, EACH, 1.00, 2.00, 2, 2.0",
            "COMBO_PRICE_05, KILO, 1.00, 2.00, 2, 2.0"
    })
    void comboPriceEqualToRetail(String testCaseId, ProductUnit unit, double unitPrice, double comboPrice, double quantity, double expectedTotal) {
        Receipt receipt = checkoutWithOffer(unit, unitPrice, SpecialOfferType.TWO_FOR_AMOUNT, comboPrice, quantity);

        assertEquals(expectedTotal, receipt.getTotalPrice(), DELTA);
        assertTrue(receipt.getDiscounts().isEmpty(), "QT6: combo không rẻ hơn giá lẻ nhưng hóa đơn vẫn có dòng giảm giá");
    }
}
