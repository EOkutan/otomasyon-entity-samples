# JPA Entity Tanımlama Rehberi

## 📋 İçindekiler
1. [Entity Nedir?](#entity-nedir)
2. [Temel Annotations](#temel-annotations)
3. [Column Tanımlamaları](#column-tanımlamaları)
4. [İlişki Annotations](#ilişki-annotations)
5. [İleri Seviye Annotations](#ileri-seviye-annotations)
6. [Best Practices](#best-practices)
7. [Örnekler](#örnekler)

---

## Entity Nedir?

**Entity**, veritabanındaki bir tabloyu temsil eden Java sınıfıdır. JPA (Jakarta Persistence API), entity'leri kullanarak Object-Relational Mapping (ORM) sağlar.

### Entity Özellikleri
- ✅ POJO (Plain Old Java Object) olmalı
- ✅ `@Entity` annotation'ı ile işaretlenmeli
- ✅ Parametresiz (no-arg) constructor olmalı
- ✅ Primary key field'ı olmalı (`@Id`)
- ✅ `Serializable` implement etmesi önerilir

### Basit Entity Örneği
```java
import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "USERS")
public class User implements Serializable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "USERNAME")
    private String username;
    
    // No-arg constructor (JPA için gerekli)
    public User() {
    }
    
    // Parametreli constructor
    public User(String username) {
        this.username = username;
    }
    
    // Getters & Setters
    // ...
}
```

---

## Temel Annotations

### 1. @Entity
```java
@Entity
public class Product {
    // ...
}
```

**Açıklama**: 
- Sınıfı JPA entity olarak işaretler
- Bu sınıf veritabanında bir tabloya karşılık gelir
- **Zorunlu**: Her entity sınıfında bulunmalı

**Özellikler**:
```java
@Entity(name = "ProductEntity")  // JPQL sorgularında kullanılacak isim
public class Product {
    // ...
}
```

---

### 2. @Table
```java
@Table(name = "PRODUCTS", 
       schema = "sales", 
       catalog = "mydb")
public class Product {
    // ...
}
```

**Açıklama**: 
- Veritabanı tablo bilgilerini belirtir
- **Opsiyonel**: Belirtilmezse sınıf adı kullanılır

**Özellikler**:
| Parametre | Açıklama | Örnek |
|-----------|----------|-------|
| `name` | Tablo adı | `"PRODUCTS"` |
| `schema` | Schema adı | `"sales"` |
| `catalog` | Catalog adı | `"mydb"` |
| `uniqueConstraints` | Unique kısıtlamalar | `@UniqueConstraint(...)` |
| `indexes` | Index tanımları | `@Index(...)` |

**Gelişmiş Örnek**:
```java
@Table(name = "PRODUCTS",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_PRODUCT_CODE",
            columnNames = {"PRODUCT_CODE"}
        )
    },
    indexes = {
        @Index(
            name = "IDX_PRODUCT_NAME",
            columnList = "NAME"
        )
    }
)
```

---

### 3. @Id
```java
@Id
@Column(name = "ID")
private Long id;
```

**Açıklama**: 
- Primary key field'ını işaretler
- **Zorunlu**: Her entity'de bir @Id olmalı
- Composite key için `@EmbeddedId` veya `@IdClass` kullanılır

---

### 4. @GeneratedValue
```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;
```

**Açıklama**: 
- Primary key'in otomatik üretilme stratejisini belirtir

**Stratejiler**:

#### a) GenerationType.IDENTITY
```java
@GeneratedValue(strategy = GenerationType.IDENTITY)
```
- Veritabanının auto-increment özelliğini kullanır
- **Kullanım**: MySQL, PostgreSQL, H2, SQL Server
- **Örnek SQL**: `ID INTEGER AUTO_INCREMENT`

#### b) GenerationType.SEQUENCE
```java
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
@SequenceGenerator(name = "user_seq", sequenceName = "USER_SEQ", allocationSize = 1)
```
- Database sequence kullanır
- **Kullanım**: Oracle, PostgreSQL
- **Örnek SQL**: `CREATE SEQUENCE USER_SEQ START WITH 1 INCREMENT BY 1`

#### c) GenerationType.TABLE
```java
@GeneratedValue(strategy = GenerationType.TABLE, generator = "user_gen")
@TableGenerator(name = "user_gen", table = "ID_GEN", 
                pkColumnName = "GEN_NAME", valueColumnName = "GEN_VALUE")
```
- Ayrı bir tablo kullanarak ID üretir
- **Kullanım**: Portable (tüm veritabanları)
- **Performans**: En yavaş

#### d) GenerationType.AUTO
```java
@GeneratedValue(strategy = GenerationType.AUTO)
```
- JPA provider'ın otomatik seçmesini sağlar
- **Kullanım**: Veritabanı bağımsız kod

---

## Column Tanımlamaları

### @Column
```java
@Column(name = "USERNAME",
        nullable = false,
        unique = true,
        length = 50,
        columnDefinition = "VARCHAR(50)",
        insertable = true,
        updatable = true)
private String username;
```

**Tüm Parametreler**:

| Parametre | Tip | Varsayılan | Açıklama |
|-----------|-----|-----------|----------|
| `name` | String | Field adı | Sütun adı |
| `nullable` | boolean | true | NULL değer alabilir mi? |
| `unique` | boolean | false | UNIQUE constraint |
| `length` | int | 255 | String uzunluğu (VARCHAR için) |
| `precision` | int | 0 | Ondalıklı sayılarda toplam basamak |
| `scale` | int | 0 | Ondalıklı sayılarda virgülden sonraki basamak |
| `columnDefinition` | String | - | Tam SQL tipi |
| `insertable` | boolean | true | INSERT sorgularına dahil edilsin mi? |
| `updatable` | boolean | true | UPDATE sorgularına dahil edilsin mi? |

### Veri Tipi Örnekleri

#### String (VARCHAR)
```java
@Column(name = "TITLE", length = 200, columnDefinition = "VARCHAR(200)")
private String title;
```
**SQL**: `TITLE VARCHAR(200)`

#### Integer (INT)
```java
@Column(name = "AGE", columnDefinition = "INTEGER")
private Integer age;
```
**SQL**: `AGE INTEGER`

#### Decimal (Para, GPA)
```java
@Column(name = "PRICE", precision = 10, scale = 2, columnDefinition = "DECIMAL(10,2)")
private BigDecimal price;
```
**SQL**: `PRICE DECIMAL(10,2)` → 99999999.99 max

```java
@Column(name = "GPA", precision = 3, scale = 2, columnDefinition = "DECIMAL(3,2)")
private Double gpa;
```
**SQL**: `GPA DECIMAL(3,2)` → 0.00 - 9.99

#### Boolean
```java
@Column(name = "IS_ACTIVE", columnDefinition = "BOOLEAN")
private Boolean isActive;
```
**SQL**: `IS_ACTIVE BOOLEAN`

#### Date (Tarih)
```java
@Temporal(TemporalType.DATE)
@Column(name = "BIRTH_DATE", columnDefinition = "DATE")
private Date birthDate;
```
**SQL**: `BIRTH_DATE DATE` → 2024-01-15

#### Timestamp (Tarih + Saat)
```java
@Temporal(TemporalType.TIMESTAMP)
@Column(name = "CREATED_AT", columnDefinition = "TIMESTAMP")
private Date createdAt;
```
**SQL**: `CREATED_AT TIMESTAMP` → 2024-01-15 14:30:00

#### Long Text (TEXT/CLOB)
```java
@Lob
@Column(name = "DESCRIPTION", columnDefinition = "TEXT")
private String description;
```
**SQL**: `DESCRIPTION TEXT`

#### Binary Data (BLOB)
```java
@Lob
@Column(name = "PROFILE_PICTURE", columnDefinition = "BLOB")
private byte[] profilePicture;
```
**SQL**: `PROFILE_PICTURE BLOB`

---

## İlişki Annotations

### 1. @OneToOne (Bire-Bir)
```java
// Owning Side (Foreign key sahibi)
@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
@JoinColumn(name = "ADDRESS_ID", unique = true)
private Address address;

// Inverse Side
@OneToOne(mappedBy = "address")
private User user;
```

**Kullanım Senaryoları**:
- User ↔ UserProfile
- Order ↔ Invoice
- Employee ↔ ParkingSpace

**SQL**:
```sql
CREATE TABLE USERS (
    ID INTEGER PRIMARY KEY,
    ADDRESS_ID INTEGER UNIQUE,
    FOREIGN KEY (ADDRESS_ID) REFERENCES ADDRESSES(ID)
);
```

---

### 2. @OneToMany / @ManyToOne (Bire-Çok)

#### @ManyToOne (Çok-Bire)
```java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "DEPARTMENT_ID", nullable = false)
private Department department;
```

#### @OneToMany (Bir-Çok)
```java
@OneToMany(mappedBy = "department", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
private List<Employee> employees = new ArrayList<>();
```

**Kullanım Senaryoları**:
- Department ↔ Employee (1:N)
- Category ↔ Product (1:N)
- Author ↔ Book (1:N)

**SQL**:
```sql
CREATE TABLE EMPLOYEES (
    ID INTEGER PRIMARY KEY,
    NAME VARCHAR(100),
    DEPARTMENT_ID INTEGER NOT NULL,
    FOREIGN KEY (DEPARTMENT_ID) REFERENCES DEPARTMENTS(ID)
);
```

**Tam Örnek**:
```java
// Department.java (One Side)
@Entity
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL)
    private List<Employee> employees = new ArrayList<>();
    
    // Helper method
    public void addEmployee(Employee employee) {
        employees.add(employee);
        employee.setDepartment(this);
    }
}

// Employee.java (Many Side)
@Entity
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "DEPARTMENT_ID")
    private Department department;
}
```

---

### 3. @ManyToMany (Çok-Çok)

#### Basit ManyToMany
```java
// Student.java (Owning Side)
@ManyToMany
@JoinTable(
    name = "STUDENT_COURSE",
    joinColumns = @JoinColumn(name = "STUDENT_ID"),
    inverseJoinColumns = @JoinColumn(name = "COURSE_ID")
)
private List<Course> courses = new ArrayList<>();

// Course.java (Inverse Side)
@ManyToMany(mappedBy = "courses")
private List<Student> students = new ArrayList<>();
```

**SQL**:
```sql
CREATE TABLE STUDENT_COURSE (
    STUDENT_ID INTEGER,
    COURSE_ID INTEGER,
    PRIMARY KEY (STUDENT_ID, COURSE_ID),
    FOREIGN KEY (STUDENT_ID) REFERENCES STUDENTS(ID),
    FOREIGN KEY (COURSE_ID) REFERENCES COURSES(ID)
);
```

#### Join Entity ile ManyToMany (Önerilen)
```java
// Student.java
@OneToMany(mappedBy = "student")
private List<Enrollment> enrollments = new ArrayList<>();

// Course.java
@OneToMany(mappedBy = "course")
private List<Enrollment> enrollments = new ArrayList<>();

// Enrollment.java (Join Entity)
@Entity
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "STUDENT_ID")
    private Student student;
    
    @ManyToOne
    @JoinColumn(name = "COURSE_ID")
    private Course course;
    
    // Ek bilgiler
    private Date enrollmentDate;
    private String semester;
}
```

**Avantajları**:
- Ek bilgi saklanabilir (tarih, not, vb.)
- Daha esnek sorgular
- Cascade kontrolü daha kolay

---

## İleri Seviye Annotations

### 1. @Enumerated
```java
@Enumerated(EnumType.STRING)
@Column(name = "STATUS", length = 20)
private OrderStatus status;

public enum OrderStatus {
    PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED
}
```

**STRING vs ORDINAL**:
```java
// STRING - Enum adını saklar (önerilir)
@Enumerated(EnumType.STRING)  // DB: "PENDING", "PROCESSING"

// ORDINAL - Enum sıra numarasını saklar (tehlikeli)
@Enumerated(EnumType.ORDINAL) // DB: 0, 1, 2 (enum sırası değişirse sorun)
```

---

### 2. @Temporal
```java
// Sadece Tarih
@Temporal(TemporalType.DATE)
@Column(name = "BIRTH_DATE")
private Date birthDate;  // 2024-01-15

// Sadece Saat
@Temporal(TemporalType.TIME)
@Column(name = "START_TIME")
private Date startTime;  // 14:30:00

// Tarih + Saat
@Temporal(TemporalType.TIMESTAMP)
@Column(name = "CREATED_AT")
private Date createdAt;  // 2024-01-15 14:30:00
```

**Java 8+ Alternatifi**:
```java
// LocalDate (DATE)
@Column(name = "BIRTH_DATE")
private LocalDate birthDate;

// LocalTime (TIME)
@Column(name = "START_TIME")
private LocalTime startTime;

// LocalDateTime (TIMESTAMP)
@Column(name = "CREATED_AT")
private LocalDateTime createdAt;
```

---

### 3. @Lob (Large Object)
```java
// CLOB (Character Large Object) - Uzun metin
@Lob
@Column(name = "DESCRIPTION")
private String description;

// BLOB (Binary Large Object) - Dosya/Resim
@Lob
@Column(name = "PROFILE_IMAGE")
private byte[] profileImage;
```

---

### 4. @Transient
```java
@Transient
private String fullName;  // Veritabanına kaydedilmez

public String getFullName() {
    return firstName + " " + lastName;
}
```

**Kullanım**: 
- Hesaplanan alanlar
- Geçici değişkenler
- UI'a özel bilgiler

---

### 5. @Embedded / @Embeddable
```java
// Address.java
@Embeddable
public class Address {
    @Column(name = "STREET")
    private String street;
    
    @Column(name = "CITY")
    private String city;
    
    @Column(name = "ZIP_CODE")
    private String zipCode;
}

// User.java
@Entity
public class User {
    @Id
    private Long id;
    
    @Embedded
    private Address address;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "street", column = @Column(name = "BILLING_STREET")),
        @AttributeOverride(name = "city", column = @Column(name = "BILLING_CITY"))
    })
    private Address billingAddress;
}
```

**SQL**:
```sql
CREATE TABLE USERS (
    ID BIGINT PRIMARY KEY,
    STREET VARCHAR(255),
    CITY VARCHAR(100),
    ZIP_CODE VARCHAR(20),
    BILLING_STREET VARCHAR(255),
    BILLING_CITY VARCHAR(100)
);
```

---

### 6. @Version (Optimistic Locking)
```java
@Version
@Column(name = "VERSION")
private Long version;
```

**Açıklama**:
- Eş zamanlı güncellemeleri kontrol eder
- Her update'te otomatik artar
- Çakışma durumunda `OptimisticLockException` fırlatır

---

### 7. @CreationTimestamp / @UpdateTimestamp
```java
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@CreationTimestamp
@Column(name = "CREATED_AT", updatable = false)
private LocalDateTime createdAt;

@UpdateTimestamp
@Column(name = "UPDATED_AT")
private LocalDateTime updatedAt;
```

---

## Best Practices

### 1. ✅ Serializable Kullan
```java
@Entity
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    // ...
}
```

### 2. ✅ equals() ve hashCode() Override Et
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof User)) return false;
    User user = (User) o;
    return Objects.equals(id, user.id);
}

@Override
public int hashCode() {
    return Objects.hash(id);
}
```

### 3. ✅ Lombok Kullan (Opsiyonel)
```java
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String username;
}
```

### 4. ✅ Lazy Loading Tercih Et
```java
@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
private List<Order> orders;
```

### 5. ✅ Cascade Dikkatli Kullan
```java
// Tehlikeli - Parent silinince tüm children silinir
@OneToMany(cascade = CascadeType.ALL)

// Güvenli - Sadece persist ve merge
@OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
```

### 6. ✅ Bidirectional İlişkilerde Helper Metodlar
```java
public class Department {
    @OneToMany(mappedBy = "department")
    private List<Employee> employees = new ArrayList<>();
    
    public void addEmployee(Employee employee) {
        employees.add(employee);
        employee.setDepartment(this);
    }
    
    public void removeEmployee(Employee employee) {
        employees.remove(employee);
        employee.setDepartment(null);
    }
}
```

---

## Örnekler

### Örnek 1: Blog Sistemi
```java
@Entity
@Table(name = "BLOG_POSTS")
public class BlogPost {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;
    
    @Lob
    @Column(name = "CONTENT", nullable = false)
    private String content;
    
    @Column(name = "SLUG", unique = true, nullable = false)
    private String slug;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS")
    private PostStatus status;
    
    @CreationTimestamp
    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "AUTHOR_ID")
    private Author author;
    
    @ManyToMany
    @JoinTable(
        name = "POST_TAGS",
        joinColumns = @JoinColumn(name = "POST_ID"),
        inverseJoinColumns = @JoinColumn(name = "TAG_ID")
    )
    private Set<Tag> tags = new HashSet<>();
    
    public enum PostStatus {
        DRAFT, PUBLISHED, ARCHIVED
    }
}
```

### Örnek 2: E-Ticaret Sipariş
```java
@Entity
@Table(name = "ORDERS")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "ORDER_NUMBER", unique = true, nullable = false)
    private String orderNumber;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false)
    private Customer customer;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
    
    @Embedded
    private Address shippingAddress;
    
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "street", column = @Column(name = "BILLING_STREET"))
    })
    private Address billingAddress;
    
    @Column(name = "TOTAL_AMOUNT", precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS")
    private OrderStatus status;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ORDER_DATE")
    private Date orderDate;
    
    @Version
    private Long version;
}
```

---

## 🎓 Özet Tablo

| Annotation | Kullanım | Zorunlu |
|------------|----------|---------|
| `@Entity` | Sınıfı entity olarak işaretle | ✅ Evet |
| `@Table` | Tablo adı ve özelliklerini belirt | ❌ Hayır |
| `@Id` | Primary key | ✅ Evet |
| `@GeneratedValue` | Auto-increment stratejisi | ❌ Hayır |
| `@Column` | Sütun özellikleri | ❌ Hayır |
| `@OneToOne` | 1:1 ilişki | ❌ Hayır |
| `@OneToMany` | 1:N ilişki | ❌ Hayır |
| `@ManyToOne` | N:1 ilişki | ❌ Hayır |
| `@ManyToMany` | N:N ilişki | ❌ Hayır |
| `@JoinColumn` | Foreign key sütunu | ❌ Hayır |
| `@JoinTable` | Join tablosu (ManyToMany) | ❌ Hayır |
| `@Enumerated` | Enum tipi | ❌ Hayır |
| `@Temporal` | Tarih tipi | ❌ Hayır |
| `@Lob` | Large object | ❌ Hayır |
| `@Transient` | Veritabanına kaydedilmez | ❌ Hayır |
| `@Embedded` | Embedded nesne | ❌ Hayır |
| `@Version` | Optimistic locking | ❌ Hayır |

---

**Son Güncelleme**: Mart 2026  
**JPA Versiyon**: Jakarta Persistence 3.0+

