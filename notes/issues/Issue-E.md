Title: Sales report: best sellers and revenue per category
Labels: collections

---

At the end of the day the owner asks two questions: what sold most, and how much each category brought in.

## What to build
New class `com.sufra.report.SalesReport`:
- `void record(Order order)`: only **delivered** orders count, otherwise `IllegalArgumentException("Only delivered orders count: SF-9 is PLACED")`. The same order recorded twice is refused (`IllegalArgumentException`) and counted once (a `Set` of order ids helps).
- `int quantitySold(String dishCode)`: 0 for a dish never sold.
- `List<String> topSellers(int n)`: the n dish codes sold most: highest quantity first, equal quantities by code; a negative n throws `IllegalArgumentException("n must be 0 or more: -1")`; n bigger than the number of dishes gives them all.
- `Map<Category, Long> revenueByCategory()`: every category, **in enum order**, with 0 when nothing was sold, as a map nobody can change.

Use `Order.getLineCount()` and `Order.getLine(i)` to read the lines, `Map.merge` to count, an `EnumMap` for the categories, and a `Comparator` (no subtraction) for the ranking.

## Questions to answer in your PR description
- Why `EnumMap` and not `HashMap` for the categories?
- How did you sort "quantity descending, then code ascending"?

## Acceptance tests
Put this file at `src/test/java/com/sufra/report/SalesReportTest.java` exactly as it is:

```java
package com.sufra.report;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.order.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Issue E acceptance tests. */
class SalesReportTest {

    private static final MenuItem KOSHARY = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);
    private static final MenuItem HAWAWSHI = new MenuItem("HAW-1", "Hawawshi", 9_000, Category.MAIN);
    private static final MenuItem OM_ALI = new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT);
    private static final MenuItem SOBIA = new MenuItem("SOB-1", "Sobia", 3_000, Category.DRINK);

    private SalesReport report;

    @BeforeEach
    void setUp() {
        report = new SalesReport();
    }

    private static Order delivered(String id, MenuItem item, int quantity, MenuItem item2, int quantity2) {
        Order order = new Order(id, new Phone("01012345678"));
        order.addLine(item, quantity);
        order.addLine(item2, quantity2);
        order.startPreparing();
        order.dispatch();
        order.deliver();
        return order;
    }

    @Test
    void bestSellersComeFirst() {
        report.record(delivered("SF-1", KOSHARY, 2, SOBIA, 3));
        report.record(delivered("SF-2", KOSHARY, 2, OM_ALI, 1));

        assertEquals(List.of("KSH-L", "SOB-1"), report.topSellers(2));
        assertEquals(4, report.quantitySold("KSH-L"));
    }

    @Test
    void equalQuantitiesAreOrderedByCode() {
        report.record(delivered("SF-1", SOBIA, 2, HAWAWSHI, 2));

        assertEquals(List.of("HAW-1", "SOB-1"), report.topSellers(5));
    }

    @Test
    void revenueByCategoryListsEveryCategoryInEnumOrder() {
        report.record(delivered("SF-1", KOSHARY, 2, SOBIA, 1));

        Map<Category, Long> revenue = report.revenueByCategory();
        assertEquals(List.of(Category.MAIN, Category.SIDE, Category.DESSERT, Category.DRINK),
                List.copyOf(revenue.keySet()));
        assertEquals(17_000L, (long) revenue.get(Category.MAIN));
        assertEquals(0L, (long) revenue.get(Category.SIDE));
        assertEquals(3_000L, (long) revenue.get(Category.DRINK));
    }

    @Test
    void anOrderThatIsNotDeliveredIsRefused() {
        Order placed = new Order("SF-9", new Phone("01012345678"));
        placed.addLine(KOSHARY, 1);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> report.record(placed));
        assertEquals("Only delivered orders count: SF-9 is PLACED", e.getMessage());
    }

    @Test
    void theSameOrderIsCountedOnce() {
        Order order = delivered("SF-1", KOSHARY, 2, SOBIA, 1);
        report.record(order);

        assertThrows(IllegalArgumentException.class, () -> report.record(order));
        assertEquals(2, report.quantitySold("KSH-L"));
    }

    @Test
    void negativeNIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> report.topSellers(-1));
        assertEquals("n must be 0 or more: -1", e.getMessage());
    }

    @Test
    void theRevenueMapCannotBeChanged() {
        assertThrows(UnsupportedOperationException.class,
                () -> report.revenueByCategory().put(Category.MAIN, 1L));
    }
}
```

## How to work on it
1. Sync your fork with the course repo first (fork page › **Sync fork**), then pull: `git checkout main && git pull`.
2. Create a branch: `git checkout -b issue-<this issue's number>-<your-name>`.
3. Add the test file below to `src/test/java/...` **first**. Run `mvn test` and **see it red** (a compile error counts as red until the new methods exist).
4. Write the code until `mvn test` is green.
5. Push and open a **draft PR** as soon as you have a first commit. Write `Fixes #<this issue's number>` in the description. Click **Ready for review** when it is green.

## Done when
- [ ] The test file below is unchanged and passes, together with every test already in `main`
- [ ] You added at least **3 tests of your own** in the same test class (a boundary, an exception with its message, and one more)
- [ ] `mvn test` is green on your machine and the PR check is green
- [ ] No `target/`, `.idea/` or `out/` in the PR
