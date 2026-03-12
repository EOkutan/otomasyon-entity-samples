# Jakarta Persistence ve EclipseLink - Eğitim Rehberi

## 📚 İçindekiler
1. [Jakarta Persistence Nedir?](#jakarta-persistence-nedir)
2. [EclipseLink Nedir?](#eclipselink-nedir)
3. [JPA Lifecycle](#jpa-lifecycle)
4. [Annotations Kullanımı](#annotations-kullanımı)
5. [JPQL - Sorgu Dili](#jpql---sorgu-dili)
6. [Proje Yapısı](#proje-yapısı)
7. [Öğrenme Kaynakları](#öğrenme-kaynakları)

---

## Jakarta Persistence Nedir?

Jakarta Persistence (eski adı JPA - Java Persistence API), Java uygulamalarında **ilişkisel veritabanlarla çalışmak** için standart bir API'dir.

### Temel Konseptler

**1. ORM (Object-Relational Mapping)**
```
Java Dünyası          Veritabanı Dünyası
┌──────────────┐      ┌────────────────┐
│   Entity     │ ←──→ │  Table (Tablo) │
│   (Sınıf)    │      │                │
└──────────────┘      └────────────────┘

Student (Java)        STUDENTS (DB)
├─ id                 ├─ ID (PK)
├─ name               ├─ NAME
├─ email              └─ EMAIL
```

**2. Entity States (Entity Durumları)**

```
┌─────────────────────────────────────────────────────────┐
│                   JPA Entity Durumları                   │
├─────────────────────────────────────────────────────────┤
│                                                           │
│  1. TRANSIENT (Geçici)                                  │
│     - Yeni oluşturulan object                          │
│     - EntityManager tarafından yönetilmeyen            │
│     → Student s = new Student();                        │
│                                                           │
│     em.persist(s) ↓                                     │
│                                                           │
│  2. MANAGED (Yönetilen)                                │
│     - EntityManager tarafından yönetilen               │
│     - Veritabanında var                                │
│     - Değişiklikler otomatik track edilir              │
│     → Student s = em.find(Student.class, 1);           │
│                                                           │
│     em.detach(s) veya em.close() ↓                     │
│                                                           │
│  3. DETACHED (Ayrılan)                                 │
│     - EntityManager'dan ayrılmış                        │
│     - Hala veri taşıyor                                │
│     - Değişiklikler track edilmiyor                     │
│     → em.merge(s) ile tekrar MANAGED olabilir          │
│                                                           │
│     em.remove(s) ↓                                      │
│                                                           │
│  4. REMOVED (Kaldırılan)                               │
│     - Silme işareti konmuş                             │
│     - Veritabanından kaldırılacak                      │
│     - tx.commit() sonra silinir                        │
│                                                           │
└─────────────────────────────────────────────────────────┘
```

---

## EclipseLink Nedir?

EclipseLink, Jakarta Persistence API'nin bir **implementation provider**'ıdır. Yani, JPA standardını gerçekleştiren bir yazılımdır.

### EclipseLink vs Hibernate

| Özellik | EclipseLink | Hibernate |
|---------|-------------|-----------|
| **Standart** | Jakarta/JPA | Standart + Kendi özellikler |
| **Performans** | Çok iyi cache | Çok iyi lazy loading |
| **Öğrenme Eğrisi** | Kolay | Orta |
| **Topluluk** | Eclipse Foundation | Red Hat |
| **Kullanım Alanı** | Enterprise | Endüstri standardı |

### EclipseLink Konfigürasyonu

```xml
<!-- persistence.xml -->
<persistence-unit name="default">
    <!-- Hangi JPA provider kullanılacak -->
    <provider>org.eclipse.persistence.jpa.PersistenceProvider</provider>
    
    <!-- Entity sınıfları -->
    <class>com.example.otomasyon.Student</class>
    
    <properties>
        <!-- JDBC Bağlantısı -->
        <property name="jakarta.persistence.jdbc.driver" value="org.h2.Driver"/>
        <property name="jakarta.persistence.jdbc.url" value="jdbc:h2:mem:studentdb"/>
        
        <!-- DDL: Tablolar otomatik oluşturulsun -->
        <property name="eclipselink.ddl-generation" value="create-tables"/>
        
        <!-- Logging -->
        <property name="eclipselink.logging.level" value="WARNING"/>
    </properties>
</persistence-unit>
```

---

## JPA Lifecycle

### 1. EntityManagerFactory Oluşturma

```java
// Persistence.xml'den "default" unit'i oku ve factory oluştur
EntityManagerFactory emf = 
    Persistence.createEntityManagerFactory("default");
```

**Neler olur?**
- ✅ H2 veritabanı bağlantısı kurulur
- ✅ EclipseLink başlatılır
- ✅ STUDENTS tablosu oluşturulur (varsa güncellenir)
- ✅ Connection pool başlatılır

### 2. EntityManager İle Operasyonlar

```java
// Her işlem için bir EntityManager oluştur
EntityManager em = emf.createEntityManager();

try {
    // İşlem başlat
    EntityTransaction tx = em.getTransaction();
    tx.begin();
    
    // CRUD işlemleri
    em.persist(yeniOgrenci);      // Create
    Student s = em.find(...);     // Read
    s.setName("Yeni Ad");
    em.merge(s);                  // Update
    em.remove(silinecekOgrenci);  // Delete
    
    // Kaydet
    tx.commit();
    
} catch (Exception e) {
    // Hata durumunda geri al
    tx.rollback();
    
} finally {
    // ÖNEMLI: Her zaman kapat!
    em.close();  // Connection'ı geri pool'a koy
}
```

---

## Annotations Kullanımı

### @Entity
```java
@Entity  // Bu sınıf bir veritabanı tablosu
public class Student {
    // ...
}
```

### @Table
```java
@Table(name = "STUDENTS")  // Tablo adı
@Table(name = "STUDENTS", 
       uniqueConstraints = {@UniqueConstraint(columnNames = "STUDENT_NUMBER")})
```

### @Id ve @GeneratedValue
```java
@Id  // Primary Key
@GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment
private int id;

// Seçenekler:
// - IDENTITY: Veritabanı tarafından (MySQL, H2, PostgreSQL)
// - SEQUENCE: Sequence nesnesi kullanma (Oracle)
// - TABLE: Özel tablo oluşturma (portable ama yavaş)
// - AUTO: Otomatik seç (EclipseLink karar verir)
```

### @Column
```java
@Column(
    name = "NAME",           // Sütun adı
    nullable = false,        // NOT NULL
    length = 100,           // VARCHAR(100)
    unique = true,          // UNIQUE
    insertable = true,      // INSERT'e dahil edilsin
    updatable = true        // UPDATE'e dahil edilsin
)
private String name;
```

### Diğer Annotations
```java
// Kalıcı olmayan alan (veritabanına kaydedilmeyecek)
@Transient
private String temporaryData;

// Zaman damgası
@Temporal(TemporalType.TIMESTAMP)
private Date createdAt;

// LOB (Large Object) - Büyük veriler
@Lob
private byte[] profilePicture;
```

---

## JPQL - Sorgu Dili

JPQL, **SQL benzeri** ancak **Java-oriented** bir sorgu dilidir.

### SQL vs JPQL

```sql
-- SQL (Veritabanı)
SELECT * FROM STUDENTS WHERE NAME LIKE '%Ali%' ORDER BY ID

-- JPQL (Java)
SELECT s FROM Student s WHERE s.name LIKE :term ORDER BY s.id
```

### Sorgu Örnekleri

**1. Basit SELECT**
```java
// Tüm öğrencileri getir
TypedQuery<Student> query = em.createQuery(
    "SELECT s FROM Student s",
    Student.class
);
List<Student> students = query.getResultList();
```

**2. WHERE Şartı**
```java
// ID'ye göre getir
TypedQuery<Student> query = em.createQuery(
    "SELECT s FROM Student s WHERE s.id = :id",
    Student.class
);
query.setParameter("id", 1);
Student student = query.getSingleResult();
```

**3. LIKE - Arama**
```java
// Adında "Ali" geçenleri bul (case-insensitive)
TypedQuery<Student> query = em.createQuery(
    "SELECT s FROM Student s WHERE LOWER(s.name) LIKE :term",
    Student.class
);
query.setParameter("term", "%ali%");
List<Student> results = query.getResultList();
```

**4. ORDER BY - Sıralama**
```java
// Ada göre sırala
TypedQuery<Student> query = em.createQuery(
    "SELECT s FROM Student s ORDER BY s.name ASC",
    Student.class
);
```

**5. COUNT - Sayma**
```java
// Toplam öğrenci sayısı
TypedQuery<Long> query = em.createQuery(
    "SELECT COUNT(s) FROM Student s",
    Long.class
);
Long count = query.getSingleResult();
```

**6. OR - Birden Fazla Şart**
```java
// Adında veya soyadında "Ali" geçenleri bul
TypedQuery<Student> query = em.createQuery(
    "SELECT s FROM Student s WHERE " +
    "LOWER(s.name) LIKE :term OR LOWER(s.surname) LIKE :term",
    Student.class
);
query.setParameter("term", "%ali%");
```

---

## Proje Yapısı

### Dosya Ağacı

```
src/main/
├── java/com/example/otomasyon/
│   ├── Student.java              ← @Entity (POJO)
│   ├── StudentManager.java       ← EntityManager ile CRUD
│   └── StudentServlet.java       ← Web katmanı
│
└── resources/META-INF/
    └── persistence.xml           ← JPA konfigürasyonu
```

### persistence.xml İçeriği

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             version="3.0">
    
    <persistence-unit name="default" 
                      transaction-type="RESOURCE_LOCAL">
        
        <!-- Provider seçimi -->
        <provider>org.eclipse.persistence.jpa.PersistenceProvider</provider>
        
        <!-- Entity sınıfları -->
        <class>com.example.otomasyon.Student</class>
        
        <!-- Konfigürasyon -->
        <properties>
            <!-- H2 Veritabanı -->
            <property name="jakarta.persistence.jdbc.driver" 
                     value="org.h2.Driver"/>
            <property name="jakarta.persistence.jdbc.url" 
                     value="jdbc:h2:mem:studentdb;MODE=MySQL"/>
            
            <!-- Tablolar otomatik oluşturulsun -->
            <property name="eclipselink.ddl-generation" 
                     value="create-tables"/>
            
            <!-- Logging -->
            <property name="eclipselink.logging.level" 
                     value="WARNING"/>
        </properties>
    </persistence-unit>
    
</persistence>
```

---

## Proje İşleyişi

### 1️⃣ Başlangıç
```
Uygulamayı Başlat
       ↓
StudentServlet.init()
       ↓
StudentManager.getInstance()
       ↓
new StudentManager()
       ↓
Persistence.createEntityManagerFactory("default")
       ↓
persistence.xml oku
       ↓
H2 Database bağlan
       ↓
STUDENTS tablosu oluştur
       ↓
Örnek veriler ekle
       ↓
✅ Hazır!
```

### 2️⃣ Öğrenci Ekleme
```
<form> POST /student?action=add
       ↓
StudentServlet.doPost()
       ↓
saveStudent()
       ↓
StudentManager.addStudent(student)
       ↓
em = emf.createEntityManager()
       ↓
tx.begin()
       ↓
em.persist(student)  [TRANSIENT → MANAGED]
       ↓
tx.commit()  [SQL INSERT]
       ↓
em.close()  [MANAGED → DETACHED]
       ↓
✅ Veritabanına kaydedildi!
```

### 3️⃣ Öğrenci Sorgulama
```
getAllStudents()
       ↓
em.createQuery("SELECT s FROM Student s ORDER BY s.id", Student.class)
       ↓
Query SQL'e çevirilir:
"SELECT ID, NAME, SURNAME, ... FROM STUDENTS ORDER BY ID"
       ↓
H2 çalıştırır
       ↓
Sonuçlar Java nesnelerine dönüştürülür
       ↓
List<Student> döndür
       ↓
em.close()
       ↓
✅ Öğrenciler getirildi!
```

---

## Eğitim Alıştırmaları

### Alıştırma 1: Yeni Entity Oluşturma
**Görev**: `Grade` (Not) sınıfı oluştur

```java
@Entity
@Table(name = "GRADES")
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "STUDENT_ID")
    private int studentId;
    
    @Column(name = "COURSE_NAME")
    private String courseName;
    
    @Column(name = "SCORE")
    private double score;
    
    // getters/setters...
}
```

### Alıştırma 2: JPQL Sorgusu Yazma
**Görev**: Belirli bir bölümdeki tüm öğrencileri getir

```java
public List<Student> getStudentsByDepartment(String department) {
    EntityManager em = emf.createEntityManager();
    try {
        TypedQuery<Student> query = em.createQuery(
            "SELECT s FROM Student s WHERE s.department = :dept",
            Student.class
        );
        query.setParameter("dept", department);
        return query.getResultList();
    } finally {
        em.close();
    }
}
```

### Alıştırma 3: Transaction Yönetimi
**Görev**: Birden fazla işlemi bir transaction'da yap

```java
public void transferStudent(int fromDept, int toDept) {
    EntityManager em = emf.createEntityManager();
    EntityTransaction tx = em.getTransaction();
    
    try {
        tx.begin();
        
        // Birden fazla işlem
        List<Student> students = em.createQuery(
            "SELECT s FROM Student s WHERE s.department = :dept",
            Student.class
        ).setParameter("dept", fromDept).getResultList();
        
        for (Student s : students) {
            s.setDepartment(toDept);
            em.merge(s);
        }
        
        tx.commit();
    } catch (Exception e) {
        tx.rollback();  // Tüm değişiklikler geri alınır
        throw e;
    } finally {
        em.close();
    }
}
```

---

## Sık Yapılan Hatalar

### ❌ Hata 1: EntityManager Kapatmamak
```java
// YANLIŞ
public List<Student> getAll() {
    EntityManager em = emf.createEntityManager();
    return em.createQuery("SELECT s FROM Student s", Student.class)
             .getResultList();
    // em.close() çağrılmadı → Resource leak!
}

// DOĞRU
public List<Student> getAll() {
    EntityManager em = emf.createEntityManager();
    try {
        return em.createQuery("SELECT s FROM Student s", Student.class)
                 .getResultList();
    } finally {
        em.close();  // Her zaman kapat!
    }
}
```

### ❌ Hata 2: Transaction Olmadan Değişiklik
```java
// YANLIŞ - Veritabanında değişmez
EntityManager em = emf.createEntityManager();
Student s = em.find(Student.class, 1);
s.setName("Yeni Ad");
em.close();  // Transaction olmadığı için kayıt olmaz!

// DOĞRU
EntityManager em = emf.createEntityManager();
EntityTransaction tx = em.getTransaction();
tx.begin();
Student s = em.find(Student.class, 1);
s.setName("Yeni Ad");
tx.commit();  // Şimdi kayıt olur
em.close();
```

### ❌ Hata 3: Detached Object ile Çalışma
```java
// YANLIŞ - Lazy loading hatasına yol açar
EntityManager em = emf.createEntityManager();
Student s = em.find(Student.class, 1);
em.close();  // Entity detached olur
// s.getName() çağrılırsa sorun olabilir

// DOĞRU
EntityManager em = emf.createEntityManager();
Student s = em.find(Student.class, 1);
String name = s.getName();  // Em açıkken oku
em.close();
```

---

## Öğrenme Kaynakları

### Resmi Dokümantasyon
- 📖 [Jakarta Persistence Specifications](https://jakarta.ee/specifications/persistence/3.0/)
- 📖 [EclipseLink Documentation](https://www.eclipse.org/eclipselink/documentation/)

### Online Kurslar
- 🎓 Oracle Tutorial: Java Persistence
- 🎓 Pluralsight: JPA and Hibernate
- 🎓 Udemy: Complete Spring Boot Development

### Kitaplar
- 📕 "Pro JPA 2" - Mike Keith & Merrick Schincariol
- 📕 "Java Persistence with Hibernate" - Christian Bauer

### Pratik Araçlar
- 🛠️ **H2 Console**: http://localhost:8082 (Veritabanı görüntüleme)
- 🛠️ **IntelliJ IDEA**: JPA Console (Sorgu test etme)
- 🛠️ **DBeaver**: SQL sorguları yazmak

---

## Deployment GlassFish'e

```bash
# 1. Projeyi derle
mvn clean package

# 2. WAR dosyasını bul
# target/otomasyon-1.0-SNAPSHOT.war

# 3. GlassFish'e deploy et
asadmin deploy target/otomasyon-1.0-SNAPSHOT.war

# 4. Uygulamaya erişim
# http://localhost:8080/otomasyon
```

---

## Sonuç

Bu proje sayesinde öğrendiğiniz konseptler:

✅ **Entity Modeling** - Java sınıflarını veritabanı tablolarına eşleme  
✅ **ORM Concepts** - Object-Relational Mapping ilkeleri  
✅ **JPQL** - Sorgu dili ve filtreler  
✅ **Transaction Management** - ACID özelliklerini kullanma  
✅ **EclipseLink Provider** - JPA implementation kullanma  
✅ **Connection Management** - Resource yönetimi  

**Başarılar! 🎓**


