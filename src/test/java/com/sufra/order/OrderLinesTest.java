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

    // --- Added tests ---
    @Test
    void getLineOutOfBoundsThrows() {
        order.addLine(KOSHARY, 1);
        IndexOutOfBoundsException ex = assertThrows(
                IndexOutOfBoundsException.class, 
                () -> order.getLine(1)
        );
        assertEquals("No line at index 1", ex.getMessage());
    }

    @Test
    void mergingToExactlyTwentySucceeds() {
        order.addLine(KOSHARY, 15);
        order.addLine(KOSHARY, 5);

        assertEquals(1, order.getLineCount());
        assertEquals(20, order.getLine(0).getQuantity());
    }

    @Test
    void sameDishCodeWithNewMenuItemObjectMerges() {
        order.addLine(KOSHARY, 2);
        MenuItem kosharyAgain = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);
        order.addLine(kosharyAgain, 3);

        assertEquals(1, order.getLineCount());
        assertEquals(5, order.getLine(0).getQuantity());
    }

}