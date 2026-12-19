# Sistem Informasi Bengkel Servis Motor

Proyek UAS Praktek Pemrograman Berorientasi Objek (SOB213) — varian **NIM digit akhir 9: Bengkel servis motor**.
Java 17+, Maven, MySQL 8 (JDBC tanpa ORM), GUI Java Swing, laporan JasperReports.

## Cara menjalankan

1. **Siapkan database.** Jalankan `database/bengkel_motor.sql` di MySQL (Workbench / phpMyAdmin / CLI):
   `mysql -u root -p < database/bengkel_motor.sql`
   Script membuat database `db_bengkel_motor`, 5 tabel, dan data contoh.
2. **Atur koneksi** di `src/main/resources/db.properties` (`db.url`, `db.user`, `db.password`).
3. **Buka folder proyek di VS Code** (Extension Pack for Java terpasang). Biarkan Maven mengunduh dependensi.
4. **Jalankan** `src/main/java/bengkel/Main.java` dengan tombol *Run*, atau lewat terminal:
   `mvn compile exec:java`
5. Login: **admin / admin123** (atau kasir1 / kasir123).

Contoh polymorphism di konsol (tanpa database): `mvn compile exec:java -Dexec.args="--demo"`.

## Tampilan (tema modern)

Tampilan memakai **Swing murni** tanpa dependensi tambahan: `view/Tema.java` memasang palet warna, font, tombol datar membulat,
kolom isian dengan bingkai fokus, combo box, spinner, scrollbar tipis, dan ikon dialog; `view/Ui.java` berisi komponen bantu
(kartu, header halaman, tabel dengan lencana status, penyusun form). Logika (model, DAO, service) tidak diubah.
Tangkapan layar ada di `docs/tampilan/`.

## Studi kasus dan aturan bisnis

| Class | Aturan (diimplementasikan lewat overriding) |
|---|---|
| `Reguler` extends `Pelanggan` | diskon 0%, maksimal 5 jenis item per servis |
| `Member` extends `Pelanggan` | diskon 10%, maksimal 10 jenis item per servis, wajib no member |
| `Jasa` extends `ItemServis` | biaya = tarif x jumlah, tidak memakai stok |
| `Sparepart` extends `ItemServis` | biaya = (harga + ongkos pasang Rp2.000) x jumlah, mengurangi stok |

Alur: petugas login, mengelola Pelanggan dan Item Servis, membuat transaksi **Servis** berisi beberapa item
(menolak bila stok kurang atau jumlah item melebihi batas pelanggan), lalu **Selesaikan** (hitung total dan diskon)
atau **Batalkan** (stok sparepart dikembalikan), dan mencetak bukti serta rekap periode.

## Struktur package

```
bengkel
├── Main.java                 T1  titik masuk (GUI; --demo untuk konsol)
├── model/                    F1-F4  Pelanggan*, Reguler, Member, ItemServis*, Jasa, Sparepart,
│                                    Petugas, Servis, DetailServis, factory   (* = abstract)
├── dao/                      F5, D3  Dao<T>, PelangganDao, ItemServisDao, PetugasDao, ServisDao, LaporanDao
├── service/                  D4  ServisService (transaksi commit/rollback), LaporanService, BisnisException
├── view/                     D2  LoginForm, MenuUtama, FormPelanggan, FormItemServis, FormServis, FormLaporan,
│                                    Tema (look and feel modern), Ui (komponen bantu tampilan)
└── util/                     Koneksi (db.properties), Format, Hash, LaporanUtil
resources/ db.properties, laporan/BuktiServis.jrxml (L1), laporan/RekapServis.jrxml (L2)
database/bengkel_motor.sql    DDL 5 tabel + data contoh
docs/RANCANGAN.md             Class diagram, ERD, pemetaan class-tabel, daftar 10 kasus uji
```

## Pemetaan kebutuhan UAS

| Kode | Bukti di proyek |
|---|---|
| T1 | `Main`, `pom.xml`, README ini |
| F1 | Constructor kosong dan berparameter di semua model; overloading `cari(String)` dan `cari(String, String jenis)` pada DAO; `Member(String, String, String)` |
| F2 | Semua atribut `private`; setter melempar `IllegalArgumentException` (nama kosong, stok negatif, harga <= 0, plat tidak valid) |
| F3 | Hierarki aktor `Pelanggan` -> `Reguler`/`Member` dan objek `ItemServis` -> `Jasa`/`Sparepart`, memakai `abstract`, `extends`, `super(...)` |
| F4 | `@Override` pada diskon, batas item, biaya; `Servis.getSubtotal()` melakukan loop `DetailServis` tanpa `instanceof` |
| F5 | Package model, dao, service, view, util; form tidak berisi SQL; `Dao<T>` diimplementasikan `PelangganDao` dan `ItemServisDao` |
| D1 | `docs/RANCANGAN.md` (Class Diagram, ERD, pemetaan class-tabel) |
| D2 | Form login, menu, pelanggan, item servis, transaksi; `Koneksi` membaca `db.properties`; pesan jelas bila MySQL mati |
| D3 | CRUD Pelanggan dan Item Servis, `PreparedStatement`, validasi, cek duplikat kode/no member, pencarian |
| D4 | `ServisService`: `setAutoCommit(false)`, `commit`, `rollback`; stok berkurang saat servis dibuat dan kembali saat dibatalkan |
| L1 | `BuktiServis.jrxml`: bukti per nomor servis (preview, cetak, ekspor PDF) dari form Transaksi Servis |
| L2 | `RekapServis.jrxml`: JOIN 3 tabel + `COUNT`/`SUM`/`GROUP BY`, filter tanggal, dari form Laporan |
| Q1 | `try-with-resources` di seluruh DAO/service; `SQLException` dan input salah ditampilkan ramah |
| Q2, Q3 | Daftar kasus uji ada di `docs/RANCANGAN.md`; catatan refactoring ditulis sendiri di template |

## Catatan

- Aturan bisnis (diskon, batas item, ongkos pasang) memakai angka yang disesuaikan secara wajar untuk varian bengkel.
- Untuk bank tugas Bagian A: subclass baru (A3) cukup `extends ItemServis` dan override `hitungBiaya`/`isMemakaiStok`,
  total servis tidak perlu diubah.
- Jangan lupa commit Git setiap hari (`hari-1` ... `hari-5`) sesuai ketentuan dosen.
