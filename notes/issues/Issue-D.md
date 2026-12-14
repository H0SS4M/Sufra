Title: SUFRA20: once per customer
Labels: collections, bug

---

Customers found out that SUFRA20 works again and again. Marketing wants it used **once per customer** (per phone number).

## What to change
In `com.sufra.pricing.PromoEngine`:
- Keep the codes each customer used in a `Map<Phone, Set<String>>`.
- Add `long redeem(String code, long subtotalPiastres, Phone customer)`: the same discount as `discountFor`, but a second use by the same phone throws `InvalidPromoException("SUFRA20 was already used by 010****5678")` (the code in upper case, the phone masked).
- A code is recorded **only when a discount is actually given**: no code means nothing is recorded, and a refused attempt (unknown code, order too small) does not use it up.
- Add `boolean hasUsed(Phone customer, String code)`.

**Watch out:** the tests create a **new** `Phone` object every time, as the app would. When `redeem` looks right and the tests are still red, look at what `Phone` is missing. Read the failure message carefully: `expected: <010****5678> but was: <010****5678>`.

## Questions to answer in your PR description
- What did you have to add to `Phone`, and why do `HashMap` and `HashSet` need **both** methods?
- What goes wrong if `hashCode()` is added but `equals()` is not?

## Acceptance tests
Put this file at `src/test/java/com/sufra/pricing/PromoOncePerCustomerTest.java` exactly as it is:

```java
package com.sufra.pricing;

import com.sufra.common.Phone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Issue D acceptance tests. Note: every test builds a NEW Phone object for the same number. */
class PromoOncePerCustomerTest {

    private PromoEngine promos;

    @BeforeEach
    void setUp() {
        promos = new PromoEngine();
    }

    @Test
    void twoPhoneObjectsWithTheSameNumberAreEqual() {
        Phone aya = new Phone("01012345678");
        Phone ayaAgain = new Phone("01012345678");

        assertEquals(aya, ayaAgain);
        assertEquals(aya.hashCode(), ayaAgain.hashCode());
    }

    @Test
    void aSetCountsTheSamePhoneOnce() {
        Set<Phone> phones = new HashSet<>();
        phones.add(new Phone("01012345678"));
        phones.add(new Phone("01012345678"));

        assertEquals(1, phones.size());
    }

    @Test
    void firstUseGivesTheDiscount() {
        assertEquals(4_000, promos.redeem("SUFRA20", 20_000, new Phone("01012345678")));
    }

    @Test
    void secondUseBySameCustomerIsRefused() {
        promos.redeem("SUFRA20", 20_000, new Phone("01012345678"));

        InvalidPromoException e = assertThrows(InvalidPromoException.class,
                () -> promos.redeem("sufra20", 30_000, new Phone("01012345678")));
        assertEquals("SUFRA20 was already used by 010****5678", e.getMessage());
    }

    @Test
    void anotherCustomerCanStillUseIt() {
        promos.redeem("SUFRA20", 20_000, new Phone("01012345678"));

        assertEquals(4_000, promos.redeem("SUFRA20", 20_000, new Phone("01198765432")));
    }

    @Test
    void aRefusedAttemptDoesNotUseUpTheCode() {
        Phone omar = new Phone("01198765432");
        assertThrows(InvalidPromoException.class, () -> promos.redeem("SUFRA20", 10_000, omar));   // below EGP 150

        assertFalse(promos.hasUsed(new Phone("01198765432"), "SUFRA20"));
        assertEquals(4_000, promos.redeem("SUFRA20", 20_000, new Phone("01198765432")));
        assertTrue(promos.hasUsed(new Phone("01198765432"), "SUFRA20"));
    }

    @Test
    void noCodeIsNeverRecorded() {
        Phone aya = new Phone("01012345678");

        assertEquals(0, promos.redeem(null, 50_000, aya));
        assertEquals(0, promos.redeem(" ", 50_000, aya));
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
