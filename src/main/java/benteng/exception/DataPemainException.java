package benteng.exception;

/** Dilempar untuk kesalahan data pemain/skor, termasuk gagal terhubung ke MySQL. */
public class DataPemainException extends GameException {
    public DataPemainException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
