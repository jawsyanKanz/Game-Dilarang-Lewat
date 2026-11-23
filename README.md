# Dilarang Lewat: Tower Defense Sederhana (Game)

Proyek Mandiri PBO II, Prodi D-4 TRPL Politeknik Negeri Medan, Semester Ganjil 2026/2027.

## 1. Deskripsi
Game tower defense 2D. Gelombang musuh berjalan menyusuri jalur menuju benteng. Pemain membangun, meng-upgrade,
dan menjual menara untuk menahan 10 gelombang. Ada dua tingkat kesulitan (Mudah dan Sulit), profil pemain,
papan skor di MySQL, serta simpan/lanjutkan permainan lewat berkas.

## 2. Fitur
- Tiga jenis menara (Panah, Meriam area, Es perlambat) dan tiga jenis musuh (Prajurit, Pelari, Baja).
- Upgrade menara sampai level 3, jual menara 70% harga.
- CRUD profil pemain lewat GUI (tambah, ubah nama, hapus).
- Papan skor dengan filter tingkat dan pengurutan (skor atau gelombang), ekspor ke CSV.
- Simpan dan lanjutkan permainan lewat berkas teks.
- Game loop di thread terpisah yang aman dihentikan; akses database lewat SwingWorker.

## 3. Cara Menjalankan
Prasyarat: JDK 17+, Maven (sudah termasuk di NetBeans), MySQL 8.
1. Jalankan `sql/schema.sql` di MySQL (membuat db_benteng, tabel, dan data contoh).
2. Atur koneksi bila perlu lewat variabel lingkungan `BENTENG_DB_URL`, `BENTENG_DB_USER`, `BENTENG_DB_PASS`
   (bawaan: localhost:3306, root, tanpa sandi).
3. `mvn clean package` (sekaligus menjalankan uji JUnit). Di NetBeans: klik kanan proyek, Clean and Build.
4. `java -jar target/benteng-nusantara-1.0.0.jar`

Cara bermain: buat/pilih pemain, pilih tingkat, klik Main Baru. Pilih jenis menara di panel kanan lalu klik petak
hijau. Pilih "Pilih menara" lalu klik menara untuk upgrade atau jual.

## 4. Struktur Paket
| Paket | Isi |
|---|---|
| `benteng.model` | Logika murni: GameObject, Musuh*, Menara*, GameEngine, Peta, Tingkat, Pemain, SkorGame |
| `benteng.dao` | Koneksi, PemainDAO, SkorDAO (JDBC + PreparedStatement) |
| `benteng.controller` | GameController, GameLoop, TampilanGame |
| `benteng.view` | MainFrame, PanelMenu, PanelGame (Swing/Java2D) |
| `benteng.exception` | GameException dan 4 turunannya |
| `benteng.pattern` | MenaraFactory (Factory Method) |
| `benteng.util` | BerkasGame (simpan/lanjutkan), EksporCsv |
| `src/main/resources/gambar` | Gambar PNG tampilan (lihat bagian Gambar di bawah) |

Class diagram: lihat `docs/class-diagram.md`.

## Gambar
Gambar dibaca dari `src/main/resources/gambar/` lewat `AsetGambar`. Nama berkas: `rumput`, `jalan`, `menara_panah`,
`menara_meriam`, `menara_es`, `musuh_prajurit`, `musuh_pelari`, `musuh_baja`, `ikon` (semua `.png`).
Bila sebuah gambar tidak ada, game memakai bentuk bawaan. Gambar bawaan di repositori adalah gambar sementara
buatan sendiri; ganti dengan gambarmu.

## 5. Atribusi AI
Alat: Claude (Anthropic). Setiap berkas yang dibantu AI diberi komentar `ATRIBUSI AI` tepat di atas kelasnya.
Bagian yang dibantu: rancangan awal hierarki kelas dan alur gelombang (GameObject, Musuh, Menara, GameEngine),
kerangka DAO dan penerjemahan pesan eksepsi, game loop, kode menggambar Java2D, tata letak Swing, dan daftar kasus uji.
