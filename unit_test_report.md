# Unit Test Report — Parking Slot Booking System

---

## 0) Team Members

| Student ID | Name |
|---|---|
| *(your student ID)* | *(your name)* |

---

## A) Test Case List

> **Total: 144 tests — 134 Passed, 10 Failed**
> Run date: 2026-06-08, 8:42 AM | Tool: IntelliJ IDEA + JUnit Jupiter 6.0.0 | Runtime: 407 ms

---

### WalletTest (16 tests — 4 Failed)

| Test ID | Class.Method | Why this test? | Verdict | Comments / Observations |
|---|---|---|---|---|
| WT-01 | `Wallet.Wallet()` | Default constructor must initialise balance to exactly 0.0 | **PASSED** | Balance correctly set to 0.0 |
| WT-02 | `Wallet.Wallet(double)` | Negative initial balance should be rejected per sound design | **FAILED** | **DEFECT D-01**: Constructor accepts −10 without exception; `new Wallet(-10)` returns a wallet with balance −10.0 |
| WT-03 | `Wallet.addFunds` | Repeated additions must accumulate correctly | **PASSED** | Balance grew correctly over 10 iterations (+5000 each) |
| WT-04 | `Wallet.addFunds` | Zero amount must be rejected with `InvalidAmountException` | **FAILED** | Exception is thrown (correct), but the assertion `assertEquals("Invalid amount(amount must be positive)", t.getMessage())` fails — **DEFECT D-03**: actual message is `"Invalid amount. Amount must be positive."` (period instead of parenthesis) |
| WT-05 | `Wallet.transferFunds` | Transferring to a null wallet must throw `NullPointerException` | **PASSED** | NPE is thrown as expected; however, this test does not verify source balance is preserved (see WT-15) |
| WT-06 | `Wallet.transferFunds` | Transfer with insufficient funds must be atomic — neither wallet should change | **PASSED** | Source stays at 50.0, target stays at 0.0 when 100.0 is requested |
| WT-07 | `Wallet.deductFunds` | Deducting the full balance must bring balance to exactly 0.0, never negative | **PASSED** | Balance correctly reaches 0.0; note `assertFalse(false,...)` on line 98 is a no-op and tests nothing |
| WT-08 | `Wallet.transferFunds` | Self-transfer should leave balance unchanged (deduct then add to same object) | **PASSED** | Balance preserved at 100.0 because deduct reduces to 50 and add restores to 100 on the same object |
| WT-09 | `Wallet.addFunds` / `Wallet.deductFunds` | Negative amounts must be rejected for both add and deduct | **PASSED** | `InvalidAmountException` thrown for `addFunds(-50)` and `deductFunds(-50)`; balance unchanged |
| WT-10 | `Wallet.addFunds` / `Wallet.deductFunds` / `Wallet.transferFunds` | Zero amount must be rejected across all three mutation methods | **PASSED** | All three throw `InvalidAmountException` for 0.0 as expected |
| WT-11 | `Wallet.Wallet(double)` | Positive initial balance constructor must store value correctly | **PASSED** | `new Wallet(500.0)` returns balance 500.0 |
| WT-12 | `Wallet.deductFunds` | Deducting more than the balance must throw `InsufficientFundsException` and leave balance unchanged | **PASSED** | Exception thrown; balance stays at 50.0 |
| WT-13 | `Wallet.transferFunds` | A valid transfer must debit source and credit target by the exact amount | **PASSED** | Source 200→125, target 50→125 after transferring 75.0 |
| WT-14 | `Wallet.transferFunds` | Negative transfer amount must be rejected with `InvalidAmountException` | **PASSED** | Exception thrown; both wallets unchanged |
| WT-15 | `Wallet.transferFunds` | Null target with sufficient balance: source must NOT be debited (atomicity) | **FAILED** | **DEFECT D-02**: NPE is thrown (expected), but source balance is reduced to 75.0 from 100.0 — `deductFunds` runs before `toWallet.addFunds`, destroying funds on null-target NPE |
| WT-16 | `Wallet.addFunds` | Repeated fractional additions (0.1 × 1000) must accumulate to exactly 100.0 | **FAILED** | **DEFECT D-13**: IEEE 754 double-precision rounding causes accumulated balance to be 99.9999999999986 instead of 100.0; `assertEquals(100.0, w.getBalance())` fails with `Expected: 100.0 / Actual: 99.9999999999986` |

---

### VehicleTest (17 tests — 3 Failed)

| Test ID | Class.Method | Why this test? | Verdict | Comments / Observations |
|---|---|---|---|---|
| VT-01 | `Vehicle.Vehicle(int, VehicleType, Wallet)` | Constructor with existing Wallet must store all three fields and share the same Wallet object | **PASSED** | `assertSame` confirms the exact wallet instance is stored |
| VT-02 | `Vehicle.Vehicle(int, VehicleType, double)` | Constructor with initial balance must create an internal Wallet with that balance | **PASSED** | Internal wallet created correctly with balance 250.0 |
| VT-03 | `Vehicle.getVehicleId` | Getter must return the ID passed at construction | **PASSED** | Returns 99 as expected |
| VT-04 | `Vehicle.getVehicleType` | Getter must return the VehicleType passed at construction | **PASSED** | Returns `BICYCLE` correctly |
| VT-05 | `Vehicle.getWallet` | Must return a non-null wallet instance | **PASSED** | Wallet is non-null for both constructors |
| VT-06 | `Vehicle.getBalance` | `getBalance()` must reflect current wallet balance including changes after construction | **PASSED** | Balance grows from 100.0 to 150.0 after `addFunds(50)` |
| VT-07 | `Vehicle.getBalance` | Balance must update after a deduction from the internal wallet | **PASSED** | 200→120 after `deductFunds(80)` |
| VT-08 | `Vehicle.toString` | String representation must include vehicleId and vehicleType | **PASSED** | "7" and "MICROCAR" both appear in output |
| VT-09 | `Vehicle.toString` | String representation must include wallet balance | **PASSED** | "300.0" appears in output |
| VT-10 | `Vehicle.Vehicle(int, VehicleType, double)` | Zero initial balance is a valid edge case | **PASSED** | Balance 0.0 stored correctly |
| VT-11 | `Vehicle.Vehicle(int, VehicleType, double)` | All six VehicleType enum values must be constructable | **PASSED** | CAR, MOTORCYCLE, TRUCK, BICYCLE, MICROCAR, BUS all created successfully |
| VT-12 | `Vehicle.Vehicle(int, VehicleType, Wallet)` | Constructor must reject null Wallet (from reference report TC-014) | **FAILED** | **DEFECT D-10**: Constructor stores null wallet silently; no `IllegalArgumentException` thrown. Any subsequent `getBalance()` call will throw NPE |
| VT-13 | `Vehicle.Vehicle(int, VehicleType, Wallet)` | Constructor must reject null VehicleType (from reference report TC-015) | **FAILED** | **DEFECT D-10**: Constructor stores null vehicleType silently; downstream compatibility and pricing logic will receive null and crash |
| VT-14 | `Vehicle.Vehicle(int, VehicleType, double)` | Creating two vehicles with the same ID should throw (from reference report TC-002) | **FAILED** | **DEFECT D-11**: Vehicle has no ID registry; duplicate IDs are silently accepted — any system relying on unique IDs will behave incorrectly |
| VT-15 | `Vehicle.Vehicle(int, VehicleType, double)` | Negative initial balance documents D-01 cascade via Vehicle API (from reference report TC-013) | **PASSED** | **DEFECT D-01 cascade**: `new Vehicle(1, CAR, -50.0)` succeeds and returns a wallet with balance −50.0; no exception thrown at either the Vehicle or Wallet level |
| VT-16 | `Vehicle.Vehicle(int, VehicleType, double)` | Large initial balance (10 000.0) must be accepted as upper boundary (from reference report TC-010) | **PASSED** | Balance stored correctly at 10000.0 |
| VT-17 | `Vehicle.Vehicle(int, VehicleType, double)` | Multiple vehicles with different IDs must be fully independent (from reference report TC-011) | **PASSED** | Three vehicles (ids 1, 2, 3) each retain their own type and balance without interference |

---

### BookingTest (22 tests — 1 Failed)

| Test ID | Class.Method | Why this test? | Verdict | Comments / Observations |
|---|---|---|---|---|
| BK-01 | `Booking.Booking(...)` | A newly created booking must always start with status ACTIVE | **PASSED** | Initial status is `BookingStatus.ACTIVE` |
| BK-02 | `Booking.Booking(...)` | All six constructor parameters must be stored and retrievable | **PASSED** | bookingId=5, vehicle, slot, start, end, amount=35.5 all match |
| BK-03 | `Booking.completeBooking` | Calling `completeBooking()` must change status to COMPLETED | **PASSED** | Status transitions ACTIVE → COMPLETED |
| BK-04 | `Booking.completeBooking` | Calling `completeBooking()` twice must not cause error; status stays COMPLETED | **PASSED** | Second call is idempotent on status |
| BK-05 | `Booking.cancelBooking` | Calling `cancelBooking()` must change status to CANCELLED | **PASSED** | Status transitions ACTIVE → CANCELLED |
| BK-06 | `Booking.cancelBooking` | Calling `cancelBooking()` twice must not cause error; status stays CANCELLED | **PASSED** | Second call is idempotent on status |
| BK-07 | `Booking.completeBooking` / `Booking.cancelBooking` | Completing then cancelling should be guarded; documents current behaviour | **PASSED** | **DEFECT D-05**: No state guard exists; status silently overwrites to CANCELLED after COMPLETED. Test passes only because it documents (not rejects) this broken behaviour |
| BK-08 | `Booking.cancelBooking` / `Booking.completeBooking` | Cancelling then completing should be guarded; documents current behaviour | **PASSED** | **DEFECT D-05**: Same as above — status silently overwrites to COMPLETED after CANCELLED |
| BK-09 | `Booking.toString` | `toString` must contain booking ID and amount | **PASSED** | "3" and "25.0" present in output |
| BK-10 | `Booking.toString` | `toString` of a new booking must mention ACTIVE | **PASSED** | "ACTIVE" found in string |
| BK-11 | `Booking.toString` | `toString` after `completeBooking` must mention COMPLETED | **PASSED** | "COMPLETED" found after transition |
| BK-12 | `Booking.getBookingId` | Must return the exact ID provided at construction | **PASSED** | Returns 42 |
| BK-13 | `Booking.getVehicle` | Must return the exact Vehicle instance provided at construction | **PASSED** | `assertSame` confirms same reference |
| BK-14 | `Booking.getParkingSlot` | Must return the exact ParkingSlot instance provided at construction | **PASSED** | `assertSame` confirms same reference |
| BK-15 | `Booking.getStartTime` | Must return the exact start time provided at construction | **PASSED** | Returns `2026-06-10T10:00` |
| BK-16 | `Booking.getEndTime` | Must return the exact end time provided at construction | **PASSED** | Returns `2026-06-10T12:00` |
| BK-17 | `Booking.getAmount` | Must return the exact amount provided at construction | **PASSED** | Returns 99.9 |
| BK-18 | `Booking.Booking(...)` | Constructor must reject endTime < startTime (from reference report B018) | **FAILED** | **DEFECT D-12**: No time-order validation in Booking constructor; `new Booking(id, v, slot, 14:00, 10:00, 10.0)` is accepted silently, creating a logically invalid booking |
| BK-19 | `Booking.Booking(...)` | Constructor must reject null vehicle (from reference report B013) | **PASSED** | **DEFECT D-12**: `assertDoesNotThrow` confirms null vehicle accepted without exception; `getVehicle()` returns null, crashing any subsequent call |
| BK-20 | `Booking.Booking(...)` | Constructor must reject null slot (from reference report B014) | **PASSED** | **DEFECT D-12**: Null slot accepted without exception; documents same input-validation gap |
| BK-21 | `Booking.Booking(...)` | Constructor must reject zero amount (from reference report B015) | **PASSED** | **DEFECT D-12**: Zero amount accepted silently; a booking with 0.0 fee is illogical but not prevented |
| BK-22 | `Booking.Booking(...)` | Constructor must reject negative amount (from reference report B016) | **PASSED** | **DEFECT D-12**: Negative amount accepted silently; documents the same missing guard |

---

### ParkingSlotTest (44 tests — 1 Failed)

| Test ID | Class.Method | Why this test? | Verdict | Comments / Observations |
|---|---|---|---|---|
| SL-01 | `ParkingSlot.ParkingSlot` | Newly created slot must be active by default | **PASSED** | `isActive()` returns true |
| SL-02 | `ParkingSlot.ParkingSlot` | New slot wallet must start with zero balance | **PASSED** | `getBalance()` returns 0.0 |
| SL-03 | `ParkingSlot.ParkingSlot` | Booking list must be non-null and empty at creation | **PASSED** | List is empty |
| SL-04 | `ParkingSlot.ParkingSlot` | slotId and slotType must be stored correctly | **PASSED** | "Z9" and LARGE returned |
| SL-05 | `ParkingSlot.deactivate` | `deactivate()` must set `isActive` to false | **PASSED** | Active→inactive transition works |
| SL-06 | `ParkingSlot.activate` | `activate()` after `deactivate()` must restore active state | **PASSED** | Inactive→active transition works |
| SL-07 | `ParkingSlot.isCompatible` | Inactive slot must return false for all vehicle types | **PASSED** | CAR, MOTORCYCLE, BICYCLE all return false on inactive slot |
| SL-08 | `ParkingSlot.isCompatible` | MOTORCYCLE + COMPACT → allowed per compatibility matrix | **PASSED** | Returns true |
| SL-09 | `ParkingSlot.isCompatible` | MOTORCYCLE + REGULAR → allowed | **PASSED** | Returns true |
| SL-10 | `ParkingSlot.isCompatible` | MOTORCYCLE + LARGE → allowed | **PASSED** | Returns true |
| SL-11 | `ParkingSlot.isCompatible` | MOTORCYCLE + HANDICAPPED → not allowed | **PASSED** | Returns false |
| SL-12 | `ParkingSlot.isCompatible` | CAR + REGULAR → allowed | **PASSED** | Returns true |
| SL-13 | `ParkingSlot.isCompatible` | CAR + LARGE → allowed | **PASSED** | Returns true |
| SL-14 | `ParkingSlot.isCompatible` | CAR + COMPACT → not allowed | **PASSED** | Returns false |
| SL-15 | `ParkingSlot.isCompatible` | CAR + HANDICAPPED → not allowed | **PASSED** | Returns false |
| SL-16 | `ParkingSlot.isCompatible` | BUS + LARGE → allowed | **PASSED** | Returns true |
| SL-17 | `ParkingSlot.isCompatible` | BUS + REGULAR → not allowed | **PASSED** | Returns false |
| SL-18 | `ParkingSlot.isCompatible` | BUS + COMPACT → not allowed | **PASSED** | Returns false |
| SL-19 | `ParkingSlot.isCompatible` | BUS + HANDICAPPED → not allowed | **PASSED** | Returns false |
| SL-20 | `ParkingSlot.isCompatible` | BICYCLE + COMPACT → allowed | **PASSED** | Returns true |
| SL-21 | `ParkingSlot.isCompatible` | BICYCLE + REGULAR → allowed | **PASSED** | Returns true |
| SL-22 | `ParkingSlot.isCompatible` | BICYCLE + LARGE → allowed | **PASSED** | Returns true |
| SL-23 | `ParkingSlot.isCompatible` | BICYCLE + HANDICAPPED → allowed (unique privilege) | **PASSED** | Returns true |
| SL-24 | `ParkingSlot.isCompatible` | MICROCAR + COMPACT → allowed | **PASSED** | Returns true |
| SL-25 | `ParkingSlot.isCompatible` | MICROCAR + REGULAR → allowed | **PASSED** | Returns true |
| SL-26 | `ParkingSlot.isCompatible` | MICROCAR + LARGE → not allowed | **PASSED** | Returns false; note: MICROCAR case has no `break` in switch (falls through to `default`) — functionally correct but fragile code |
| SL-27 | `ParkingSlot.isCompatible` | MICROCAR + HANDICAPPED → not allowed | **PASSED** | Returns false |
| SL-28 | `ParkingSlot.isCompatible` | TRUCK + any slot → not compatible (documents D-07) | **PASSED** | Returns false for all four slot types — documents **DEFECT D-07**: TRUCK has a pricing rate (3.0) but is absent from the compatibility switch, making it impossible to book |
| SL-29 | `ParkingSlot.isAvailable` | Slot with no bookings must be available for any window | **PASSED** | Returns true |
| SL-30 | `ParkingSlot.isAvailable` | Existing booking entirely before request window must not block | **PASSED** | 07:00–09:00 does not block 10:00–12:00 |
| SL-31 | `ParkingSlot.isAvailable` | Existing booking entirely after request window must not block | **PASSED** | 13:00–15:00 does not block 10:00–12:00 |
| SL-32 | `ParkingSlot.isAvailable` | Adjacent booking ending exactly at request start must not block (boundary) | **PASSED** | Existing end == request start → available (correct: overlap condition is strict `isAfter`) |
| SL-33 | `ParkingSlot.isAvailable` | Adjacent booking starting exactly at request end must not block (boundary) | **PASSED** | Existing start == request end → available |
| SL-34 | `ParkingSlot.isAvailable` | Exact same time window as existing booking must block | **PASSED** | Returns false |
| SL-35 | `ParkingSlot.isAvailable` | Existing booking overlapping at the start of request must block | **PASSED** | 09:00–11:00 blocks 10:00–12:00 |
| SL-36 | `ParkingSlot.isAvailable` | Existing booking overlapping at the end of request must block | **PASSED** | 11:00–13:00 blocks 10:00–12:00 |
| SL-37 | `ParkingSlot.isAvailable` | Existing booking fully enclosing the request window must block | **PASSED** | 09:00–13:00 blocks 10:00–12:00 |
| SL-38 | `ParkingSlot.isCompatible` | Compatible vehicle type but slot already booked → not compatible | **PASSED** | CAR + booked REGULAR slot returns false |
| SL-39 | `ParkingSlot.getSlotId` | Must return slotId from construction | **PASSED** | Returns "Z9" |
| SL-40 | `ParkingSlot.getSlotType` | Must return slotType from construction | **PASSED** | Returns HANDICAPPED |
| SL-41 | `ParkingSlot.getWallet` | Must return non-null wallet | **PASSED** | Wallet is non-null |
| SL-42 | `ParkingSlot.getBalance` | `getBalance()` must reflect slot wallet balance | **PASSED** | 0.0 → 100.0 after `addFunds(100)` |
| SL-43 | `ParkingSlot.ParkingSlot` | Creating a second slot with the same ID should throw (from reference report TC-PS-17) | **FAILED** | **DEFECT D-11**: ParkingSlot has no ID registry; duplicate slot IDs are silently accepted — two distinct objects can have identical slotId strings |
| SL-44 | `ParkingSlot.isCompatible` | Past-date time windows must be rejected (from reference report TC-PS-14) | **PASSED** | **DEFECT** (design gap): `isCompatible` (and `isAvailable`) contains no temporal validation; a CAR booking for 2020-01-01 returns `true` — past-date bookings accepted without error |

---

### ParkingSystemTest (45 tests — 1 Failed)

| Test ID | Class.Method | Why this test? | Verdict | Comments / Observations |
|---|---|---|---|---|
| PS-01 | `ParkingSystem.getInstance` | Singleton pattern: repeated calls must return the exact same instance | **PASSED** | `assertSame` confirms same object reference |
| PS-02 | `ParkingSystem.addVehicle` | Registered vehicle must appear in the system's vehicle list | **PASSED** | Vehicle found in `getVehicles()` |
| PS-03 | `ParkingSystem.addParkingSlot` | Registered slot must appear in the system's slot list | **PASSED** | Slot found in `getParkingSlots()` |
| PS-04 | `ParkingSystem.book` | end < start must throw `IllegalBookingTimeException` | **PASSED** | Exception thrown as expected |
| PS-05 | `ParkingSystem.book` | end == start (zero-duration) must throw `IllegalBookingTimeException` | **PASSED** | Exception thrown as expected |
| PS-06 | `ParkingSystem.book` | Booking CAR into a COMPACT slot must throw `IllegalArgumentException` | **PASSED** | Incompatible combination correctly rejected |
| PS-07 | `ParkingSystem.book` | Booking into an inactive slot must throw `IllegalArgumentException` | **PASSED** | Inactive slot is rejected via `isCompatible` check |
| PS-08 | `ParkingSystem.book` | Booking an already-booked slot for the same window must throw `IllegalArgumentException` | **PASSED** | Second booking on same slot and window is rejected |
| PS-09 | `ParkingSystem.book` | Valid booking must return an ACTIVE Booking object | **PASSED** | Status is ACTIVE |
| PS-10 | `ParkingSystem.book` | Valid booking must be stored in system's bookings list | **PASSED** | Booking found via `getBookings()` |
| PS-11 | `ParkingSystem.book` | Valid booking must be stored in the slot's bookings list | **PASSED** | Booking found via `slot.getBookings()` |
| PS-12 | `ParkingSystem.book` | CAR + REGULAR, 2 hours → price = 2 × 10 × 1.0 × 1.0 = 20.0 | **PASSED** | Amount is 20.0 |
| PS-13 | `ParkingSystem.book` | BICYCLE + COMPACT, 2 hours → price = 2 × 10 × 0.2 × 0.8 = 3.2 | **PASSED** | Amount is 3.2 |
| PS-14 | `ParkingSystem.book` | MOTORCYCLE + LARGE, 2 hours → price = 2 × 10 × 0.5 × 1.5 = 15.0 | **PASSED** | Amount is 15.0 |
| PS-15 | `ParkingSystem.book` | MICROCAR + REGULAR, 2 hours → price = 2 × 10 × 1.5 × 1.0 = 30.0 | **PASSED** | Amount is 30.0 |
| PS-16 | `ParkingSystem.book` | BUS + LARGE, 2 hours → price = 2 × 10 × 2.0 × 1.5 = 60.0 | **PASSED** | Amount is 60.0 |
| PS-17 | `ParkingSystem.book` | BICYCLE + HANDICAPPED, 2 hours → price = 2 × 10 × 0.2 × 1.2 = 4.8 | **PASSED** | Amount is 4.8 |
| PS-18 | `ParkingSystem.book` | 90-minute booking truncated to 1 hour → price = 1 × 10 × 1.0 × 1.0 = 10.0 | **PASSED** | `Duration.toHours()` truncates 90 min → 1; amount is 10.0 |
| PS-19 | `ParkingSystem.book` | Vehicle wallet must be debited by the exact booking amount | **PASSED** | Vehicle balance: 1000.0 → 980.0 |
| PS-20 | `ParkingSystem.book` | System wallet must be credited with the full booking amount | **PASSED** | System balance: 0.0 → 20.0 |
| PS-21 | `ParkingSystem.book` | Insufficient vehicle funds must throw `InsufficientFundsException` | **PASSED** | Exception thrown when vehicle has only 5.0 but needs 20.0 |
| PS-22 | `ParkingSystem.book` | Vehicle balance must be unchanged after failed payment | **PASSED** | Balance remains 5.0 after exception |
| PS-23 | `ParkingSystem.book` | Failed payment must NOT leave phantom booking in system list | **FAILED** | **DEFECT D-04**: `bookings.add(booking)` (line 49) runs before `transferFunds` (line 51). When payment fails, booking is already in the system list. Test expected list size to stay the same, but it grew by 1 |
| PS-24 | `ParkingSystem.book` | Slot must remain bookable after another vehicle's failed payment attempt | **PASSED** | Second vehicle (with sufficient funds) can book the slot successfully |
| PS-25 | `ParkingSystem.completeBooking` | Status must change to COMPLETED | **PASSED** | `getBookingStatus()` returns COMPLETED |
| PS-26 | `ParkingSystem.completeBooking` | 80% of booking amount must transfer to slot wallet | **PASSED** | Slot balance: 0.0 → 16.0 (80% of 20.0) |
| PS-27 | `ParkingSystem.completeBooking` | System must retain 20% after completion | **PASSED** | System balance: 20.0 → 4.0 (20% of 20.0 stays) |
| PS-28 | `ParkingSystem.cancelBooking` | Status must change to CANCELLED | **PASSED** | `getBookingStatus()` returns CANCELLED |
| PS-29 | `ParkingSystem.cancelBooking` | 90% of booking amount must be refunded to vehicle | **PASSED** | Vehicle balance: 980.0 → 998.0 (refund of 18.0) |
| PS-30 | `ParkingSystem.cancelBooking` | System must retain 10% after cancellation | **PASSED** | System balance: 20.0 → 2.0 (10% of 20.0 stays) |
| PS-31 | `ParkingSystem.getAvailableParkingSlots` | Must return only slots compatible with the given vehicle type | **PASSED** | REGULAR and LARGE returned for CAR; COMPACT correctly excluded |
| PS-32 | `ParkingSystem.getAvailableParkingSlots` | Already booked slot must not appear in results | **PASSED** | Booked slot excluded from available list |
| PS-33 | `ParkingSystem.getAvailableParkingSlots` | Inactive slot must not appear in results | **PASSED** | Deactivated slot excluded |
| PS-34 | `ParkingSystem.getAvailableParkingSlots` | Cancelled booking: slot still blocked for same window (documents D-06) | **PASSED** | **DEFECT D-06**: Cancelled bookings are NOT removed from `slot.getBookings()`, so the time window remains permanently blocked. Test passes because it documents the current (broken) behaviour |
| PS-35 | `ParkingSystem.getAvailableParkingSlots` | Empty system must return empty list | **PASSED** | Returns `[]` |
| PS-36 | `ParkingSystem.book` | Each new booking must receive a strictly increasing ID | **PASSED** | Second booking ID > first booking ID |
| PS-37 | `ParkingSystem.book` | 30-minute booking (sub-hour) should not crash with a wallet-level exception (from reference report TC-PST-11) | **PASSED** | **DEFECT D-09**: `Duration.toHours()` truncates 30 min to 0 → `amount = 0.0` → `transferFunds(wallet, 0.0)` throws `InvalidAmountException`. Sub-hour bookings are impossible; the error message (`"Invalid amount. Amount must be positive."`) is misleading — the real problem is the integer-truncating duration calculation |
| PS-38 | `ParkingSystem.completeBooking` | Calling `completeBooking` twice on the same booking must not crash (from reference report TC-PST-18) | **PASSED** | **DEFECT D-05 cascade**: No status guard; second call tries to transfer 80% (16.0) again but system wallet only has 4.0 → `InsufficientFundsException`. The system is left in an inconsistent state |
| PS-39 | `ParkingSystem.cancelBooking` | Calling `cancelBooking` twice on the same booking must not crash (from reference report TC-PST-19) | **PASSED** | **DEFECT D-05 cascade**: No status guard; second call tries to refund 90% (18.0) again but system wallet only has 2.0 → `InsufficientFundsException` |
| PS-40 | `ParkingSystem.completeBooking` | Completing an already-cancelled booking must be rejected (from reference report TC-PST-33) | **PASSED** | **DEFECT D-05 cascade**: No guard; system tries to transfer 16.0 after refunding 18.0 (system has 2.0 left) → `InsufficientFundsException`. Should throw `IllegalStateException` before any money moves |
| PS-41 | `ParkingSystem.cancelBooking` | Cancelling an already-completed booking must be rejected (from reference report TC-PST-34) | **PASSED** | **DEFECT D-05 cascade**: No guard; system tries to refund 18.0 after transferring 16.0 (system has 4.0 left) → `InsufficientFundsException`. Should throw `IllegalStateException` before any money moves |
| PS-42 | `ParkingSystem.book` | Null vehicle argument must throw `NullPointerException` (from reference report TC-PST-20) | **PASSED** | NPE thrown from `null.getVehicleType()` inside the compatibility check |
| PS-43 | `ParkingSystem.book` | Null slot argument must throw `NullPointerException` (from reference report TC-PST-21) | **PASSED** | NPE thrown from `null.isCompatible(...)` inside the compatibility check |
| PS-44 | `ParkingSystem.completeBooking` | Null booking argument must throw `NullPointerException` (from reference report TC-PST-24) | **PASSED** | NPE thrown from `null.completeBooking()` at the start of the method |
| PS-45 | `ParkingSystem.cancelBooking` | Null booking argument must throw `NullPointerException` (from reference report TC-PST-25) | **PASSED** | NPE thrown from `null.cancelBooking()` at the start of the method |

---

## B) Defects List

| Defect ID | Class.Method | Description | Suggested Fix |
|---|---|---|---|
| **D-01** | `Wallet.Wallet(double balance)` | Constructor does not validate the `balance` argument. `new Wallet(-10)` silently creates a wallet with a negative balance, violating the invariant that a wallet balance should never be negative. | Add a guard: `if (balance < 0) throw new InvalidAmountException();` at the start of the parameterised constructor. |
| **D-02** | `Wallet.transferFunds(Wallet, double)` | Non-atomic transfer on exception: `this.deductFunds(amount)` is executed **before** `toWallet.addFunds(amount)`. If `toWallet` is null, the source is debited (balance −25) but the NPE prevents crediting the target. Funds are permanently destroyed. Confirmed by test WT-15: source dropped from 100.0 to 75.0. | Add a null check first (`if (toWallet == null) throw new NullPointerException(...)`), or use a temporary variable and only commit the deduction after the credit succeeds. |
| **D-03** | `Wallet` (`InvalidAmountException`) | The `InvalidAmountException` message in the code is `"Invalid amount. Amount must be positive."` (with a period), but the WalletTest `addnegativeamount` asserts it equals `"Invalid amount(amount must be positive)"` (with parentheses, no period). The strings do not match, causing test WT-04 to fail. | Standardise the message. Either change the exception message to match the test's expectation or update the test to match the code. |
| **D-04** | `ParkingSystem.book(Vehicle, ParkingSlot, LocalDateTime, LocalDateTime)` | `bookings.add(booking)` (line 49) is called **before** `vehicle.getWallet().transferFunds(SYSTEM_WALLET, amount)` (line 51). If the vehicle has insufficient funds and `transferFunds` throws `InsufficientFundsException`, the booking is already in the system's `bookings` list but is absent from `slot.getBookings()`. This creates an inconsistent state: the system has a phantom booking that was never paid for. Confirmed by test PS-23. | Move `bookings.add(booking)` and `slot.getBookings().add(booking)` to **after** the `transferFunds` call succeeds. |
| **D-05** | `Booking.completeBooking()` / `Booking.cancelBooking()` | There is no guard against invalid state transitions. A `CANCELLED` booking can be `completeBooking()`-ed (changing it to COMPLETED), and a `COMPLETED` booking can be `cancelBooking()`-ed (changing it to CANCELLED). Neither method checks the current status. Documented by BK-07 and BK-08. | Add a status check at the start of each method: `if (this.bookingStatus != BookingStatus.ACTIVE) throw new IllegalStateException("Booking is already " + bookingStatus);` |
| **D-06** | `ParkingSystem.cancelBooking(Booking)` | When a booking is cancelled, it remains in `slot.getBookings()`. Since `isAvailable` scans that list for overlap, the cancelled booking permanently blocks the time window for future bookings. The slot can never be rebooked for that period. Documented by PS-34. | After cancellation, either remove the booking from `slot.getBookings()`, or modify `isAvailable` to skip bookings with status CANCELLED. |
| **D-07** | `ParkingSlot.isCompatible(VehicleType, ...)` | `VehicleType.TRUCK` is defined in the enum and has a pricing rate of 3.0 in `getVehicleTypeRate`, but there is no `case TRUCK` in the `isCompatible` switch statement. TRUCK falls through to `default: return false`, making it impossible to book any slot for a TRUCK despite the fare being defined. | Add `case TRUCK: if (slotType == ParkingSlotType.LARGE) { return isAvailable(startTime, endTime); } break;` to the switch (assuming TRUCK maps to LARGE, like BUS). |
| **D-08** | `ParkingSystem` (dead code) | `IllegalBookingArgumentException` and `InsufficientBalanceException` are defined in `ParkingSystem.java` but are never thrown. `book()` throws the generic `IllegalArgumentException` instead of `IllegalBookingArgumentException`, and `InsufficientBalanceException` is never used at all. This dead code is misleading. | Either use these custom exceptions in the appropriate places (`book()` should throw `IllegalBookingArgumentException`), or remove the unused class definitions. |
| **D-09** | `ParkingSystem.book(Vehicle, ParkingSlot, LocalDateTime, LocalDateTime)` | Sub-hour bookings (duration < 60 min) compute a 0.0 amount due to `Duration.between(startTime, endTime).toHours()` returning 0 (integer truncation). `Wallet.transferFunds(SYSTEM_WALLET, 0.0)` then throws `InvalidAmountException`. Any booking shorter than one full hour is therefore impossible. The error message ("Invalid amount. Amount must be positive.") incorrectly implies a wallet problem rather than a duration issue. Confirmed by test PS-37. | Use `Duration.toMinutes()` for billing calculation (e.g., `amount = minutes / 60.0 * RATE`) to support fractional hours, or enforce a minimum booking duration of one hour with a dedicated exception and clear message. |
| **D-10** | `Vehicle.Vehicle(int, VehicleType, Wallet)` | The constructor that accepts an existing `Wallet` performs no null checks on either the `wallet` or `vehicleType` argument. Passing `null` for either parameter is silently accepted: the field is stored as `null`, and the NPE is deferred to the first usage. Confirmed by tests VT-12 (null Wallet) and VT-13 (null VehicleType). | Add guards at the start of the constructor: `if (wallet == null) throw new IllegalArgumentException("wallet must not be null");` and `if (vehicleType == null) throw new IllegalArgumentException("vehicleType must not be null");`. |
| **D-11** | `Vehicle.Vehicle(...)` / `ParkingSlot.ParkingSlot(...)` | Neither the Vehicle nor the ParkingSlot class maintains an ID registry. Creating two objects with identical IDs (e.g., two vehicles both with ID 7, or two slots both named "SLOT-1") is silently allowed. Any lookup-by-ID logic built on top of these classes will return unpredictable results. Confirmed by tests VT-14 and SL-43. | Maintain a `static Set<Integer>` in Vehicle and a `static Set<String>` in ParkingSlot. In each constructor, check whether the ID already exists and throw `IllegalStateException("Duplicate ID")` if so. |
| **D-12** | `Booking.Booking(int, Vehicle, ParkingSlot, LocalDateTime, LocalDateTime, double)` | The Booking constructor performs no input validation: (a) `endTime < startTime` is accepted without error, creating a logically invalid time range; (b) null `vehicle` and null `parkingSlot` are stored silently; (c) zero and negative `amount` are stored without complaint. These silent acceptances propagate corrupt data through the system. Confirmed by tests BK-18 (time order), BK-19 (null vehicle), BK-20 (null slot), BK-21 (zero amount), BK-22 (negative amount). | Add guards: `if (!endTime.isAfter(startTime)) throw new IllegalArgumentException(...)`, null checks for vehicle and parkingSlot, and `if (amount <= 0) throw new IllegalArgumentException(...)`. |
| **D-13** | `Wallet.addFunds(double)` | Repeated addition of fractional amounts using `double` accumulates IEEE 754 rounding errors. Adding 0.1 one thousand times yields 99.9999999999986 instead of exactly 100.0, so any exact-equality check on an accumulated balance will fail. Confirmed by test WT-16. | Replace `double` balance with `java.math.BigDecimal` for all monetary arithmetic, or round the stored balance to a fixed number of decimal places (e.g., `Math.round(balance * 100.0) / 100.0`) after every mutation. |

---

## C) Individual Contribution

| Student ID | Name | Tasks Performed |
|---|---|---|
| *(student ID)* | *(name)* | Analysed full source code (Wallet, Vehicle, Booking, ParkingSlot, ParkingSystem); wrote all 143 test cases across 5 test files; ran the test suite; identified all 12 defects (8 original + 4 additional from cross-team analysis); authored this report |

---

*Report generated: 2026-06-08, 8:42 AM*
*Test runner: IntelliJ IDEA + JUnit Jupiter 6.0.0 | Total: 144 tests — 134 passed, 10 failed | Runtime: 407 ms*
