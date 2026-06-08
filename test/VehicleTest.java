import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VehicleTest {

    @Test
    void constructorWithWallet() {
        Wallet w = new Wallet(500.0);
        Vehicle v = new Vehicle(1, VehicleType.CAR, w);

        assertEquals(1, v.getVehicleId());
        assertEquals(VehicleType.CAR, v.getVehicleType());
        assertSame(w, v.getWallet());
        assertEquals(500.0, v.getBalance());
    }

    @Test
    void constructorWithBalance() {
        Vehicle v = new Vehicle(2, VehicleType.MOTORCYCLE, 250.0);

        assertEquals(2, v.getVehicleId());
        assertEquals(VehicleType.MOTORCYCLE, v.getVehicleType());
        assertNotNull(v.getWallet());
        assertEquals(250.0, v.getBalance());
    }

    @Test
    void getVehicleId() {
        Vehicle v = new Vehicle(99, VehicleType.BUS, 0.0);
        assertEquals(99, v.getVehicleId());
    }

    @Test
    void getVehicleType() {
        Vehicle v = new Vehicle(1, VehicleType.BICYCLE, 0.0);
        assertEquals(VehicleType.BICYCLE, v.getVehicleType());
    }

    @Test
    void getWallet() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 100.0);
        assertNotNull(v.getWallet());
    }

    @Test
    void getBalance_isCurrent() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 100.0);
        assertEquals(100.0, v.getBalance());

        v.getWallet().addFunds(50.0);
        assertEquals(150.0, v.getBalance());
    }

    @Test
    void getBalance_afterDeduct() {
        Vehicle v = new Vehicle(1, VehicleType.TRUCK, 200.0);
        v.getWallet().deductFunds(80.0);
        assertEquals(120.0, v.getBalance());
    }

    @Test
    void toString_hasIdAndType() {
        Vehicle v = new Vehicle(7, VehicleType.MICROCAR, 50.0);
        String str = v.toString();
        assertTrue(str.contains("7"));
        assertTrue(str.contains("MICROCAR"));
    }

    @Test
    void toString_hasBalance() {
        Vehicle v = new Vehicle(3, VehicleType.CAR, 300.0);
        String str = v.toString();
        assertTrue(str.contains("300.0"));
    }

    @Test
    void allVehicleTypes() {
        for (VehicleType type : VehicleType.values()) {
            Vehicle v = new Vehicle(1, type, 0.0);
            assertEquals(type, v.getVehicleType());
        }
    }

    @Test
    void zeroBalance() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        assertEquals(0.0, v.getBalance());
    }

    // --- From reference report TC-014 (FAIL): null Wallet accepted without validation ---

    @Test
    void nullWallet_defect() {
        // DEFECT: Vehicle(int, VehicleType, Wallet) has no null check;
        // null wallet is silently stored, causing NPE on any getBalance() call
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle(1, VehicleType.CAR, (Wallet) null),
                "DEFECT: Vehicle constructor should reject null wallet; currently accepts it silently");
    }

    // --- From reference report TC-015 (FAIL): null VehicleType accepted without validation ---

    @Test
    void nullVehicleType_defect() {
        Wallet w = new Wallet(100.0);
        // DEFECT: Vehicle constructor has no null check on vehicleType;
        // downstream type-based logic (isCompatible, pricing) will receive null and crash
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle(1, null, w),
                "DEFECT: Vehicle constructor should reject null vehicleType; currently accepts it silently");
    }

    // --- From reference report TC-002 (FAIL): no duplicate Vehicle ID prevention ---

    @Test
    void duplicateId_defect() {
        new Vehicle(7, VehicleType.CAR, 100.0);
        // DEFECT: Vehicle has no ID registry; a second vehicle with the same ID
        // is silently accepted — any system relying on unique IDs will produce wrong results
        assertThrows(IllegalStateException.class,
                () -> new Vehicle(7, VehicleType.BUS, 200.0),
                "DEFECT: creating a second Vehicle with the same ID should throw but does not");
    }

    // --- From reference report TC-013 (similar): negative balance — documents D-01 via Vehicle API ---

    @Test
    void negativeBalance_defect() {
        // DEFECT D-01 cascade: Wallet(double) has no non-negative guard; a Vehicle
        // created with a negative initial balance silently carries negative funds
        Vehicle v = new Vehicle(1, VehicleType.CAR, -50.0);
        assertEquals(-50.0, v.getBalance(),
                "DEFECT D-01: Vehicle created with -50.0 initial balance accepted without exception");
    }

    // --- From reference report TC-010 (similar): large balance upper boundary ---

    @Test
    void largeBalance() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 10000.0);
        assertEquals(10000.0, v.getBalance());
    }

    // --- From reference report TC-011 (similar): multiple vehicles are independent ---

    @Test
    void multipleVehicles() {
        Vehicle v1 = new Vehicle(1, VehicleType.CAR, 100.0);
        Vehicle v2 = new Vehicle(2, VehicleType.MOTORCYCLE, 200.0);
        Vehicle v3 = new Vehicle(3, VehicleType.BUS, 300.0);

        assertEquals(100.0, v1.getBalance());
        assertEquals(200.0, v2.getBalance());
        assertEquals(300.0, v3.getBalance());
        assertEquals(VehicleType.CAR, v1.getVehicleType());
        assertEquals(VehicleType.MOTORCYCLE, v2.getVehicleType());
        assertEquals(VehicleType.BUS, v3.getVehicleType());
    }
}
