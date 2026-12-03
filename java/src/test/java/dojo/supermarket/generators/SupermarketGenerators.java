package dojo.supermarket.generators;

import dojo.supermarket.model.ProductUnit;
import dojo.supermarket.model.SpecialOfferType;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;

import java.util.List;

public final class SupermarketGenerators {

    private static final int MAX_LINES_PER_CART = 10;

    private SupermarketGenerators() {
    }

    /** Một dòng hàng trong giỏ: đơn vị bán + đơn giá + số lượng mua. */
    public record Line(ProductUnit unit, double unitPrice, double quantity) {
    }

    public record OfferSpec(SpecialOfferType type, double argument) { }

    public record OfferedLine(Line line, OfferSpec offer) { }

    /** Đơn giá dương, làm tròn 2 chữ số thập phân như giá tiền thật. */
    public static Arbitrary<Double> unitPrices() {
        return Arbitraries.doubles().between(0.01, 100.0).ofScale(2);
    }

    /** Số lượng hàng bán theo cái: số nguyên 1..20. */
    public static Arbitrary<Double> eachQuantities() {
        return Arbitraries.integers().between(1, 20).map(Integer::doubleValue);
    }

    /** Số lượng hàng bán theo kg: số thập phân 0.1..10.0. */
    public static Arbitrary<Double> kiloQuantities() {
        return Arbitraries.doubles().between(0.1, 10.0).ofScale(1);
    }

    /** Dòng hàng bán theo cái. */
    public static Arbitrary<Line> eachLines() {
        return Combinators.combine(unitPrices(), eachQuantities())
                .as((price, qty) -> new Line(ProductUnit.EACH, price, qty));
    }

    /** Dòng hàng bán theo kg. */
    public static Arbitrary<Line> kiloLines() {
        return Combinators.combine(unitPrices(), kiloQuantities())
                .as((price, qty) -> new Line(ProductUnit.KILO, price, qty));
    }

    /** Một dòng hàng bất kỳ: chọn ngẫu nhiên giữa hàng bán theo cái và hàng bán theo kg. */
    public static Arbitrary<Line> lines() {
        return Arbitraries.oneOf(eachLines(), kiloLines());
    }

    /** Giỏ hàng: danh sách 0..10 dòng hàng. */
    public static Arbitrary<List<Line>> carts() {
        return lines().list().ofMaxSize(MAX_LINES_PER_CART);
    }

    /** Combo prices may exceed regular prices so tests can detect harmful offers. */
    public static Arbitrary<OfferSpec> offers() {
        return Arbitraries.oneOf(
                Arbitraries.just(new OfferSpec(SpecialOfferType.THREE_FOR_TWO, 0)),
                Arbitraries.integers().between(1, 100).map(p -> new OfferSpec(SpecialOfferType.TEN_PERCENT_DISCOUNT, p)),
                unitPrices().map(p -> new OfferSpec(SpecialOfferType.TWO_FOR_AMOUNT, p)),
                unitPrices().map(p -> new OfferSpec(SpecialOfferType.FIVE_FOR_AMOUNT, p)));
    }

    public static Arbitrary<OfferedLine> offeredLines() {
        return Combinators.combine(lines(), offers().injectNull(0.25)).as(OfferedLine::new);
    }

    public static Arbitrary<List<OfferedLine>> cartsWithOffers() {
        return offeredLines().list().ofMaxSize(MAX_LINES_PER_CART);
    }
}
