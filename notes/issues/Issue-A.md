Title: Menu: find dishes with a Map, and list a category
Labels: collections, good first issue

---

The menu keeps its dishes in an array of 50 and searches it with a loop every time. As the menu grows, we want a quick lookup by code **and** to keep the menu in the order the kitchen added the dishes.

## What to change
In `com.sufra.menu.Menu`:
- Replace `MenuItem[] items` and `count` with a `Map<String, MenuItem>`. Pick the map that **keeps insertion order**.
- `find`, `contains`, `add` and `size` keep working exactly as today: the first four tests below already pass on the array code. They are your safety net for the refactor.
- Add `List<MenuItem> allItems()`: every dish in the order it was added.
- Add `List<MenuItem> itemsIn(Category category)`: the dishes of one category, in menu order; an empty list if there are none.
- Nobody outside `Menu` may change the menu through these lists.

## Questions to answer in your PR description
- Which `Map` did you choose, and why not `HashMap`?
- `List.copyOf` or `Collections.unmodifiableList`: which did you use, and what is the difference?

## Acceptance tests
Put this file at `src/test/java/com/sufra/menu/MenuTest.java` exactly as it is:

```java
package com.sufra.menu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        koshary = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);
        omAli = new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT);
        hawawshi = new MenuItem("HAW-1", "Hawawshi", 9_000, Category.MAIN);
        molokhia = new MenuItem("MLK-R", "Molokhia with rice", 12_000, Category.MAIN);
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
        ItemNotFoundException e = assertThrows(ItemNotFoundException.class, () -> menu.find("PIZZA"));
        assertEquals("No menu item with code PIZZA", e.getMessage());
    }

    @Test
    void duplicateCodeIsRefusedAndTheMenuIsUnchanged() {
        MenuItem again = new MenuItem("KSH-L", "Koshary again", 9_000, Category.MAIN);

        assertThrows(IllegalArgumentException.class, () -> menu.add(again));
        assertEquals(4, menu.size());
        assertSame(koshary, menu.find("KSH-L"));
    }

    @Test
    void theMenuStillHoldsAtMostFiftyDishes() {
        for (int i = 5; i <= Menu.CAPACITY; i++) {
            menu.add(new MenuItem("ITEM-" + i, "Dish " + i, 1_000, Category.SIDE));
        }
        MenuItem oneTooMany = new MenuItem("EXTRA", "Extra", 1_000, Category.SIDE);

        assertThrows(IllegalStateException.class, () -> menu.add(oneTooMany));
    }

    // ---- New behaviour: red until you write it ----

    @Test
    void itemsInKeepsMenuOrder() {
        assertEquals(List.of(koshary, hawawshi, molokhia), menu.itemsIn(Category.MAIN));
    }

    @Test
    void aCategoryWithNoDishesGivesAnEmptyList() {
        assertTrue(menu.itemsIn(Category.DRINK).isEmpty());
    }

    @Test
    void allItemsAreInTheOrderTheyWereAdded() {
        assertEquals(List.of(koshary, omAli, hawawshi, molokhia), menu.allItems());
    }

    @Test
    void theReturnedListCannotChangeTheMenu() {
        List<MenuItem> mains = menu.itemsIn(Category.MAIN);

        assertThrows(UnsupportedOperationException.class, () -> mains.add(omAli));
        assertFalse(menu.itemsIn(Category.MAIN).contains(omAli));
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
