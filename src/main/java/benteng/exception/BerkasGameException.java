package benteng.exception;

/** Dilempar saat berkas simpan permainan atau berkas ekspor gagal dibaca/ditulis. */
public class BerkasGameException extends GameException {
    public BerkasGameException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
