TURNUVA EŞLEŞTİRME VE MAÇ TAKİP SİSTEMİ
BMT-209 Nesne Yönelimli Programlama - 2026-2027 Güz Dönemi

Grup üyeleri:
  Batuhan Canal - 25181616033
  Alper Gülender - 25181616029

Tanıtım videosu (YouTube, Liste Dışı): https://youtu.be/i7Uc0aic66M
Kaynak kod (GitHub): https://github.com/BatuhanCanal/turnuva-eslestirme-sistemi


1. PROJE HAKKINDA
-----------------
Topluluk, kulüp ve okul turnuvaları gibi küçük ve orta ölçekli e-spor ve satranç
turnuvaları için konsol tabanlı bir eşleştirme ve maç takip programıdır. Oyuncu
ve takım kaydı, check-in, lig / çift devreli lig / eleme usulü eşleştirme, seri
(BO1/BO3/BO5) sonuç girişi, ELO hesabı, puan tablosu, eleme ağacı, eş zamanlı
tur simülasyonu ve Discord'a yapıştırılabilir fikstür çıktısı içerir.

Desteklenen oyunlar: Valorant ve League of Legends (5 kişilik takım),
osu! ve Satranç (bireysel).


2. GEREKSİNİMLER
----------------
Java sürümü : Java 27 (OpenJDK 27 ile geliştirildi ve test edildi)
Harici kütüphane kullanılmamıştır, yalnızca Java standart kütüphanesi.


3. DERLEME VE ÇALIŞTIRMA
------------------------
Komutlar proje kök klasöründen (src/ ve data/ klasörlerinin bulunduğu yer)
çalıştırılmalıdır. Program veri dosyalarını data/ klasöründen göreli yolla okur.

Linux / macOS:
  javac -d out $(find src -name "*.java")
  java -cp out app.Main

Windows (PowerShell):
  javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
  java -cp out app.Main

IDE ile (IntelliJ IDEA, VS Code vb.):
  Proje kök klasörünü açıp src/app/Main.java dosyasını çalıştırın.
  Çalışma dizininin proje kök klasörü olduğundan emin olun.

Not: Konsol çıktısında renk için ANSI kodları kullanılmıştır. Eski Windows
komut isteminde renk kodları karakter olarak görünebilir. Windows Terminal veya
PowerShell kullanılması önerilir.


4. VERİ DOSYALARI (data/ klasörü)
---------------------------------
veriler.txt
  Program açılışta bu dosyayı okur, veriyi değiştiren her işlemden sonra
  aynı dosyaya yazar. Dosya yoksa program boş veriyle açılır.

yedek/veriler.txt
  Demo verisinin orijinal kopyasıdır, program bu dosyaya dokunmaz.
  Demo verisine dönmek için bu dosyayı data/ klasörüne kopyalayıp
  data/veriler.txt dosyasının üzerine yazın.

kayit_ornek.csv
  CSV'den toplu kayıt (menü 3) için örnek dosyadır. Google Forms çıktısı
  biçimindedir. Turnuva #1'e 2 takım ekler, 3 satır bilerek hatalıdır
  (eksik kadro, geçersiz Riot ID, zaten kayıtlı kısaltma).

discord_cikti.txt
  Menü 12 ile oluşturulur.

Demo verisinin içeriği (örnek amaçlı, kişi ve takım adları gerçek değildir):
  #1 Gazi Valorant Kupası  : 5 takımlı lig. Kayıtlar açık (son tarih
                             31.05.2027), check-in ve eşleştirme yapılmadı.
  #2 Başkent LoL Ligi      : 4 takımlı çift devreli lig, devam ediyor.
                             Hükmen verilmiş ve günü geçmiş maçlar vardır.
  #3 Gazi Satranç Turnuvası: 8 oyunculu eleme. Çeyrek final bitti, yarı
                             finallerden biri oynanmadı.
  #4 osu! Kış Kupası       : 5 oyunculu lig, tamamlandı.


5. ANA MENÜ
-----------
   1  Yeni turnuva oluştur
   2  Katılımcı kaydet (oyuncu / takım)
   3  CSV'den toplu kayıt
   4  Katılımcı güncelle / sil
   5  Check-in ve eşleştirme yap
   6  Fikstürü görüntüle
   7  Maç sonucu gir / hükmen
   8  Puan tablosu (puan, ELO, galibiyet veya isme göre)
   9  Eleme ağacını göster
  10  Katılımcı ara (ad, kayıt numarası, turnuva istatistikleri)
  11  Tur simülasyonu başlat
  12  Discord çıktısı oluştur
  13  Verileri yeniden yükle
   0  Çıkış (veriler kaydedilir)


6. GİRDİ BİÇİMLERİ
------------------
Tarih           : gg.aa.yyyy (örnek: 28.12.2026)
Riot ID         : Ad#TAG, TAG 2-5 karakter (Valorant ve LoL için zorunlu)
Takım kısaltması: 2-5 karakter, büyük harfe çevrilir
ELO             : 0-4000 arası, boş bırakılırsa 1000
Evet / Hayır    : e veya h


7. BİLİNEN KISITLAR
-------------------
- Oyun ve seri sonuçlarında beraberlik desteklenmez, berabere skor girilemez.
- CSV dosyasında takım adında virgül varsa o satır hatalı sayılır.
- Bir katılımcı tek bir turnuvaya aittir. Aynı kişi başka bir turnuvaya
  ayrıca kaydedilir ve istatistikleri ayrı tutulur.
- Eşleştirme yapıldıktan sonra turnuvaya yeni katılımcı eklenemez ve
  katılımcı silinemez.
