package com.example.demo;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(OrderAnnotation.class)
class ProductStockTest {

    private ProductStock stock;

    @BeforeAll
    static void beforeAll() {
        System.out.println("== START ProductStock TEST SUITE ==");
    }

    @BeforeEach
    void setUp() {
        stock = new ProductStock("P-123", "WH-1-A3", 50, 10, 100);
    }

    @AfterEach
    void tearDown() {
        System.out.println("--- Test finished ---");
    }

    // -------- Constructor tests --------

    @Test
    @Order(1)
    void testConstructorValid() {
        assertEquals("P-123", stock.getProductId());
        assertEquals("WH-1-A3", stock.getLocation());
        assertEquals(50, stock.getOnHand());
        assertEquals(0, stock.getReserved());
        assertEquals(10, stock.getReorderThreshold());
        assertEquals(100, stock.getMaxCapacity());
    }

    @Test
    @Order(2)
    void testConstructorProductIdNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock(null, "L1", 10, 5, 50));
    }

    @Test
    @Order(3)
    void testConstructorProductIdBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("   ", "L1", 10, 5, 50));
    }

    @Test
    @Order(4)
    void testConstructorLocationNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", null, 10, 5, 50));
    }

    @Test
    @Order(5)
    void testConstructorLocationBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", "   ", 10, 5, 50));
    }

    @Test
    @Order(6)
    void testConstructorInitialOnHandNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", "L1", -1, 5, 50));
    }

    @Test
    @Order(7)
    void testConstructorReorderThresholdNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", "L1", 10, -1, 50));
    }

    @Test
    @Order(8)
    void testConstructorMaxCapacityNonPositive() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", "L1", 10, 5, 0));
    }

    @Test
    @Order(9)
    void testConstructorInitialOnHandExceedsCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductStock("P-1", "L1", 100, 5, 50));
    }

    // -------- addStock tests --------

    @Test
    @Order(10)
    void testAddStockValid() {
        stock.addStock(20);
        assertEquals(70, stock.getOnHand());
    }

    @Test
    @Order(11)
    void testAddStockNonPositiveThrows() {
        assertThrows(IllegalArgumentException.class, () -> stock.addStock(0));
        assertThrows(IllegalArgumentException.class, () -> stock.addStock(-5));
    }

    @Test
    @Order(12)
    void testAddStockBeyondCapacityThrows() {
        assertThrows(IllegalStateException.class, () -> stock.addStock(1000));
    }

    // -------- reserve tests --------

    @Test
    @Order(13)
    void testReserveValid() {
        stock.reserve(10);
        assertEquals(10, stock.getReserved());
        assertEquals(40, stock.getAvailable());
    }

    @Test
    @Order(14)
    void testReserveNonPositiveThrows() {
        assertThrows(IllegalArgumentException.class, () -> stock.reserve(0));
        assertThrows(IllegalArgumentException.class, () -> stock.reserve(-3));
    }

    @Test
    @Order(15)
    void testReserveInsufficientAvailableThrows() {
        assertThrows(IllegalStateException.class, () -> stock.reserve(1000));
    }

    // -------- releaseReservation tests --------

    @Test
    @Order(16)
    void testReleaseReservationValid() {
        stock.reserve(20);
        stock.releaseReservation(5);
        assertEquals(15, stock.getReserved());
    }

    @Test
    @Order(17)
    void testReleaseReservationNonPositiveThrows() {
        assertThrows(IllegalArgumentException.class, () -> stock.releaseReservation(0));
    }

    @Test
    @Order(18)
    void testReleaseReservationTooMuchThrows() {
        stock.reserve(10);
        assertThrows(IllegalStateException.class, () -> stock.releaseReservation(20));
    }

    // -------- removeDamaged tests --------

    @Test
    @Order(19)
    void testRemoveDamagedValid() {
        stock.removeDamaged(5);
        assertEquals(45, stock.getOnHand());
    }

    @Test
    @Order(20)
    void testRemoveDamagedNonPositiveThrows() {
        assertThrows(IllegalArgumentException.class, () -> stock.removeDamaged(0));
        assertThrows(IllegalArgumentException.class, () -> stock.removeDamaged(-1));
    }

    @Test
    @Order(21)
    void testRemoveDamagedTooMuchThrows() {
        assertThrows(IllegalStateException.class, () -> stock.removeDamaged(1000));
    }

    // -------- shipReserved tests --------

    @Test
    @Order(22)
    void testShipReservedValid() {
        stock.reserve(10);
        stock.shipReserved(10);
        assertEquals(40, stock.getOnHand());
        assertEquals(0, stock.getReserved());
    }

    @Test
    @Order(23)
    void testShipReservedNonPositiveThrows() {
        assertThrows(IllegalArgumentException.class, () -> stock.shipReserved(0));
    }

    @Test
    @Order(24)
    void testShipReservedMoreThanReservedThrows() {
        stock.reserve(5);
        assertThrows(IllegalStateException.class, () -> stock.shipReserved(10));
    }

    // -------- reorder / thresholds / capacity --------

    @Test
    @Order(25)
    void testIsReorderNeededTrue() {
        ProductStock lowStock = new ProductStock("P-1", "L1", 5, 10, 100);
        assertTrue(lowStock.isReorderNeeded());
    }

    @Test
    @Order(26)
    void testIsReorderNeededFalse() {
        assertFalse(stock.isReorderNeeded());
    }

    @Test
    @Order(27)
    void testUpdateReorderThresholdValid() {
        stock.updateReorderThreshold(20);
        assertEquals(20, stock.getReorderThreshold());
    }

    @Test
    @Order(28)
    void testUpdateReorderThresholdNegativeThrows() {
        assertThrows(IllegalArgumentException.class, () -> stock.updateReorderThreshold(-1));
    }

    @Test
    @Order(29)
    void testUpdateReorderThresholdAboveCapacityThrows() {
        ProductStock s = new ProductStock("P", "L", 10, 5, 50);
        assertThrows(IllegalArgumentException.class, () -> s.updateReorderThreshold(100));
    }

    @Test
    @Order(30)
    void testUpdateMaxCapacityValid() {
        stock.updateMaxCapacity(200);
        assertEquals(200, stock.getMaxCapacity());
    }

    @Test
    @Order(31)
    void testUpdateMaxCapacityNonPositiveThrows() {
        assertThrows(IllegalArgumentException.class, () -> stock.updateMaxCapacity(0));
        assertThrows(IllegalArgumentException.class, () -> stock.updateMaxCapacity(-10));
    }

    @Test
    @Order(32)
    void testUpdateMaxCapacityLessThanOnHandThrows() {
        assertThrows(IllegalStateException.class, () -> stock.updateMaxCapacity(10));
    }

    // -------- changeLocation + getters --------

    @Test
    @Order(33)
    void testChangeLocationValid() {
        stock.changeLocation("NEW-LOC");
        assertEquals("NEW-LOC", stock.getLocation());
    }

    @Test
    @Order(34)
    void testChangeLocationInvalidBlank() {
        assertThrows(IllegalArgumentException.class, () -> stock.changeLocation("   "));
    }

    @Test
    @Order(35)
    void testGetters() {
        assertEquals("P-123", stock.getProductId());
        assertEquals("WH-1-A3", stock.getLocation());
        assertEquals(50, stock.getOnHand());
        assertEquals(0, stock.getReserved());
        assertEquals(10, stock.getReorderThreshold());
        assertEquals(100, stock.getMaxCapacity());
        assertEquals(50, stock.getAvailable());
    }

    // -------- toString() tests --------

    @Test
    @Order(36)
    void testToStringBasic() {
        ProductStock s = new ProductStock("P1", "A1", 5, 2, 50);
        String result = s.toString();
        assertTrue(result.contains("P1"));
        assertTrue(result.contains("A1"));
    }

    @Test
    @Order(37)
    void testToStringZeroValues() {
        ProductStock s = new ProductStock("X0", "L0", 0, 0, 10);
        String result = s.toString();
        assertTrue(result.contains("X0"));
        assertTrue(result.contains("0"));
    }
}
