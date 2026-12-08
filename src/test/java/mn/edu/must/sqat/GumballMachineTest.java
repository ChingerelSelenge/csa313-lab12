
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GumballMachineTest {

    // 1. IDLE + insertCoin -> READY
    @Test
    void idleInsertCoinMovesToReady() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
    }

    // 2. IDLE + ejectCoin -> IDLE (ignored)
    @Test
    void idleEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
    }

    // 3. IDLE + turnCrank -> IDLE (ignored)
    @Test
    void idleTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.turnCrank());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    // 4. IDLE + refill(n>0) -> IDLE
    @Test
    void idleRefillKeepsIdle() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.refill(2));
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(5, machine.getGumballs());
    }

    // 5. READY + insertCoin -> READY (ignored)
    @Test
    void readyInsertCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        assertFalse(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
    }

    // 6. READY + ejectCoin -> IDLE
    @Test
    void readyEjectCoinMovesToIdle() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        assertTrue(machine.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
    }

    // 7. READY + turnCrank [gumballs > 1] -> IDLE
    @Test
    void readyTurnCrankWithMultipleGumballsMovesToIdle() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        assertTrue(machine.turnCrank());
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    // 8. READY + turnCrank [gumballs == 1] -> SOLD_OUT
    @Test
    void readyTurnCrankWithLastGumballMovesToSoldOut() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();

        assertTrue(machine.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    // 9. READY + refill(n>0) -> READY
    @Test
    void readyRefillKeepsReady() {
        GumballMachine machine = new GumballMachine(3);
        machine.insertCoin();

        assertTrue(machine.refill(2));
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(5, machine.getGumballs());
    }

    // 10. SOLD_OUT + insertCoin -> SOLD_OUT (ignored)
    @Test
    void soldOutInsertCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.insertCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
    }

    // 11. SOLD_OUT + ejectCoin -> SOLD_OUT (ignored)
    @Test
    void soldOutEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
    }

    // 12. SOLD_OUT + turnCrank -> SOLD_OUT (ignored)
    @Test
    void soldOutTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    // 13. SOLD_OUT + refill(n>0) -> IDLE
    @Test
    void soldOutRefillMovesToIdle() {
        GumballMachine machine = new GumballMachine(0);

        assertTrue(machine.refill(2));
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
    }

    // Additional: refill(n <= 0) is rejected
    @Test
    void refillWithNonPositiveAmountIsRejected() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.refill(0));
        assertFalse(machine.refill(-1));
        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
    }

    // D1: Regression test for the last-gumball coin-state bug
    @Test
    void dispensingLastGumballShouldClearCoinState() {
        GumballMachine machine = new GumballMachine(1);

        // Хэрэглэгч зоос хийнэ.
        assertTrue(machine.insertCoin());
        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());

        // Сүүлчийн бохийг гаргана.
        assertTrue(machine.turnCrank());

        // Машин SOLD_OUT төлөвт шилжиж, зоосны төлөв цэвэрлэгдсэн байх ёстой.
        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertFalse(machine.hasCoin());
    }
}
