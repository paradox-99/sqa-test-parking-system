import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class BookingTest {

    Vehicle vehicle;
    ParkingSlot slot;
    LocalDateTime start;
    LocalDateTime end;

    @BeforeEach
    public void setUp() {
        vehicle = new Vehicle(1, VehicleType.CAR, 1000.0);
        slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        start = LocalDateTime.of(2026, 6, 10, 10, 0);
        end = LocalDateTime.of(2026, 6, 10, 12, 0);
    }

    // --- Constructor ---

    @Test
    void constructor_initialStatusIsActive() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        assertEquals(BookingStatus.ACTIVE, b.getBookingStatus());
    }

    @Test
    void constructor_setsAllFieldsCorrectly() {
        Booking b = new Booking(5, vehicle, slot, start, end, 35.5);

        assertEquals(5, b.getBookingId());
        assertSame(vehicle, b.getVehicle());
        assertSame(slot, b.getParkingSlot());
        assertEquals(start, b.getStartTime());
        assertEquals(end, b.getEndTime());
        assertEquals(35.5, b.getAmount());
    }

    @Test
    void getBookingId() {
        Booking b = new Booking(42, vehicle, slot, start, end, 10.0);
        assertEquals(42, b.getBookingId());
    }

    @Test
    void getVehicle() {
        Booking b = new Booking(1, vehicle, slot, start, end, 10.0);
        assertSame(vehicle, b.getVehicle());
    }

    @Test
    void getParkingSlot() {
        Booking b = new Booking(1, vehicle, slot, start, end, 10.0);
        assertSame(slot, b.getParkingSlot());
    }

    @Test
    void getStartTime() {
        Booking b = new Booking(1, vehicle, slot, start, end, 10.0);
        assertEquals(start, b.getStartTime());
    }

    @Test
    void getEndTime() {
        Booking b = new Booking(1, vehicle, slot, start, end, 10.0);
        assertEquals(end, b.getEndTime());
    }

    @Test
    void getAmount() {
        Booking b = new Booking(1, vehicle, slot, start, end, 99.9);
        assertEquals(99.9, b.getAmount());
    }

    @Test
    void completeBooking_status() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.completeBooking();
        assertEquals(BookingStatus.COMPLETED, b.getBookingStatus());
    }

    @Test
    void completeBooking_idempotent() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.completeBooking();
        b.completeBooking();
        assertEquals(BookingStatus.COMPLETED, b.getBookingStatus());
    }

    @Test
    void cancelBooking_status() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.cancelBooking();
        assertEquals(BookingStatus.CANCELLED, b.getBookingStatus());
    }

    @Test
    void zeroAmount_defect() {
        Booking b = assertDoesNotThrow( () -> new Booking(1, vehicle, slot, start, end, 0.0), "DEFECT: Booking constructor accepted zero amount without exception");
        assertEquals(0.0, b.getAmount());
    }

    @Test
    void cancelBooking_idempotent() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.cancelBooking();
        b.cancelBooking();
        assertEquals(BookingStatus.CANCELLED, b.getBookingStatus());
    }

    @Test
    void completeAfterCancel_defect() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.cancelBooking();
        assertEquals(BookingStatus.CANCELLED, b.getBookingStatus());

        b.completeBooking();
        assertEquals(BookingStatus.COMPLETED, b.getBookingStatus(),
                "DEFECT: completed a cancelled booking without error");
    }

    @Test
    void cancelAfterComplete_defect() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.completeBooking();
        assertEquals(BookingStatus.COMPLETED, b.getBookingStatus());

        b.cancelBooking();
        assertEquals(BookingStatus.CANCELLED, b.getBookingStatus(),
                "DEFECT: cancelled a completed booking without error");
    }

    @Test
    void nullVehicle_defect() {
        Booking b = assertDoesNotThrow( () -> new Booking(1, null, slot, start, end, 10.0), "DEFECT: Booking constructor accepted null vehicle without exception");
        assertNull(b.getVehicle(), "null vehicle stored in booking");
    }

    @Test
    void toString_hasIdAndAmount() {
        Booking b = new Booking(3, vehicle, slot, start, end, 25.0);
        String str = b.toString();
        assertTrue(str.contains("3"));
        assertTrue(str.contains("25.0"));
    }

    @Test
    void toString_containsStatusActive() {
        Booking b = new Booking(1, vehicle, slot, start, end, 10.0);
        assertTrue(b.toString().contains("ACTIVE"));
    }

    @Test
    void toString_afterComplete() {
        Booking b = new Booking(1, vehicle, slot, start, end, 10.0);
        b.completeBooking();
        assertTrue(b.toString().contains("COMPLETED"));
    }

    @Test
    void endBeforeStart_defect() {
        LocalDateTime start = LocalDateTime.of(2026, 6, 10, 14, 0);
        LocalDateTime end = LocalDateTime.of(2026, 6, 10, 10, 0);
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, vehicle, slot, start, end, 10.0),
                "DEFECT: Booking should reject endTime < startTime; but accepts it without error");
    }

    @Test
    void nullSlot_defect() {
        Booking b = assertDoesNotThrow( () -> new Booking(1, vehicle, null, start, end, 10.0),
                "DEFECT: Booking constructor accepted null parking slot without exception");
        assertNull(b.getParkingSlot(), "null slot stored in booking");
    }

    @Test
    void negativeAmount_defect() {
        Booking b = assertDoesNotThrow( () -> new Booking(1, vehicle, slot, start, end, -50.0), "DEFECT: Booking constructor accepted negative amount without exception");
        assertEquals(-50.0, b.getAmount());
    }
}
