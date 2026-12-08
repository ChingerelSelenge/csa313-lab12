
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private static final String[] EVENTS = {
            "insertCoin",
            "ejectCoin",
            "turnCrank",
            "refill(2)"
    };

    private static final int[] INITIAL_GUMBALLS = {0, 1, 3};
    private static final int MAX_DEPTH = 5;

    @Test
    void exploreAllEventSequencesAndCheckInvariants() {

        ExplorationResult result = new ExplorationResult();

        // 0-5 урттай бүх дарааллыг шалгана.
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {

            for (int initialGumballs : INITIAL_GUMBALLS) {

                explore(
                        initialGumballs,
                        depth,
                        new ArrayList<>(),
                        result
                );
            }
        }

        System.out.println("\n========== MODEL CHECKER RESULTS ==========");
        System.out.println("Total executions: " + result.totalExecutions);
        System.out.println("Violating sequences: " + result.violatingSequences);

        if (result.firstCounterexample != null) {
            System.out.println("\nShortest counterexample:");
            System.out.println(result.firstCounterexample);
        } else {
            System.out.println("No counterexample found.");
        }

        System.out.println("============================================");

        // Алдаа илэрвэл тест зориудаар амжилтгүй болно.
        assertEquals(
                0,
                result.violatingSequences,
                "Invariant violation detected by model checker!"
        );
    }

    private void explore(
            int initialGumballs,
            int targetDepth,
            List<String> sequence,
            ExplorationResult result
    ) {

        if (sequence.size() == targetDepth) {

            checkSequence(initialGumballs, sequence, result);
            return;
        }

        for (String event : EVENTS) {

            sequence.add(event);

            explore(
                    initialGumballs,
                    targetDepth,
                    sequence,
                    result
            );

            sequence.remove(sequence.size() - 1);
        }
    }

    private void checkSequence(
            int initialGumballs,
            List<String> sequence,
            ExplorationResult result
    ) {

        GumballMachine machine =
                new GumballMachine(initialGumballs);

        // Үйлдлүүдийг дарааллаар нь гүйцэтгэнэ.
        for (String event : sequence) {

            switch (event) {
                case "insertCoin" ->
                        machine.insertCoin();

                case "ejectCoin" ->
                        machine.ejectCoin();

                case "turnCrank" ->
                        machine.turnCrank();

                case "refill(2)" ->
                        machine.refill(2);

                default ->
                        throw new IllegalArgumentException(
                                "Unknown event: " + event
                        );
            }
        }

        result.totalExecutions++;

        List<String> violations = new ArrayList<>();

        // I1: Бохины тоо сөрөг байж болохгүй.
        if (machine.getGumballs() < 0) {
            violations.add("I1: gumballs >= 0");
        }

        // I2: SOLD_OUT төлөв бохины тоотой нийцсэн байх.
        boolean soldOut =
                machine.getState() == GumballMachine.State.SOLD_OUT;

        boolean noGumballs =
                machine.getGumballs() == 0;

        if (soldOut != noGumballs) {
            violations.add(
                    "I2: (state == SOLD_OUT) == (gumballs == 0)"
            );
        }

        // I3: Зоос байгаа эсэх READY төлөвтэй нийцсэн байх.
        boolean ready =
                machine.getState() == GumballMachine.State.READY;

        if (machine.hasCoin() != ready) {
            violations.add(
                    "I3: hasCoin == (state == READY)"
            );
        }

        // Нэг дараалалд нэг буюу хэд хэдэн зөрчил байж болно.
        if (!violations.isEmpty()) {

            result.violatingSequences++;

            // Гүний дараалал өсөх дарааллаар шалгаж байгаа тул
            // эхний олдсон зөрчил хамгийн богино байна.
            if (result.firstCounterexample == null) {

                String events = sequence.isEmpty()
                        ? "(хоосон дараалал)"
                        : String.join(" -> ", sequence);

                result.firstCounterexample =
                        "Initial gumballs: " + initialGumballs
                        + "\nEvent sequence: " + events
                        + "\nFinal state: " + machine.getState()
                        + "\nRemaining gumballs: " + machine.getGumballs()
                        + "\nHas coin: " + machine.hasCoin()
                        + "\nViolated invariants: "
                        + String.join(", ", violations);
            }
        }
    }

    private static class ExplorationResult {

        int totalExecutions = 0;
        int violatingSequences = 0;
        String firstCounterexample = null;
    }
}
