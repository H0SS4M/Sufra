package test.java.com.sufra.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import main.java.com.sufra.menu.Menu;
import com.sufra.menu.MenuItem;



import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Issue A acceptance tests. The first four pass on today's array code too: they guard the refactor. */
class MenuTest {

    private Menu menu;
    private MenuItem koshary;
    private MenuItem hawawshi;
    private MenuItem omAli;
    private MenuItem molokhia;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        koshary = new MenuItem("KSH-L", "Koshary, large", 8_500, com.sufra.menu.Category.MAIN);
        omAli = new MenuItem("OMA-1", "Om Ali", 6_500, com.sufra.menu.Category.DESSERT);
        hawawshi = new MenuItem("HAW-1", "Hawawshi", 9_000, com.sufra.menu.Category.MAIN);
        molokhia = new MenuItem("MLK-R", "Molokhia with rice", 12_000, com.sufra.menu.Category.MAIN);
        menu.add(koshary);
        menu.add(omAli);
        menu.add(hawawshi);
        menu.add(molokhia);
    }

    // ---- Guard the refactor: these must stay green before and after ----

    @Test
    void findsADishByItsCode() {
        assertSame(hawawshi, menu.find("HAW-1"));
    }

    @Test
    void unknownCodeThrowsWithTheCode() {
        com.sufra.menu.ItemNotFoundException e = assertThrows(com.sufra.menu.ItemNotFoundException.class, () -> menu.find("PIZZA"));
        assertEquals("No menu item with code PIZZA", e.getMessage());
    }

    @Test
    void duplicateCodeIsRefusedAndTheMenuIsUnchanged() {
        MenuItem again = new MenuItem("KSH-L", "Koshary again", 9_000, com.sufra.menu.Category.MAIN);

        assertThrows(IllegalArgumentException.class, () -> menu.add(again));
        assertEquals(4, menu.size());
        assertSame(koshary, menu.find("KSH-L"));
    }

    @Test
    void theMenuStillHoldsAtMostFiftyDishes() {
        for (int i = 5; i <= Menu.CAPACITY; i++) {
            menu.add(new MenuItem("ITEM-" + i, "Dish " + i, 1_000, com.sufra.menu.Category.SIDE));
        }
        MenuItem oneTooMany = new MenuItem("EXTRA", "Extra", 1_000, com.sufra.menu.Category.SIDE);

        assertThrows(IllegalStateException.class, () -> menu.add(oneTooMany));
    }

    // ---- New behaviour: red until you write it ----

    @Test
    void itemsInKeepsMenuOrder() {
        assertEquals(List.of(koshary, hawawshi, molokhia), menu.itemsIn(com.sufra.menu.Category.MAIN));
    }

    @Test
    void aCategoryWithNoDishesGivesAnEmptyList() {
        assertTrue(menu.itemsIn(com.sufra.menu.Category.DRINK).isEmpty());
    }

    @Test
    void allItemsAreInTheOrderTheyWereAdded() {
        assertEquals(List.of(koshary, omAli, hawawshi, molokhia), menu.allItems());
    }

    @Test
    void theReturnedListCannotChangeTheMenu() {
        List<MenuItem> mains = menu.itemsIn(com.sufra.menu.Category.MAIN);

        assertThrows(UnsupportedOperationException.class, () -> mains.add(omAli));
        assertFalse(menu.itemsIn(com.sufra.menu.Category.MAIN).contains(omAli));
    }

    // ---- My own tests ----

    // 1) Boundary: dish number 50 is accepted, exactly at the limit
    @Test
    void theFiftiethDishIsAccepted() {
        for (int i = 5; i <= Menu.CAPACITY; i++) {
            menu.add(new MenuItem("ITEM-" + i, "Dish " + i, 1_000L, com.sufra.menu.Category.SIDE));
        }

        assertEquals(Menu.CAPACITY, menu.size());
        assertTrue(menu.contains("ITEM-" + Menu.CAPACITY));
    }

    // 2) Exception with its message
    @Test
    void duplicateCodeMessageNamesTheCode() {
        MenuItem again = new MenuItem("HAW-1", "Hawawshi again", 9_500L, com.sufra.menu.Category.MAIN);

        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> menu.add(again));

        assertEquals("Duplicate item code: HAW-1", e.getMessage());
    }

    // 3) allItems() is a snapshot: adding later does not change a list we already got
    @Test
    void allItemsIsASnapshotOfTheMenuAtThatMoment() {
        List<MenuItem> before = menu.allItems();

        menu.add(new MenuItem("TEA-1", "Tea", 2_000L, com.sufra.menu.Category.DRINK));

        assertEquals(4, before.size());
        assertEquals(5, menu.allItems().size());
    }
}