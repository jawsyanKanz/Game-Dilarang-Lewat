package benteng.exception;


public class GameException extends Exception {
    public GameException(String pesan) {
        super(pesan);
    }

    public GameException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
