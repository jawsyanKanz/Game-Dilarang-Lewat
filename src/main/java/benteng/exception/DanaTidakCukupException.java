package benteng.exception;

/** Dilempar saat uang pemain kurang untuk membeli atau meng-upgrade menara. */
public class DanaTidakCukupException extends GameException {
    public DanaTidakCukupException(int butuh, int punya) {
        super("Uang tidak cukup. Dibutuhkan " + butuh + ", uang kamu " + punya + ".");
    }
}
