import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ParkingSlotTest {

    LocalDateTime s;
    LocalDateTime e;

    @BeforeEach
    public void setUp() {
        s = LocalDateTime.of(2026, 6, 10, 10, 0);
        e = LocalDateTime.of(2026, 6, 10, 12, 0);
    }

    @Test
    void constructor_slotIsActiveByDefault() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertTrue(slot.isActive());
    }

    @Test
    void constructor_walletStartsAtZero() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertEquals(0.0, slot.getBalance());
    }

    @Test
    void constructor_bookingListIsEmpty() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertNotNull(slot.getBookings());
        assertTrue(slot.getBookings().isEmpty());
    }

    @Test
    void constructor_setsSlotIdAndType() {
        ParkingSlot slot = new ParkingSlot("Z9", ParkingSlotType.LARGE);
        assertEquals("Z9", slot.getSlotId());
        assertEquals(ParkingSlotType.LARGE, slot.getSlotType());
    }

    @Test
    void deactivate_setsActiveFalse() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        slot.deactivate();
        assertFalse(slot.isActive());
    }

    @Test
    void activate_setsActiveTrue() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        slot.deactivate();
        slot.activate();
        assertTrue(slot.isActive());
    }

    @Test
    void isCompatible_inactiveSlot() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        slot.deactivate();
        assertFalse(slot.isCompatible(VehicleType.CAR, s, e));
        assertFalse(slot.isCompatible(VehicleType.MOTORCYCLE, s, e));
        assertFalse(slot.isCompatible(VehicleType.BICYCLE, s, e));
    }

    @Test
    void isCompatible_motorcycle_compact() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.COMPACT);
        assertTrue(slot.isCompatible(VehicleType.MOTORCYCLE, s, e));
    }

    @Test
    void isCompatible_motorcycle_regular() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertTrue(slot.isCompatible(VehicleType.MOTORCYCLE, s, e));
    }

    @Test
    void isCompatible_motorcycle_large() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.LARGE);
        assertTrue(slot.isCompatible(VehicleType.MOTORCYCLE, s, e));
    }

    @Test
    void isCompatible_motorcycle_handicapped() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.HANDICAPPED);
        assertFalse(slot.isCompatible(VehicleType.MOTORCYCLE, s, e));
    }

    @Test
    void isCompatible_car_regular() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertTrue(slot.isCompatible(VehicleType.CAR, s, e));
    }

    @Test
    void isCompatible_car_large() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.LARGE);
        assertTrue(slot.isCompatible(VehicleType.CAR, s, e));
    }

    @Test
    void isCompatible_car_compact() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.COMPACT);
        assertFalse(slot.isCompatible(VehicleType.CAR, s, e));
    }

    @Test
    void isCompatible_car_handicapped() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.HANDICAPPED);
        assertFalse(slot.isCompatible(VehicleType.CAR, s, e));
    }

    @Test
    void isCompatible_bus_large() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.LARGE);
        assertTrue(slot.isCompatible(VehicleType.BUS, s, e));
    }

    @Test
    void isCompatible_bus_regular() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertFalse(slot.isCompatible(VehicleType.BUS, s, e));
    }

    @Test
    void isCompatible_bus_compact() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.COMPACT);
        assertFalse(slot.isCompatible(VehicleType.BUS, s, e));
    }

    @Test
    void isCompatible_bus_handicapped() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.HANDICAPPED);
        assertFalse(slot.isCompatible(VehicleType.BUS, s, e));
    }

    @Test
    void isCompatible_bicycle_compact() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.COMPACT);
        assertTrue(slot.isCompatible(VehicleType.BICYCLE, s, e));
    }

    @Test
    void isCompatible_bicycle_regular() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertTrue(slot.isCompatible(VehicleType.BICYCLE, s, e));
    }

    @Test
    void isCompatible_bicycle_large() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.LARGE);
        assertTrue(slot.isCompatible(VehicleType.BICYCLE, s, e));
    }

    @Test
    void isCompatible_bicycle_handicapped() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.HANDICAPPED);
        assertTrue(slot.isCompatible(VehicleType.BICYCLE, s, e));
    }

    @Test
    void isCompatible_microcar_compact() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.COMPACT);
        assertTrue(slot.isCompatible(VehicleType.MICROCAR, s, e));
    }

    @Test
    void isCompatible_microcar_regular() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertTrue(slot.isCompatible(VehicleType.MICROCAR, s, e));
    }

    @Test
    void isCompatible_microcar_large() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.LARGE);
        assertFalse(slot.isCompatible(VehicleType.MICROCAR, s, e));
    }

    @Test
    void isCompatible_microcar_handicapped() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.HANDICAPPED);
        assertFalse(slot.isCompatible(VehicleType.MICROCAR, s, e));
    }

    @Test
    void isCompatible_truck_allSlots() {
        for (ParkingSlotType type : ParkingSlotType.values()) {
            ParkingSlot slot = new ParkingSlot("T1", type);
            assertFalse(slot.isCompatible(VehicleType.TRUCK, s, e),
                    "DEFECT: TRUCK has a price rate but no compatible slot for " + type);
        }
    }

    @Test
    void isAvailable_noBookings() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertTrue(slot.isAvailable(s, e));
    }

    @Test
    void isAvailable_beforeWindow() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        LocalDateTime bs = LocalDateTime.of(2026, 6, 10, 7, 0);
        LocalDateTime be = LocalDateTime.of(2026, 6, 10, 9, 0);
        slot.getBookings().add(new Booking(1, v, slot, bs, be, 0.0));
        assertTrue(slot.isAvailable(s, e));
    }

    @Test
    void isAvailable_afterWindow() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        LocalDateTime bs = LocalDateTime.of(2026, 6, 10, 13, 0);
        LocalDateTime be = LocalDateTime.of(2026, 6, 10, 15, 0);
        slot.getBookings().add(new Booking(1, v, slot, bs, be, 0.0));
        assertTrue(slot.isAvailable(s, e));
    }

    @Test
    void isAvailable_adjacentBefore() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        LocalDateTime bs = LocalDateTime.of(2026, 6, 10, 8, 0);
        LocalDateTime be = LocalDateTime.of(2026, 6, 10, 10, 0); // be == s
        slot.getBookings().add(new Booking(1, v, slot, bs, be, 0.0));
        assertTrue(slot.isAvailable(s, e));
    }

    @Test
    void isAvailable_adjacentAfter() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        LocalDateTime bs = LocalDateTime.of(2026, 6, 10, 12, 0); // bs == e
        LocalDateTime be = LocalDateTime.of(2026, 6, 10, 14, 0);
        slot.getBookings().add(new Booking(1, v, slot, bs, be, 0.0));
        assertTrue(slot.isAvailable(s, e));
    }

    @Test
    void isAvailable_exactlySameWindow() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        slot.getBookings().add(new Booking(1, v, slot, s, e, 0.0));
        assertFalse(slot.isAvailable(s, e));
    }

    @Test
    void isAvailable_overlapStart() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        LocalDateTime bs = LocalDateTime.of(2026, 6, 10, 9, 0);
        LocalDateTime be = LocalDateTime.of(2026, 6, 10, 11, 0);
        slot.getBookings().add(new Booking(1, v, slot, bs, be, 0.0));
        assertFalse(slot.isAvailable(s, e));
    }

    @Test
    void isAvailable_overlapEnd() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        LocalDateTime bs = LocalDateTime.of(2026, 6, 10, 11, 0);
        LocalDateTime be = LocalDateTime.of(2026, 6, 10, 13, 0);
        slot.getBookings().add(new Booking(1, v, slot, bs, be, 0.0));
        assertFalse(slot.isAvailable(s, e));
    }

    @Test
    void isAvailable_enclosed() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        LocalDateTime bs = LocalDateTime.of(2026, 6, 10, 9, 0);
        LocalDateTime be = LocalDateTime.of(2026, 6, 10, 13, 0);
        slot.getBookings().add(new Booking(1, v, slot, bs, be, 0.0));
        assertFalse(slot.isAvailable(s, e));
    }

    @Test
    void isCompatible_slotBooked() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        slot.getBookings().add(new Booking(1, v, slot, s, e, 0.0));

        assertFalse(slot.isCompatible(VehicleType.CAR, s, e));
    }

    @Test
    void getSlotId() {
        ParkingSlot slot = new ParkingSlot("Z9", ParkingSlotType.LARGE);
        assertEquals("Z9", slot.getSlotId());
    }

    @Test
    void getSlotType() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.HANDICAPPED);
        assertEquals(ParkingSlotType.HANDICAPPED, slot.getSlotType());
    }

    @Test
    void getWallet() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        assertNotNull(slot.getWallet());
    }

    @Test
    void getBalance() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        slot.getWallet().addFunds(100.0);
        assertEquals(100.0, slot.getBalance());
    }

    @Test
    void duplicateSlotId_defect() {
        new ParkingSlot("SLOT-1", ParkingSlotType.REGULAR);
        assertThrows(IllegalStateException.class,
                () -> new ParkingSlot("SLOT-1", ParkingSlotType.LARGE),
                "DEFECT: creating a second ParkingSlot with the same ID should throw but does not");
    }

    @Test
    void pastDate_defect() {
        ParkingSlot slot = new ParkingSlot("A1", ParkingSlotType.REGULAR);
        LocalDateTime pastStart = LocalDateTime.of(2020, 1, 1, 10, 0);
        LocalDateTime pastEnd = LocalDateTime.of(2020, 1, 1, 12, 0);
        assertTrue(slot.isCompatible(VehicleType.CAR, pastStart, pastEnd),
                "DEFECT: past-date bookings are accepted without temporal validation");
    }
}
