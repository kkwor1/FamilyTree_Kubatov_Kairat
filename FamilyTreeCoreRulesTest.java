import java.util.function.Supplier;

/**
 * Plain-Java tests (no JUnit) for core rules:
 * - Cycle prevention when linking parent/child
 * - Max two parents per child
 * - Marriage constraints (no double-marriage, no self-marriage)
 *
 * Run:  javac *.java && java FamilyTreeCoreRulesTest
 */
public final class FamilyTreeCoreRulesTest {
    private int passed = 0;
    private int failed = 0;

    public static void main(String[] args) {
        new FamilyTreeCoreRulesTest().runAll();
    }

    private void runAll() {
        run("cyclePrevention_onAddParentChild", this::cyclePrevention_onAddParentChild);
        run("maxTwoParents_enforced", this::maxTwoParents_enforced);
        run("marriageConstraints_enforced", this::marriageConstraints_enforced);
        run("marriage_allowsOneValidPair", this::marriage_allowsOneValidPair);
        run("noSelfMarriage", this::noSelfMarriage);

        System.out.println();
        System.out.printf("RESULT: %d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------- Tests ----------

    /**
     * Build A -> B -> C (A parent of B, B parent of C).
     * Trying to add C as parent of A must be rejected (would create a cycle).
     */
    private void cyclePrevention_onAddParentChild() {
        FamilyTree t = new FamilyTree();
        String a = t.addPerson("A", Gender.MALE, 1970, null);
        String b = t.addPerson("B", Gender.FEMALE, 1995, null);
        String c = t.addPerson("C", Gender.OTHER, 2020, null);

        t.addParentChild(a, b); // A -> B
        t.addParentChild(b, c); // B -> C

        expectThrows(IllegalArgumentException.class,
                () -> t.addParentChild(c, a),
                "Expected cycle prevention when linking C as parent of A");
    }

    /**
     * Child gets two parents OK; third parent must be rejected.
     */
    private void maxTwoParents_enforced() {
        FamilyTree t = new FamilyTree();
        String p1 = t.addPerson("P1", Gender.MALE, 1970, null);
        String p2 = t.addPerson("P2", Gender.FEMALE, 1972, null);
        String p3 = t.addPerson("P3", Gender.OTHER, 1973, null);
        String child = t.addPerson("Kid", Gender.OTHER, 2010, null);

        t.addParentChild(p1, child);
        t.addParentChild(p2, child);

        expectThrows(IllegalArgumentException.class,
                () -> t.addParentChild(p3, child),
                "Expected rejection when adding a 3rd parent");
    }

    /**
     * After marrying A and B, trying to marry A to C must fail.
     */
    private void marriageConstraints_enforced() {
        FamilyTree t = new FamilyTree();
        String a = t.addPerson("A", Gender.MALE, 1980, null);
        String b = t.addPerson("B", Gender.FEMALE, 1982, null);
        String c = t.addPerson("C", Gender.FEMALE, 1985, null);

        t.marry(a, b, 2005);

        expectThrows(IllegalArgumentException.class,
                () -> t.marry(a, c, 2010),
                "Expected rejection when marrying a person already married");
    }

    /**
     * Basic sanity: a valid marriage links both sides and SHOW prints spouse ids.
     */
    private void marriage_allowsOneValidPair() {
        FamilyTree t = new FamilyTree();
        String a = t.addPerson("A", Gender.MALE, 1980, null);
        String b = t.addPerson("B", Gender.FEMALE, 1982, null);

        t.marry(a, b, 2005);

        var spouseA = t.spouseOf(a).orElseThrow();
        var spouseB = t.spouseOf(b).orElseThrow();

        assertEquals(b, spouseA.getId(), "A's spouse should be B");
        assertEquals(a, spouseB.getId(), "B's spouse should be A");
    }

    /**
     * No self-marriage allowed.
     */
    private void noSelfMarriage() {
        FamilyTree t = new FamilyTree();
        String a = t.addPerson("A", Gender.OTHER, 1990, null);

        expectThrows(IllegalArgumentException.class,
                () -> t.marry(a, a, 2010),
                "Expected rejection on self-marriage");
    }

    // ---------- Tiny assertion helpers ----------

    private void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (AssertionError ae) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + ae.getMessage());
        } catch (Throwable th) {
            failed++;
            System.out.println("[FAIL] " + name + " -> unexpected exception: " + th);
        }
    }

    private void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private void assertEquals(Object expected, Object actual, String msg) {
        if ((expected == null && actual != null) || (expected != null && !expected.equals(actual))) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private <E extends Throwable> void expectThrows(Class<E> type, Runnable block, String messageIfNotThrown) {
        try {
            block.run();
        } catch (Throwable t) {
            assertTrue(type.isInstance(t),
                    "Expected exception of type " + type.getSimpleName() + " but got " + t.getClass().getSimpleName());
            return; // success
        }
        throw new AssertionError(messageIfNotThrown);
    }
}
