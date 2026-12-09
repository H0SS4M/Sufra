# Sufra · سفرة

Sufra is a cloud kitchen in Cairo that delivers Egyptian home food: koshary, hawawshi, molokhia, feteer, Om Ali.
This repository is the start of Sufra's backend. We will grow it session by session.

The project is **plain Java**, targets **Java 17**, and uses Maven to build and run its tests.
Install a JDK 17 and Maven.

## Build, test, and run

From the repository folder, run the tests and build with Maven:

```
mvn test
```

Run the sample application with:

```
mvn package
java -cp target/classes com.sufra.SufraApp
```

The sample output includes:

```
Sufra - tonight's orders
Menu has 8 items
SF-1001 010****5678 6 km, no promo   -> Subtotal EGP 230.00 | Discount EGP 0.00 | Delivery EGP 25.00 | Total EGP 255.00
SF-1002 011****5432 2 km, SUFRA20  -> Subtotal EGP 420.00 | Discount EGP 50.00 | Delivery EGP 0.00 | Total EGP 370.00
SF-1003 012****7890 9 km, no promo   -> Subtotal EGP 300.00 | Discount EGP 0.00 | Delivery EGP 0.00 | Total EGP 300.00
SF-1003 is OUT_FOR_DELIVERY
```

## The code

| Package | Classes | What they do |
|---|---|---|
| `com.sufra.common` | `Phone`, `Egp` | A validated, masked phone number; money formatting |
| `com.sufra.menu` | `MenuItem`, `Category`, `Menu`, `ItemNotFoundException` | The dishes and the menu |
| `com.sufra.order` | `Order`, `OrderLine`, `OrderStatus`, `Checkout`, `Receipt` | Orders, their status, and pricing an order |
| `com.sufra.pricing` | `DeliveryFeeCalculator`, `PromoEngine`, `InvalidPromoException` | Delivery fees and promo codes |
| `com.sufra` | `SufraApp` | A sample run |

## Business rules

Money is always `long` piastres (EGP 1 = 100 piastres). Phone numbers are 11 digits starting with `01`, and are always printed masked.

**Menu items**
- Code and name are required, price must be positive, category is required.
- A menu holds at most 50 items, and item codes are unique. `find` throws `ItemNotFoundException` for an unknown code.

**Orders**
- A line's quantity is 1 to 20. An order holds at most 10 lines.
- Lines can be added only while the order is `PLACED`.
- Status: `PLACED` → `PREPARING` → `OUT_FOR_DELIVERY` → `DELIVERED`. An empty order cannot start preparing.
- An order can be `CANCELLED` only while it is `PLACED` or `PREPARING`.
- Anything else throws `IllegalStateException`.

**Delivery fee** (`DeliveryFeeCalculator`)

| Distance | Fee |
|---|---|
| 1 to 3 km | EGP 15 |
| 4 to 7 km | EGP 25 |
| 8 to 15 km | EGP 40 |
| below 1 km or above 15 km | `IllegalArgumentException` (outside the delivery zone) |

**Orders of EGP 300.00 or more deliver for free.** The subtotal before any discount decides this.

**Promo code SUFRA20** (`PromoEngine`)
- No code (null or blank): no discount. The code is not case-sensitive.
- Any other code: `InvalidPromoException`.
- The order must be at least EGP 150.00, otherwise `InvalidPromoException`.
- 20% off the subtotal, never more than EGP 50.00.

**Checkout**: total = subtotal − discount + delivery fee. An empty order cannot be checked out.

## Contributing

1. Fork this repository and clone your fork.
2. Create a branch: `feature/<your-name>-tests`.
3. Make your change, commit, push to your fork.
4. Open a pull request to this repository and fill in the template.

Never commit build output (`out/`, `target/`) or IDE files.
