Title: Kitchen: cook the order with the earliest promised time first
Labels: collections

---

The kitchen needs a queue, but not first-in-first-out: Sufra promises each customer a time, and the order promised earliest must be cooked first.

## What to build
New package `com.sufra.kitchen`:
- `record Ticket(Order order, LocalTime promisedBy)`: both required (`IllegalArgumentException`).
- `class Kitchen` with:
  - `void accept(Order order, LocalTime promisedBy)`: starts preparing the order (use `order.startPreparing()`, which already refuses empty or non-PLACED orders), then queues it.
  - `Order next()`: removes and returns the order promised earliest; equal times go by order id. On an empty kitchen throw `IllegalStateException("No orders waiting in the kitchen")`.
  - `int waiting()`
  - `List<String> waitingOrderIds()`: the waiting order ids **in cooking order**.
- Use a `PriorityQueue<Ticket>` with a `Comparator` built from `Comparator.comparing(...).thenComparing(...)`.

**Watch out:** one of the tests catches a classic `PriorityQueue` mistake. If it is red and you are sure your comparator is right, read how a PriorityQueue is iterated.

## Questions to answer in your PR description
- Why a `PriorityQueue` and not an `ArrayDeque` here?
- What did the `waitingListIsInCookingOrder` test teach you?

## Acceptance tests
Put this file at `src/test/java/com/sufra/kitchen/KitchenTest.java` exactly as it is:

```java
package com.sufra.kitchen;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.order.Order;
import com.sufra.order.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Issue C acceptance tests. */
class KitchenTest {

    private static final MenuItem KOSHARY = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);

    private Kitchen kitchen;

    @BeforeEach
    void setUp() {
        kitchen = new Kitchen();
    }

    private static Order orderWithFood(String id) {
        Order order = new Order(id, new Phone("01012345678"));
        order.addLine(KOSHARY, 1);
        return order;
    }

    @Test
    void earliestPromiseIsCookedFirst() {
        kitchen.accept(orderWithFood("SF-1"), LocalTime.of(20, 30));
        kitchen.accept(orderWithFood("SF-2"), LocalTime.of(20, 10));
        kitchen.accept(orderWithFood("SF-3"), LocalTime.of(20, 20));

        assertEquals("SF-2", kitchen.next().getId());
        assertEquals("SF-3", kitchen.next().getId());
        assertEquals("SF-1", kitchen.next().getId());
    }

    @Test
    void samePromisedTimeGoesByOrderId() {
        kitchen.accept(orderWithFood("SF-9"), LocalTime.of(21, 0));
        kitchen.accept(orderWithFood("SF-4"), LocalTime.of(21, 0));

        assertEquals("SF-4", kitchen.next().getId());
    }

    @Test
    void waitingListIsInCookingOrder() {
        kitchen.accept(orderWithFood("SF-A"), LocalTime.of(20, 0));
        kitchen.accept(orderWithFood("SF-B"), LocalTime.of(20, 30));
        kitchen.accept(orderWithFood("SF-C"), LocalTime.of(20, 10));
        kitchen.accept(orderWithFood("SF-D"), LocalTime.of(20, 40));
        kitchen.accept(orderWithFood("SF-E"), LocalTime.of(20, 20));

        assertEquals(List.of("SF-A", "SF-C", "SF-E", "SF-B", "SF-D"), kitchen.waitingOrderIds());
        assertEquals(5, kitchen.waiting());
    }

    @Test
    void acceptingStartsPreparing() {
        Order order = orderWithFood("SF-1");

        kitchen.accept(order, LocalTime.of(20, 0));

        assertEquals(OrderStatus.PREPARING, order.getStatus());
    }

    @Test
    void anEmptyOrderIsRefused() {
        Order empty = new Order("SF-0", new Phone("01012345678"));

        assertThrows(IllegalStateException.class, () -> kitchen.accept(empty, LocalTime.of(20, 0)));
        assertEquals(0, kitchen.waiting());
    }

    @Test
    void anOrderCannotEnterTheKitchenTwice() {
        Order order = orderWithFood("SF-1");
        kitchen.accept(order, LocalTime.of(20, 0));

        assertThrows(IllegalStateException.class, () -> kitchen.accept(order, LocalTime.of(20, 5)));
        assertEquals(1, kitchen.waiting());
    }

    @Test
    void nextOnAnEmptyKitchenExplainsWhy() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> kitchen.next());

        assertEquals("No orders waiting in the kitchen", e.getMessage());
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
