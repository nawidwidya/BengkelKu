# Rancangan — Bengkel Servis Motor

## Class Diagram

```mermaid
classDiagram
    class Pelanggan {
        <<abstract>>
        -int id
        -String nama
        -String noHp
        +getJenis()* String
        +getDiskonPersen()* int
        +getMaksItem()* int
    }
    class Reguler
    class Member { -String noMember }
    Pelanggan <|-- Reguler
    Pelanggan <|-- Member

    class ItemServis {
        <<abstract>>
        -int id
        -String kode
        -String nama
        -long harga
        -int stok
        +hitungBiaya(int jumlah)* long
        +isMemakaiStok()* boolean
    }
    class Jasa
    class Sparepart
    ItemServis <|-- Jasa
    ItemServis <|-- Sparepart

    class Petugas
    class Servis {
        -String no
        -LocalDate tanggal
        -String noPolisi
        -Status status
        +getSubtotal() long
        +getDiskon() long
        +getTotalBayar() long
    }
    class DetailServis {
        -int jumlah
        +getSubtotal() long
    }
    Servis o-- Pelanggan : aggregation
    Servis --> Petugas : association
    Servis *-- "1..*" DetailServis : composition
    DetailServis --> ItemServis

    class Dao~T~ {
        <<interface>>
        +simpan(T)
        +ubah(T)
        +hapus(T)
        +cariSemua() List~T~
    }
    Dao <|.. PelangganDao
    Dao <|.. ItemServisDao
    ServisService --> ServisDao
    ServisService --> ItemServisDao
```

## ERD (5 tabel)

```mermaid
erDiagram
    petugas ||--o{ servis : mencatat
    pelanggan ||--o{ servis : memiliki
    servis ||--|{ detail_servis : berisi
    item_servis ||--o{ detail_servis : dipakai
    petugas { int id_petugas PK
              varchar username UK
              char password
              varchar nama }
    pelanggan { int id_pelanggan PK
                varchar nama
                varchar no_hp
                enum jenis
                varchar no_member UK }
    item_servis { int id_item PK
                  varchar kode UK
                  varchar nama
                  bigint harga
                  int stok
                  enum jenis }
    servis { varchar no_servis PK
             date tanggal
             int id_pelanggan FK
             int id_petugas FK
             varchar no_polisi
             enum status
             bigint diskon
             bigint total_bayar }
    detail_servis { int id_detail PK
                    varchar no_servis FK
                    int id_item FK
                    int jumlah
                    bigint harga_satuan
                    bigint subtotal }
```

## Pemetaan class ke tabel

| Class | Tabel | Catatan |
|---|---|---|
| `Pelanggan` (`Reguler`, `Member`) | `pelanggan` | kolom `jenis` menentukan subclass (dibuat `PelangganFactory`) |
| `ItemServis` (`Jasa`, `Sparepart`) | `item_servis` | kolom `jenis` menentukan subclass (dibuat `ItemFactory`) |
| `Petugas` | `petugas` | password SHA-256 |
| `Servis` | `servis` | `status` PROSES / SELESAI / BATAL |
| `DetailServis` | `detail_servis` | `harga_satuan` menyimpan harga saat transaksi |

## Sketsa form

- **Login**: username, password, tombol Masuk.
- **Menu utama**: tombol Data Pelanggan, Data Item Servis, Transaksi Servis, Laporan, Keluar.
- **Pelanggan / Item Servis**: form isian di atas, tombol Simpan/Ubah/Hapus/Bersihkan, kolom cari + filter jenis, tabel.
- **Transaksi Servis**: bagian atas servis baru (pelanggan, plat, keluhan, pilih item + jumlah, tabel detail, total), bagian bawah daftar servis (filter status + tanggal, Selesaikan, Batalkan, Preview/PDF/Cetak bukti).
- **Laporan**: filter tanggal awal-akhir, tabel rekap, Preview/PDF/Cetak.

## 10 kasus uji black-box (isi kolom hasil sendiri saat menguji)

| No | Kasus | Masukan | Hasil yang diharapkan |
|---|---|---|---|
| 1 | Login benar | admin / admin123 | Menu utama terbuka |
| 2 | Login salah | admin / salah | Pesan "Username atau password salah" |
| 3 | Tambah pelanggan | Nama, HP 12 digit, REGULER | Data tersimpan dan muncul di tabel |
| 4 | Nama pelanggan kosong | Nama dikosongkan | Pesan validasi, data tidak tersimpan |
| 5 | Kode item duplikat | Kode `JS001` kembali | Pesan kode sudah dipakai |
| 6 | Harga bukan angka | Harga "abc" | Pesan "Harga harus berupa angka bulat" |
| 7 | Servis baru valid (member) | 1 Jasa + 2 Sparepart | Tersimpan, nomor SRV-..., stok berkurang, diskon 10% |
| 8 | Stok kurang | Sparepart melebihi stok | Ditolak dengan pesan stok, tidak ada data tersimpan (rollback) |
| 9 | Batalkan servis PROSES | Pilih servis PROSES, Batalkan | Status BATAL, stok sparepart kembali |
| 10 | Bukti dan rekap | Preview bukti SRV-20261216-001; rekap 2026-12-01 s.d. 2026-12-31 | Bukti tampil dengan total Rp169.200; rekap menampilkan 2 pelanggan, total Rp270.000 |
