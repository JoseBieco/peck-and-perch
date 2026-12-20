package dev.peckandperch.nest;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BroodingMachineTest {

    private static BroodingMachine.Event run(BroodingMachine machine, int ticks, boolean sitting, int fertile) {
        BroodingMachine.Event last = BroodingMachine.Event.NONE;
        for (int i = 0; i < ticks; i++) {
            last = machine.tick(sitting, fertile);
            if (last != BroodingMachine.Event.NONE) {
                return last;
            }
        }
        return last;
    }

    @Test
    void idleToBroodyNeedsHenAndThreeFertile() {
        BroodingMachine machine = new BroodingMachine();
        machine.tick(false, 4);
        assertEquals(BroodState.IDLE, machine.state());
        machine.tick(true, 3);
        assertEquals(BroodState.BROODY, machine.state());
    }

    @Test
    void needsThreeFertile() {
        BroodingMachine machine = new BroodingMachine();
        machine.tick(true, 2);
        assertEquals(BroodState.IDLE, machine.state());
    }

    @Test
    void hatchesAtExactly48000SittingTicks() {
        BroodingMachine machine = new BroodingMachine();
        assertEquals(BroodingMachine.Event.NONE, run(machine, BroodingMachine.HATCH_TICKS - 1, true, 3));
        assertEquals(BroodingMachine.Event.HATCH, machine.tick(true, 3));
        assertEquals(BroodState.IDLE, machine.state());
        assertEquals(0, machine.progress());
    }

    @Test
    void shortBreakStaysBroody() {
        BroodingMachine machine = new BroodingMachine();
        run(machine, 100, true, 3);
        int progress = machine.progress();
        run(machine, BroodingMachine.BREAK_GRACE_TICKS, false, 3);
        assertEquals(BroodState.BROODY, machine.state());
        assertEquals(progress, machine.progress());
    }

    @Test
    void longAbsenceCools() {
        BroodingMachine machine = new BroodingMachine();
        run(machine, 100, true, 3);
        run(machine, BroodingMachine.BREAK_GRACE_TICKS + 1, false, 3);
        assertEquals(BroodState.COOLING, machine.state());
    }

    @Test
    void coolingSpoilsAfter24000() {
        BroodingMachine machine = new BroodingMachine();
        run(machine, 100, true, 3);
        run(machine, BroodingMachine.BREAK_GRACE_TICKS + 1, false, 3);
        assertEquals(BroodingMachine.Event.SPOIL, run(machine, BroodingMachine.SPOIL_TICKS, false, 3));
        assertEquals(BroodState.IDLE, machine.state());
        assertEquals(0, machine.progress());
    }

    @Test
    void returnDuringCoolingResumesProgress() {
        BroodingMachine machine = new BroodingMachine();
        run(machine, 100, true, 3);
        run(machine, BroodingMachine.BREAK_GRACE_TICKS + 1, false, 3);
        int progress = machine.progress();
        machine.tick(true, 3);
        assertEquals(BroodState.BROODY, machine.state());
        assertEquals(progress + 1, machine.progress());
    }

    @Test
    void restoresFromSavedValues() {
        BroodingMachine machine = new BroodingMachine(BroodState.COOLING, 500, 300);
        assertEquals(BroodState.COOLING, machine.state());
        assertEquals(500, machine.progress());
        assertEquals(300, machine.absentTicks());
    }

    @Test
    void crackStageQuartersTheHatchTime() {
        assertEquals(0, BroodingMachine.crackStage(0));
        assertEquals(0, BroodingMachine.crackStage(BroodingMachine.HATCH_TICKS / 4 - 1));
        assertEquals(1, BroodingMachine.crackStage(BroodingMachine.HATCH_TICKS / 4));
        assertEquals(2, BroodingMachine.crackStage(BroodingMachine.HATCH_TICKS / 2));
        assertEquals(3, BroodingMachine.crackStage(BroodingMachine.HATCH_TICKS * 3 / 4));
        assertEquals(3, BroodingMachine.crackStage(BroodingMachine.HATCH_TICKS - 1));
    }
}
