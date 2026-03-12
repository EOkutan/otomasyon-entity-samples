# 🎓 Öğrenci Otomasyon Sistemi

Bu proje, Jakarta EE ve Servlet teknolojileri kullanılarak geliştirilmiş basit bir öğrenci otomasyon sistemidir. 
Veritabanı kullanmadan, veriler bellekte (ArrayList) tutulmaktadır.

## ✨ Özellikler

- ✅ **Öğrenci Ekleme**: Yeni öğrenci kaydı oluşturma
- ✅ **Öğrenci Listeleme**: Tüm öğrencileri görüntüleme
- ✅ **Öğrenci Güncelleme**: Mevcut öğrenci bilgilerini düzenleme
- ✅ **Öğrenci Silme**: Öğrenci kaydını sistemden kaldırma
- ✅ **Öğrenci Arama**: Ad, soyad, numara veya bölüme göre arama
- ✅ **Modern UI**: Kullanıcı dostu, responsive tasarım
- ✅ **Veri Doğrulama**: Form validasyonu ve hata kontrolü

## 🏗️ Proje Yapısı

```
src/
├── main/
│   ├── java/com/example/otomasyon/
│   │   ├── Student.java              # Öğrenci model sınıfı
│   │   ├── StudentManager.java       # Öğrenci yönetim sınıfı (Singleton)
│   │   ├── StudentServlet.java       # Ana servlet
│   │   └── HelloServlet.java         # Demo servlet
│   ├── resources/
│   │   └── META-INF/
│   │       └── persistence.xml       # JPA konfigürasyon
│   └── webapp/
│       ├── index.jsp                 # Ana sayfa
│       ├── listStudents.jsp          # Öğrenci listesi
│       ├── addStudent.jsp            # Öğrenci ekleme formu
│       ├── editStudent.jsp           # Öğrenci düzenleme formu
│       ├── css/
│       │   └── style.css             # Stil dosyası
│       └── WEB-INF/
│           └── web.xml               # Web uygulaması konfigürasyonu
```

## 🚀 Kurulum ve Çalıştırma

### Gereksinimler

- Java 23 veya üzeri
- Maven 3.x
- GlassFish 7.x veya Tomcat 10.x

### Derleme

```bash
./mvnw clean package
```

### Çalıştırma

1. GlassFish veya Tomcat sunucusunu başlatın
2. `target/otomasyon-1.0-SNAPSHOT.war` dosyasını sunucuya deploy edin
3. Tarayıcınızda açın: `http://localhost:8080/otomasyon-1.0-SNAPSHOT/`

## 📱 Kullanım

### Ana Sayfa
- Sisteme giriş yaptığınızda karşınıza hoş geldiniz ekranı gelir
- **Öğrenci Listesi** butonuna tıklayarak kayıtlı öğrencileri görüntüleyebilirsiniz
- **Yeni Öğrenci Ekle** butonuna tıklayarak yeni öğrenci kaydı oluşturabilirsiniz

### Öğrenci Listeleme
- Tüm öğrenciler tablo formatında gösterilir
- Arama kutusunu kullanarak öğrenci arayabilirsiniz
- Her öğrenci için **Düzenle** ve **Sil** butonları mevcuttur

### Öğrenci Ekleme
- Gerekli alanları doldurun:
  - Ad
  - Soyad
  - Öğrenci Numarası (7 haneli)
  - Bölüm (açılır menüden seçin)
  - E-posta
- **Kaydet** butonuna tıklayın

### Öğrenci Düzenleme
- Listeden düzenlemek istediğiniz öğrencinin yanındaki **Düzenle** butonuna tıklayın
- Bilgileri güncelleyin
- **Güncelle** butonuna tıklayın

### Öğrenci Silme
- Listeden silmek istediğiniz öğrencinin yanındaki **Sil** butonuna tıklayın
- Onay mesajında **Tamam**'a tıklayın

## 🎨 Ekran Görüntüleri

Sistem şu sayfalardan oluşur:
1. Ana Sayfa - Hoş geldiniz ekranı
2. Öğrenci Listesi - Tüm öğrencileri görüntüleme
3. Öğrenci Ekleme - Yeni öğrenci formu
4. Öğrenci Düzenleme - Güncelleme formu

## 💾 Veri Yönetimi

- **Veri Saklama**: Veriler bellekte ArrayList içinde tutulur
- **Singleton Pattern**: StudentManager sınıfı singleton pattern kullanır
- **Thread-Safe**: Tüm veri işlemleri synchronized metodlar ile korunur
- **Örnek Veriler**: Sistem başlangıçta 3 örnek öğrenci ile gelir

⚠️ **Önemli**: Sunucu yeniden başlatıldığında veriler sıfırlanır (veritabanı kullanılmamaktadır).

## 🔧 Teknik Detaylar

### Teknolojiler
- **Backend**: Java 23, Jakarta EE, Servlet API 6.1
- **Frontend**: JSP, HTML5, CSS3, JavaScript
- **Build Tool**: Maven
- **Server**: GlassFish 7.x / Tomcat 10.x

### Özellikler
- MVC (Model-View-Controller) mimarisi
- Singleton Design Pattern
- Responsive web tasarım
- Form validasyonu
- Hata yönetimi ve kullanıcı bildirimleri

## 📝 Öğrenci Bilgileri

Her öğrenci şu bilgileri içerir:
- **ID**: Otomatik artan benzersiz kimlik
- **Ad**: Öğrencinin adı
- **Soyad**: Öğrencinin soyadı
- **Öğrenci Numarası**: 7 haneli benzersiz numara
- **Bölüm**: Öğrencinin kayıtlı olduğu bölüm
- **E-posta**: İletişim e-posta adresi

## 🎯 Gelecek Geliştirmeler

- [ ] Veritabanı entegrasyonu (MySQL/PostgreSQL)
- [ ] Kullanıcı girişi ve yetkilendirme
- [ ] Ders kayıt sistemi
- [ ] Not yönetimi
- [ ] Dosya yükleme (öğrenci fotoğrafı)
- [ ] Excel'e aktarma
- [ ] Raporlama modülü

## 👨‍💻 Geliştirici

Bu proje eğitim amaçlı geliştirilmiştir.

## 📄 Lisans

Bu proje eğitim amaçlı olup, serbestçe kullanılabilir.

---

**Not**: Persistence.xml dosyasındaki schema validation hatası düzeltilmiştir. Sistem GlassFish'te sorunsuz çalışacaktır.

