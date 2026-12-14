Title: Order: lines in a List, and the same dish twice becomes one line
Labels: collections

---

Customers tap "Koshary" twice and get two lines of Koshary on the receipt. The order also keeps its lines in a fixed array.

## What to change
In `com.sufra.order.Order`:
- Replace `OrderLine[] lines` and `lineCount` with a `List<OrderLine>`.
- Adding a dish that is already in the order **adds to that line's quantity** instead of creating a new line. The merged quantity still follows `OrderLine`'s rule (1 to 20); if it would go above 20, throw and leave the line unchanged.
- An order still holds at most 10 **different** dishes.
- Add `List<OrderLine> getLines()`: the lines in the order they were added, as a **read-only view**: callers cannot add, remove or clear, but they see lines added later.
- Keep `getLine(index)` and `getLineCount()` working.

Hint: `OrderLine` is immutable, so "change the quantity" means replacing the line with `lines.set(i, new OrderLine(...))`.

## Questions to answer in your PR description
- Why does the last test need a *view* and not a copy?
- Why is it safe to hand out the lines when `OrderLine` is immutable, and what would break if it were not?

## Acceptance tests
Put this file at `src/test/java/com/sufra/order/OrderLinesTest.java` exactly as it is:

```java
package com.sufra.order;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Issue B acceptance tests. */
class OrderLinesTest {

    private static final MenuItem KOSHARY = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);
    private static final MenuItem SOBIA = new MenuItem("SOB-1", "Sobia", 3_000, Category.DRINK);

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order("SF-3001", new Phone("01012345678"));
    }

    @Test
    void sameDishTwiceBecomesOneLineWithTheQuantitiesAdded() {
        order.addLine(KOSHARY, 2);
        order.addLine(SOBIA, 1);
        order.addLine(KOSHARY, 3);

        assertEquals(2, order.getLineCount());
        assertEquals(5, order.getLines().get(0).getQuantity());
        assertEquals(5 * 8_500 + 3_000, order.subtotalPiastres());
    }

    @Test
    void mergingAboveTwentyIsRefusedAndTheLineIsUnchanged() {
        order.addLine(KOSHARY, 15);

        assertThrows(IllegalArgumentException.class, () -> order.addLine(KOSHARY, 6));
        assertEquals(15, order.getLines().get(0).getQuantity());
    }

    @Test
    void linesKeepTheOrderTheyWereAdded() {
        order.addLine(SOBIA, 1);
        order.addLine(KOSHARY, 1);

        List<OrderLine> lines = order.getLines();
        assertEquals("SOB-1", lines.get(0).getItem().getCode());
        assertEquals("KSH-L", lines.get(1).getItem().getCode());
    }

    @Test
    void callersCannotChangeTheLines() {
        order.addLine(KOSHARY, 1);
        List<OrderLine> lines = order.getLines();

        assertThrows(UnsupportedOperationException.class, () -> lines.add(new OrderLine(SOBIA, 1)));
        assertThrows(UnsupportedOperationException.class, () -> lines.clear());
        assertEquals(1, order.getLineCount());
    }

    @Test
    void theReturnedViewShowsLinesAddedLater() {
        List<OrderLine> lines = order.getLines();
        order.addLine(KOSHARY, 1);

        assertEquals(1, lines.size());
    }

    @Test
    void tenDifferentDishesIsStillTheLimit() {
        for (int i = 1; i <= Order.MAX_LINES; i++) {
            order.addLine(new MenuItem("D-" + i, "Dish " + i, 1_000, Category.SIDE), 1);
        }
        MenuItem eleventh = new MenuItem("D-11", "Dish 11", 1_000, Category.SIDE);

        assertThrows(IllegalStateException.class, () -> order.addLine(eleventh, 1));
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
