import java.util.concurrent.atomic.AtomicInteger;

/** Simple, deterministic ID generator (utility singleton). */
final class IdGenerator {
    private static final IdGenerator INSTANCE = new IdGenerator();
    private final AtomicInteger seq = new AtomicInteger(1);
    private IdGenerator() {}
    static IdGenerator getInstance() { return INSTANCE; }
    String nextId() { return "P" + String.format("%03d", seq.getAndIncrement()); }
}
