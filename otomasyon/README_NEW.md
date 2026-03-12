# Jakarta Persistence ve EclipseLink - Eğitim Projesi

**Anotasyonlar ve Entity Mapping Konularına Odaklı JPA Eğitim Uygulaması**

## 📚 Proje Açıklaması

Bu proje, **Jakarta Persistence API** (JPA) ve **EclipseLink ORM** provider'ını kullanarak temel konseptleri öğretmek için tasarlanmıştır.

### Kapsanan Konular

- ✅ **@Entity Annotation** - Entity sınıf tanımlaması
- ✅ **@Table Annotation** - Tablo mapping
- ✅ **@Id ve @GeneratedValue** - Primary key yönetimi
- ✅ **@Column Annotation** - Sütun özelliklerinin tanımlanması
- ✅ **EntityManager** - CRUD operasyonları
- ✅ **EntityTransaction** - Transaction yönetimi
- ✅ **JPQL** - Sorgu dili ve örnekler
- ✅ **Singleton Pattern** - Resource yönetimi

---

## 🏗️ Proje Yapısı

```
src/
├── main/
│   ├── java/com/example/otomasyon/
│   │   ├── Student.java          ← @Entity sınıfı
│   │   ├── StudentManager.java   ← EntityManager ile CRUD
│   │   └── Main.java             ← Demo aplikasyon
│   │
│   └── resources/META-INF/
│       └── persistence.xml       ← JPA Konfigürasyonu
│
└── test/
    └── java/com/example/otomasyon/
        └── StudentManagerTest.java ← JUnit 5 Testleri
```

---

## 🔑 Temel Sınıflar

### 1. Student.java - Entity Sınıfı

```java
@Entity
@Table(name = "STUDENTS")
public class Student implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "NAME", nullable = false, length = 100)
    private String name;
    
    // ... diğer alanlar
}
```

**Öğrenme Noktaları:**
- `@Entity`: Bu sınıfı JPA entity olarak işaretle
- `@Table`: Veritabanı tablo adını belirle
- `@Id`: Primary key alanı
- `@GeneratedValue`: Otomatik ID üretimi
- `@Column`: Sütun özelliklerini tanımla

### 2. StudentManager.java - EntityManager Kullanımı

```java
public class StudentManager {
    private EntityManagerFactory emf;
    
    // CREATE
    public void addStudent(Student student) {
        EntityManager em = emf.createEntityManager();
        try {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            em.persist(student);      // INSERT
            tx.commit();
        } finally {
            em.close();
        }
    }
    
    // READ
    public Student getStudentById(int id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Student.class, id);
        } finally {
            em.close();
        }
    }
    
    // UPDATE
    public boolean updateStudent(Student student) {
        EntityManager em = emf.createEntityManager();
        try {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            em.merge(student);        // UPDATE
            tx.commit();
            return true;
        } finally {
            em.close();
        }
    }
    
    // DELETE
    public boolean removeStudent(int id) {
        EntityManager em = emf.createEntityManager();
        try {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            Student student = em.find(Student.class, id);
            if (student != null) {
                em.remove(student);   // DELETE
                tx.commit();
                return true;
            }
            return false;
        } finally {
            em.close();
        }
    }
    
    // SEARCH - JPQL Örneği
    public List<Student> searchStudents(String keyword) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Student> query = em.createQuery(
                "SELECT s FROM Student s WHERE LOWER(s.name) LIKE :term",
                Student.class
            );
            query.setParameter("term", "%" + keyword.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
```

**Öğrenme Noktaları:**
- `EntityManager` oluşturma ve kapatma
- `EntityTransaction` ile ACID özelliği sağlama
- `em.persist()` - INSERT
- `em.find()` - SELECT by ID
- `em.merge()` - UPDATE
- `em.remove()` - DELETE
- `TypedQuery` - Type-safe JPQL sorguları

### 3. persistence.xml - JPA Konfigürasyonu

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence" version="3.0">
    <persistence-unit name="default" transaction-type="RESOURCE_LOCAL">
        <!-- Provider Seçimi -->
        <provider>org.eclipse.persistence.jpa.PersistenceProvider</provider>
        
        <!-- Entity Sınıfları -->
        <class>com.example.otomasyon.Student</class>
        
        <!-- Konfigürasyon Özellikleri -->
        <properties>
            <!-- H2 Veritabanı Ayarları -->
            <property name="jakarta.persistence.jdbc.driver" value="org.h2.Driver"/>
            <property name="jakarta.persistence.jdbc.url" value="jdbc:h2:mem:studentdb;MODE=MySQL"/>
            <property name="jakarta.persistence.jdbc.user" value="sa"/>
            <property name="jakarta.persistence.jdbc.password" value=""/>
            
            <!-- DDL (Data Definition Language) -->
            <property name="eclipselink.ddl-generation" value="create-tables"/>
            
            <!-- Logging -->
            <property name="eclipselink.logging.level" value="WARNING"/>
        </properties>
    </persistence-unit>
</persistence>
```

---

## 🚀 Çalıştırma

### Option 1: Demo Uygulaması (Main.java)

```bash
# Projeyi derle
mvn clean package

# Main sınıfını çalıştır
mvn exec:java -Dexec.mainClass="com.example.otomasyon.Main"
```

**Çıktı Örneği:**
```
╔════════════════════════════════════════════════╗
║  Jakarta Persistence ve EclipseLink Eğitimi   ║
║         Öğrenci Yönetim Sistemi              ║
╚════════════════════════════════════════════════╝

📝 1. YENI ÖĞRENCI EKLEME (CREATE)
─────────────────────────────────
✅ Öğrenci eklendi: Zeynep Kaya

📖 2. TÜM ÖĞRENCILERI LİSTELEME (READ ALL)
────────────────────────────────────────
📊 Toplam: 4 öğrenci
  • Ahmet Yılmaz (2021001)
  • Ayşe Demir (2021002)
  • Mehmet Kaya (2021003)
  • Zeynep Kaya (2024001)
```

### Option 2: Unit Testleri Çalıştırma

```bash
# Tüm testleri çalıştır
mvn test

# Belirli bir test çalıştır
mvn test -Dtest=StudentManagerTest#testAddStudent
```

---

## 📖 Öğrenme Akışı

1. **Step 1**: `Student.java` dosyasını incele - Entity anotasyonları
2. **Step 2**: `StudentManager.java` dosyasını incele - CRUD operasyonları
3. **Step 3**: `persistence.xml` dosyasını incele - Konfigürasyon
4. **Step 4**: `Main.java`'yı çalıştır - Pratik örnek
5. **Step 5**: `StudentManagerTest.java` testlerini çalıştır - Test senaryoları

---

## 🔧 Bağımlılıklar (Dependencies)

```xml
<!-- Jakarta Persistence API -->
<dependency>
    <groupId>jakarta.persistence</groupId>
    <artifactId>jakarta.persistence-api</artifactId>
    <version>3.0.0</version>
</dependency>

<!-- EclipseLink JPA Provider -->
<dependency>
    <groupId>org.eclipse.persistence</groupId>
    <artifactId>org.eclipse.persistence.jpa</artifactId>
    <version>4.0.0</version>
</dependency>

<!-- H2 Embedded Database -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <version>2.2.220</version>
</dependency>

<!-- JUnit 5 -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-api</artifactId>
    <version>5.13.2</version>
    <scope>test</scope>
</dependency>
```

---

## 📚 Kaynaklar

- [Jakarta Persistence 3.0 Specification](https://jakarta.ee/specifications/persistence/3.0/)
- [EclipseLink Documentation](https://www.eclipse.org/eclipselink/)
- [H2 Database Documentation](https://www.h2database.com/)

---

**Geliştirici**: GitHub Copilot  
**Tarih**: Mart 2026

