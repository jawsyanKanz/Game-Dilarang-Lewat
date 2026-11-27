package benteng.model;

/** Satu baris papan skor (relasi: satu Pemain memiliki banyak SkorGame). */
public record SkorGame(String namaPemain, int skor, String tingkat, int gelombang, String waktu) { }
