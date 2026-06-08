import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ParkingSystemTest {

    ParkingSystem system;
    LocalDateTime s;
    LocalDateTime e;

    @BeforeEach
    public void setUp() {
        system = ParkingSystem.getInstance();
        // Reset singleton state to isolate each test
        system.setVehicles(new ArrayList<>());
        system.setParkingSlots(new ArrayList<>());
        system.setBookings(new ArrayList<>());
        system.setSYSTEM_WALLET(new Wallet());
        s = LocalDateTime.of(2026, 6, 10, 10, 0);
        e = LocalDateTime.of(2026, 6, 10, 12, 0);
    }

    // --- Singleton ---

    @Test
    void getInstance_sameInstance() {
        ParkingSystem a = ParkingSystem.getInstance();
        ParkingSystem b = ParkingSystem.getInstance();
        assertSame(a, b);
    }

    // --- addVehicle / addParkingSlot ---

    @Test
    void addVehicle() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 100.0);
        system.addVehicle(v);
        assertTrue(system.getVehicles().contains(v));
    }

    @Test
    void addParkingSlot() {
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.addParkingSlot(slot);
        assertTrue(system.getParkingSlots().contains(slot));
    }

    // --- book: time validation ---

    @Test
    void book_endBeforeStart() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertThrows(IllegalBookingTimeException.class, () -> system.book(v, slot, e, s));
    }

    @Test
    void book_endEqualsStart() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertThrows(IllegalBookingTimeException.class, () -> system.book(v, slot, s, s));
    }

    // --- book: compatibility validation ---

    @Test
    void book_incompatibleSlot() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.COMPACT);
        assertThrows(IllegalArgumentException.class, () -> system.book(v, slot, s, e));
    }

    @Test
    void book_inactiveSlot() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.deactivate();
        assertThrows(IllegalArgumentException.class, () -> system.book(v, slot, s, e));
    }

    @Test
    void book_alreadyBooked() {
        Vehicle v1 = new Vehicle(1, VehicleType.CAR, 1000.0);
        Vehicle v2 = new Vehicle(2, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        system.book(v1, slot, s, e);

        assertThrows(IllegalArgumentException.class, () -> system.book(v2, slot, s, e));
    }

    // --- book: successful booking ---

    @Test
    void book_returnsActive() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        Booking b = system.book(v, slot, s, e);

        assertNotNull(b);
        assertEquals(BookingStatus.ACTIVE, b.getBookingStatus());
    }

    @Test
    void book_storedInSystem() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        Booking b = system.book(v, slot, s, e);

        assertTrue(system.getBookings().contains(b));
    }

    @Test
    void book_storedInSlot() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        Booking b = system.book(v, slot, s, e);

        assertTrue(slot.getBookings().contains(b));
    }

    // --- book: pricing ---

    @Test
    void book_car_regular() {
        // 2h * 10 * 1.0 (CAR) * 1.0 (REGULAR) = 20.0
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        Booking b = system.book(v, slot, s, e);

        assertEquals(20.0, b.getAmount(), 0.001);
    }

    @Test
    void book_bicycle_compact() {
        // 2h * 10 * 0.2 (BICYCLE) * 0.8 (COMPACT) = 3.2
        Vehicle v = new Vehicle(1, VehicleType.BICYCLE, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.COMPACT);

        Booking b = system.book(v, slot, s, e);

        assertEquals(3.2, b.getAmount(), 0.001);
    }

    @Test
    void book_motorcycle_large() {
        // 2h * 10 * 0.5 (MOTORCYCLE) * 1.5 (LARGE) = 15.0
        Vehicle v = new Vehicle(1, VehicleType.MOTORCYCLE, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.LARGE);

        Booking b = system.book(v, slot, s, e);

        assertEquals(15.0, b.getAmount(), 0.001);
    }

    @Test
    void book_microcar_regular() {
        // 2h * 10 * 1.5 (MICROCAR) * 1.0 (REGULAR) = 30.0
        Vehicle v = new Vehicle(1, VehicleType.MICROCAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        Booking b = system.book(v, slot, s, e);

        assertEquals(30.0, b.getAmount(), 0.001);
    }

    @Test
    void book_bus_large() {
        // 2h * 10 * 2.0 (BUS) * 1.5 (LARGE) = 60.0
        Vehicle v = new Vehicle(1, VehicleType.BUS, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.LARGE);

        Booking b = system.book(v, slot, s, e);

        assertEquals(60.0, b.getAmount(), 0.001);
    }

    @Test
    void book_bicycle_handicapped() {
        // 2h * 10 * 0.2 (BICYCLE) * 1.2 (HANDICAPPED) = 4.8
        Vehicle v = new Vehicle(1, VehicleType.BICYCLE, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.HANDICAPPED);

        Booking b = system.book(v, slot, s, e);

        assertEquals(4.8, b.getAmount(), 0.001);
    }

    @Test
    void book_fractionalHours() {
        // 90 min → Duration.toHours() = 1 → billed as 1 hour
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        LocalDateTime end90m = s.plusMinutes(90);

        Booking b = system.book(v, slot, s, end90m);

        // 1h * 10 * 1.0 * 1.0 = 10.0
        assertEquals(10.0, b.getAmount(), 0.001);
    }

    // --- book: wallet transfers ---

    @Test
    void book_deductsFromVehicle() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        Booking b = system.book(v, slot, s, e); // amount = 20.0

        assertEquals(980.0, v.getBalance(), 0.001);
    }

    @Test
    void book_creditsSystem() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        system.book(v, slot, s, e); // 20.0

        assertEquals(20.0, system.getBalance(), 0.001);
    }

    // --- book: insufficient funds (DEFECT exposed) ---

    @Test
    void book_insufficientFunds() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 5.0); // need 20.0
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        assertThrows(InsufficientFundsException.class, () -> system.book(v, slot, s, e));
    }

    @Test
    void book_insufficientFunds_noDeduct() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 5.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        try { system.book(v, slot, s, e); } catch (InsufficientFundsException ignored) {}

        assertEquals(5.0, v.getBalance(), 0.001);
    }

    @Test
    void book_insufficientFunds_phantom() {
        // DEFECT: bookings.add(booking) is called BEFORE transferFunds, so a
        // failed payment leaves a phantom booking in the system's bookings list.
        Vehicle v = new Vehicle(1, VehicleType.CAR, 5.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        int sizeBefore = system.getBookings().size();
        try { system.book(v, slot, s, e); } catch (InsufficientFundsException ignored) {}

        assertEquals(sizeBefore, system.getBookings().size(),
                "DEFECT: booking was added to system list before payment validation succeeded");
    }

    @Test
    void book_insufficientFunds_slotFree() {
        Vehicle v1 = new Vehicle(1, VehicleType.CAR, 5.0);   // poor
        Vehicle v2 = new Vehicle(2, VehicleType.CAR, 1000.0); // rich
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        try { system.book(v1, slot, s, e); } catch (InsufficientFundsException ignored) {}

        // Slot should still be available for v2
        assertDoesNotThrow(() -> system.book(v2, slot, s, e));
    }

    // --- completeBooking ---

    @Test
    void completeBooking_status() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, slot, s, e);

        system.completeBooking(b);

        assertEquals(BookingStatus.COMPLETED, b.getBookingStatus());
    }

    @Test
    void completeBooking_80pctToSlot() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, slot, s, e); // 20.0 paid

        system.completeBooking(b);

        assertEquals(16.0, slot.getBalance(), 0.001); // 80% of 20
    }

    @Test
    void completeBooking_retains20pct() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.book(v, slot, s, e); // system now has 20.0

        Booking b = system.getBookings().get(0);
        system.completeBooking(b);

        assertEquals(4.0, system.getBalance(), 0.001); // 20% of 20
    }

    // --- cancelBooking ---

    @Test
    void cancelBooking_status() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, slot, s, e);

        system.cancelBooking(b);

        assertEquals(BookingStatus.CANCELLED, b.getBookingStatus());
    }

    @Test
    void cancelBooking_90pctRefund() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.book(v, slot, s, e); // v now has 980, system has 20

        Booking b = system.getBookings().get(0);
        system.cancelBooking(b); // refund 18.0 to v

        assertEquals(998.0, v.getBalance(), 0.001); // 980 + 18
    }

    @Test
    void cancelBooking_retains10pct() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.book(v, slot, s, e); // system has 20.0

        Booking b = system.getBookings().get(0);
        system.cancelBooking(b);

        assertEquals(2.0, system.getBalance(), 0.001); // 10% of 20
    }

    // --- getAvailableParkingSlots ---

    @Test
    void availableSlots_compatible() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot regular = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        ParkingSlot large = new ParkingSlot("S2", ParkingSlotType.LARGE);
        ParkingSlot compact = new ParkingSlot("S3", ParkingSlotType.COMPACT); // invalid for CAR

        system.addParkingSlot(regular);
        system.addParkingSlot(large);
        system.addParkingSlot(compact);

        List<ParkingSlot> available = system.getAvailableParkingSlots(v, s, e);

        assertTrue(available.contains(regular));
        assertTrue(available.contains(large));
        assertFalse(available.contains(compact));
    }

    @Test
    void availableSlots_excludesBooked() {
        Vehicle v1 = new Vehicle(1, VehicleType.CAR, 1000.0);
        Vehicle v2 = new Vehicle(2, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);

        system.addParkingSlot(slot);
        system.book(v1, slot, s, e);

        List<ParkingSlot> available = system.getAvailableParkingSlots(v2, s, e);

        assertFalse(available.contains(slot));
    }

    @Test
    void availableSlots_excludesInactive() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.deactivate();
        system.addParkingSlot(slot);

        List<ParkingSlot> available = system.getAvailableParkingSlots(v, s, e);

        assertFalse(available.contains(slot));
    }

    @Test
    void availableSlots_cancelDefect() {
        Vehicle v1 = new Vehicle(1, VehicleType.CAR, 1000.0);
        Vehicle v2 = new Vehicle(2, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.addParkingSlot(slot);

        Booking b = system.book(v1, slot, s, e);
        // Even after cancellation, booking remains in slot.getBookings(),
        // so the slot is still marked unavailable — documenting actual behavior
        system.cancelBooking(b);

        List<ParkingSlot> available = system.getAvailableParkingSlots(v2, s, e);
        // DEFECT candidate: cancelled bookings are not removed from slot's list,
        // so the slot still appears unavailable for the same window
        assertFalse(available.contains(slot),
                "Documenting current behavior: cancelled booking still blocks the slot");
    }

    @Test
    void availableSlots_emptySystem() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        List<ParkingSlot> available = system.getAvailableParkingSlots(v, s, e);
        assertTrue(available.isEmpty());
    }

    // --- booking ID sequence ---

    @Test
    void book_idsIncreasing() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 5000.0);
        ParkingSlot s1 = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        ParkingSlot s2 = new ParkingSlot("S2", ParkingSlotType.REGULAR);

        LocalDateTime w1s = LocalDateTime.of(2026, 6, 10, 8, 0);
        LocalDateTime w1e = LocalDateTime.of(2026, 6, 10, 9, 0);
        LocalDateTime w2s = LocalDateTime.of(2026, 6, 10, 10, 0);
        LocalDateTime w2e = LocalDateTime.of(2026, 6, 10, 11, 0);

        Booking b1 = system.book(v, s1, w1s, w1e);
        Booking b2 = system.book(v, s2, w2s, w2e);

        assertTrue(b2.getBookingId() > b1.getBookingId());
    }

    // --- From reference report TC-PST-11 (FAIL): sub-hour booking computes 0 amount ---

    @Test
    void book_subHour_defect() {
        // DEFECT D-09: Duration.between(s, s+30m).toHours() == 0 (integer truncation)
        // amount = 0 * 10 * rate * multiplier = 0.0
        // wallet.transferFunds(SYSTEM_WALLET, 0.0) throws InvalidAmountException
        // Sub-hour bookings are impossible; the error message is misleading (wallet vs. duration)
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        LocalDateTime end30m = s.plusMinutes(30);

        assertThrows(InvalidAmountException.class,
                () -> system.book(v, slot, s, end30m),
                "DEFECT D-09: 30-min booking computes 0-hour duration → 0.0 amount → InvalidAmountException from transferFunds");
    }

    // --- From reference report TC-PST-18 (FAIL): completeBooking called twice at system level ---

    @Test
    void completeBooking_twice_defect() {
        // DEFECT D-05 cascade: ParkingSystem.completeBooking has no ACTIVE status guard;
        // the second call tries to transfer another 80% from the system wallet,
        // which no longer has sufficient funds after the first transfer
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, slot, s, e);     // 20.0 paid, system has 20.0

        system.completeBooking(b);                   // system sends 16.0 to slot, retains 4.0

        assertThrows(InsufficientFundsException.class,
                () -> system.completeBooking(b),
                "DEFECT D-05: second completeBooking tries to transfer 16.0 but system only has 4.0");
    }

    // --- From reference report TC-PST-19 (FAIL): cancelBooking called twice at system level ---

    @Test
    void cancelBooking_twice_defect() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, slot, s, e);     // 20.0 paid, system has 20.0

        system.cancelBooking(b);                     // system refunds 18.0 to vehicle, retains 2.0

        assertThrows(InsufficientFundsException.class,
                () -> system.cancelBooking(b),
                "DEFECT D-05: second cancelBooking tries to refund 18.0 but system only has 2.0");
    }

    // --- From reference report TC-PST-33 (FAIL): completeBooking after cancelBooking ---

    @Test
    void completeAfterCancel_defect() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, slot, s, e);     // system has 20.0

        system.cancelBooking(b);                     // refunds 18.0, system has 2.0

        // DEFECT D-05: no status guard; completing a cancelled booking tries to move 16.0
        // but system only has 2.0 — should throw at status check before any transfer
        assertThrows(InsufficientFundsException.class,
                () -> system.completeBooking(b),
                "DEFECT D-05: completing a cancelled booking causes InsufficientFundsException");
    }

    // --- From reference report TC-PST-34 (FAIL): cancelBooking after completeBooking ---

    @Test
    void cancelAfterComplete_defect() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, slot, s, e);     // system has 20.0

        system.completeBooking(b);                   // sends 16.0 to slot, system has 4.0

        // DEFECT D-05: no status guard; cancelling a completed booking tries to refund 18.0
        // but system only has 4.0 — should throw at status check before any transfer
        assertThrows(InsufficientFundsException.class,
                () -> system.cancelBooking(b),
                "DEFECT D-05: cancelling a completed booking causes InsufficientFundsException");
    }

    // --- From reference report TC-PST-20 to 25 (similar): null parameter handling ---

    @Test
    void book_nullVehicle() {
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertThrows(NullPointerException.class, () -> system.book(null, slot, s, e));
    }

    @Test
    void book_nullSlot() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        assertThrows(NullPointerException.class, () -> system.book(v, null, s, e));
    }

    @Test
    void completeBooking_null() {
        assertThrows(NullPointerException.class, () -> system.completeBooking(null));
    }

    @Test
    void cancelBooking_null() {
        assertThrows(NullPointerException.class, () -> system.cancelBooking(null));
    }
}
