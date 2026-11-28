package benteng.controller;

import benteng.model.GameEngine;


/** Game loop pada thread latar belakang. Aman dihentikan lewat hentikan(). */
public class GameLoop implements Runnable {
    private final GameEngine engine;
    private final Runnable setelahTick;
    private final Runnable saatSelesai;
    private volatile boolean berjalan;
    private volatile boolean jeda;
    private Thread thread;

    public GameLoop(GameEngine engine, Runnable setelahTick, Runnable saatSelesai) {
        this.engine = engine;
        this.setelahTick = setelahTick;
        this.saatSelesai = saatSelesai;
    }

    public void mulai() {
        if (berjalan) {
            return;
        }
        berjalan = true;
        thread = new Thread(this, "game-loop");
        thread.start();
    }

    /** Menghentikan loop dan menunggu thread berakhir (maksimal setengah detik). */
    public void hentikan() {
        berjalan = false;
        if (thread != null) {
            thread.interrupt();
            try {
                thread.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void setJeda(boolean jeda) {
        this.jeda = jeda;
    }

    @Override
    public void run() {
        long terakhir = System.nanoTime();
        while (berjalan) {
            long sekarang = System.nanoTime();
            double dt = (sekarang - terakhir) / 1_000_000_000.0;
            terakhir = sekarang;
            boolean selesai;
            synchronized (engine) {
                if (!jeda) {
                    engine.update(Math.min(dt, 0.05));
                }
                selesai = engine.isSelesai();
            }
            setelahTick.run();
            if (selesai) {
                berjalan = false;
                saatSelesai.run();
                break;
            }
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
