<div align="center">
    <h1>:package: O.W.C.A Logistics :package:</h1>
    <p>Tugas Besar IF2010 Pemrograman Berorientasi Objek</p>
    <p>Kelompok OWCA Logistics</p>
    <br/>
</div>

## Ringkasan
Tugas besar ini merupakan implementasi sistem manajemen logistik **OWLMS (O.W.C.A Logistics Management System)** yang dibangun menggunakan bahasa pemrograman Java serta framework JavaFX untuk GUI. Program mengintegrasikan berbagai konsep Pemrograman Berorientasi Objek (OOP) seperti inheritance, composition, interface, polymorphism, hingga design pattern seperti Adapter Pattern, Repository Pattern, dan lainnya. Sistem ini dirancang untuk mengatur pengiriman paket, manajemen kurir, parsel, serta plugin untuk memperluas fungsionalitas aplikasi.

## Fitur Utama
- Manajemen Pengiriman (Domestic & International Shipment)
- Tracking status pengiriman beserta log status secara real-time
- Manajemen Kurir dengan fitur soft-delete
- Manajemen Parsel beserta validasi status registered/unregistered
- Sistem Ganti Akun (Admin & Kurir)
- Halaman Kurir dengan fitur update status pengiriman
- Sistem Settings untuk konfigurasi data store dan lokasi penyimpanan
- Implementasi Data Store Adapter
- Repository Pattern dengan generics dan assertions
- Multi-threading (digital clock)
- Plugin system dengan Java Reflection & Class Loader
- Analytics plugin

**Catatan:** Fitur bonus seperti GUI Responsive, Unit Testing, Pemindaian Barcode, Driver Simulator, Report Generation, dan Notifikasi Parsel **tidak dikerjakan**.

## Cara Menjalankan Program

### 1. Clone Repository
Clone repository Github Classroom yang sudah diberikan.

### 2. Buka dengan IntelliJ IDEA
- Pastikan sudah terinstal JDK minimal **Java 14**.
- Import project sebagai Maven Project (bukan Gradle).

### 3. Build Project
Maven akan otomatis mendownload semua dependencies.
```bash
mvn clean package
```

### 4. Jalankan Program
Hasil build berupa fat jar akan berada di folder target/:
```bash
java -jar target/courier-app-1.0-SNAPSHOT-shaded.jar
```

## Dependencies
- JavaFX
- Gson / Jackson (untuk JSON parsing)
- JAXB (untuk XML parsing)

Semua dependency sudah dikelola melalui Maven.

## Anggota Kelompok

| NIM | Nama |
| :---: | :---: |
| 13523125 | Dita Maheswari |
| 13522131 | Ahmad Wafi Idzharulhaqq |
| 13523138 | Samantha Laqueenna Ginting |
| 13523141 | Jovandra Otniel Pangalambok Siregar |
| 13523158 | Lukas Raja Agripa |
