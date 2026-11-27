package benteng.exception;

/** Dilempar saat menara diletakkan di petak yang tidak boleh (jalur, luar peta, atau sudah terisi). */
public class PetakTidakValidException extends GameException {
    public PetakTidakValidException(String alasan) {
        super(alasan);
    }
}
