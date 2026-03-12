# Öğrenci Otomasyon Sistemi - Entity İlişkileri

## 📊 Entity Diyagramı (ER Diagram)

```
┌─────────────────┐
│   DEPARTMENTS   │
│─────────────────│
│ • id (PK)       │
│ • code          │
│ • name          │
│ • faculty       │
└─────────┬───────┘
          │ 1
          │
          │ N
┌─────────┴───────┬─────────────────┬─────────────────┐
│                 │                 │                 │
┌─────────────────▼┐   ┌───────────▼──────────┐   ┌──▼──────────────┐
│    STUDENTS      │   │     INSTRUCTORS      │   │     COURSES     │
│──────────────────│   │──────────────────────│   │─────────────────│
│ • id (PK)        │   │ • id (PK)            │   │ • id (PK)       │
│ • name           │   │ • title              │   │ • code          │
│ • surname        │   │ • firstName          │   │ • name          │
│ • studentNumber  │   │ • lastName           │   │ • credits       │
│ • email          │   │ • email              │   │ • semester      │
│ • phone          │   │ • phone              │   │ • description   │
│ • birthDate      │   │ • hireDate           │   │ • department_id │
│ • gpa            │   │ • department_id (FK) │   │ • instructor_id │
│ • department_id  │   └──────────────────────┘   └────┬────────────┘
│   (FK)           │                                    │
└────────┬─────────┘                                    │ 1
         │ 1                                            │
         │                                              │
         │ N                                            │ N
    ┌────▼──────────┐                          ┌───────▼────────┐
    │  ENROLLMENTS  │◄─────────────────────────┤                │
    │───────────────│                          └────────────────┘
    │ • id (PK)     │
    │ • student_id  │
    │   (FK)        │
    │ • course_id   │
    │   (FK)        │
    │ • enrollmentDate
    │ • status      │
    │ • semester    │
    │ • academicYear│
    └───────┬───────┘
            │ 1
            │
            │ 1
    ┌───────▼───────┐
    │    GRADES     │
    │───────────────│
    │ • id (PK)     │
    │ • enrollment_id
    │   (FK)        │
    │ • midtermScore│
    │ • finalScore  │
    │ • projectScore│
    │ • totalScore  │
    │ • letterGrade │
    │ • gradedDate  │
    └───────────────┘
```

---

## 🔗 İlişki Detayları

### 1. Department ↔ Student (One-to-Many)
```java
// Department.java
@OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
private List<Student> students;

// Student.java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "DEPARTMENT_ID", nullable = false)
private Department department;
```

**Açıklama**: 
- Bir bölümde birden fazla öğrenci olabilir (1:N)
- Her öğrencinin bir bölümü olmalıdır (zorunlu)
- Foreign Key: `STUDENT.DEPARTMENT_ID → DEPARTMENT.ID`

---

### 2. Department ↔ Instructor (One-to-Many)
```java
// Department.java
@OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
private List<Instructor> instructors;

// Instructor.java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "DEPARTMENT_ID", nullable = false)
private Department department;
```

**Açıklama**: 
- Bir bölümde birden fazla öğretim görevlisi olabilir (1:N)
- Her öğretim görevlisinin bir bölümü olmalıdır (zorunlu)
- Foreign Key: `INSTRUCTOR.DEPARTMENT_ID → DEPARTMENT.ID`

---

### 3. Department ↔ Course (One-to-Many)
```java
// Department.java
@OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
private List<Course> courses;

// Course.java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "DEPARTMENT_ID", nullable = false)
private Department department;
```

**Açıklama**: 
- Bir bölüm birden fazla ders verebilir (1:N)
- Her dersin bir bölümü olmalıdır (zorunlu)
- Foreign Key: `COURSE.DEPARTMENT_ID → DEPARTMENT.ID`

---

### 4. Instructor ↔ Course (One-to-Many)
```java
// Instructor.java
@OneToMany(mappedBy = "instructor", fetch = FetchType.LAZY)
private List<Course> courses;

// Course.java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "INSTRUCTOR_ID")
private Instructor instructor;
```

**Açıklama**: 
- Bir öğretim görevlisinin birden fazla dersi olabilir (1:N)
- Ders henüz bir hocaya atanmamış olabilir (nullable = true)
- Foreign Key: `COURSE.INSTRUCTOR_ID → INSTRUCTOR.ID`

---

### 5. Student ↔ Enrollment (One-to-Many)
```java
// Student.java
@OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
private List<Enrollment> enrollments;

// Enrollment.java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "STUDENT_ID", nullable = false)
private Student student;
```

**Açıklama**: 
- Bir öğrencinin birden fazla ders kaydı olabilir (1:N)
- Cascade: Öğrenci silinirse kayıtları da silinir
- Foreign Key: `ENROLLMENT.STUDENT_ID → STUDENT.ID`

---

### 6. Course ↔ Enrollment (One-to-Many)
```java
// Course.java
@OneToMany(mappedBy = "course", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
private List<Enrollment> enrollments;

// Enrollment.java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "COURSE_ID", nullable = false)
private Course course;
```

**Açıklama**: 
- Bir derse birden fazla öğrenci kayıt olabilir (1:N)
- Student ↔ Course arasındaki Many-to-Many ilişkisi Enrollment ile sağlanır
- Foreign Key: `ENROLLMENT.COURSE_ID → COURSE.ID`

---

### 7. Enrollment ↔ Grade (One-to-One)
```java
// Enrollment.java
@OneToOne(mappedBy = "enrollment", cascade = CascadeType.ALL, 
          orphanRemoval = true, fetch = FetchType.LAZY)
private Grade grade;

// Grade.java
@OneToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "ENROLLMENT_ID", unique = true, nullable = false)
private Enrollment enrollment;
```

**Açıklama**: 
- Bir ders kaydının bir notu olabilir (1:1)
- Cascade: Kayıt silinirse not da silinir
- orphanRemoval: İlişki koparsa not silinir
- Foreign Key: `GRADE.ENROLLMENT_ID → ENROLLMENT.ID`

---

## 📝 Fetch Stratejileri

### EAGER (İvedi Yükleme)
```java
@ManyToOne(fetch = FetchType.EAGER)
```
- Entity çekildiğinde ilişkili veriler **otomatik** yüklenir
- Kullanıldığı yerler: ManyToOne, OneToOne (sık kullanılan ilişkiler)

### LAZY (Tembel Yükleme)
```java
@OneToMany(fetch = FetchType.LAZY)
```
- İlişkili veriler **sadece talep edildiğinde** yüklenir
- Kullanıldığı yerler: OneToMany, ManyToMany (büyük koleksiyonlar)

---

## 🔄 Cascade Tipleri

### CascadeType.ALL
```java
@OneToMany(cascade = CascadeType.ALL)
```
Tüm işlemler (persist, merge, remove, refresh, detach) cascade edilir

### CascadeType.PERSIST
Sadece persist işlemi cascade edilir

### CascadeType.MERGE
Sadece merge işlemi cascade edilir

### CascadeType.REMOVE
Sadece remove işlemi cascade edilir

---

## 🎯 Örnek Kullanım Senaryoları

### 1. Yeni Bölüm ve Öğrenci Ekleme
```java
// Bölüm oluştur
Department cse = new Department("CSE", "Computer Engineering", "Engineering Faculty");
em.persist(cse);

// Öğrenci oluştur ve bölüme ata
Student student = new Student(0, "Ali", "Veli", "2024001", cse, "ali@okul.edu.tr");
em.persist(student);
```

### 2. Öğrenci Derse Kayıt Etme
```java
// Öğrenci ve dersi bul
Student student = em.find(Student.class, 1);
Course course = em.find(Course.class, 10);

// Kayıt oluştur
Enrollment enrollment = new Enrollment(student, course, "Güz", "2023-2024");
em.persist(enrollment);

// Öğrencinin kayıt listesine ekle
student.getEnrollments().add(enrollment);
```

### 3. Not Girişi
```java
// Kayıt bul
Enrollment enrollment = em.find(Enrollment.class, 50);

// Not oluştur
Grade grade = new Grade(enrollment);
grade.setMidtermScore(75.0);
grade.setFinalScore(82.0);
grade.setProjectScore(90.0);
grade.calculateTotalScore(); // Toplam notu hesapla

em.persist(grade);
```

### 4. Bölümün Tüm Öğrencilerini Listele
```java
Department dept = em.find(Department.class, 1);
List<Student> students = dept.getStudents(); // LAZY - şimdi yüklenir

for (Student student : students) {
    System.out.println(student.getName() + " - " + student.getGpa());
}
```

### 5. Öğrencinin Not Ortalamasını Hesapla (GPA)
```java
Student student = em.find(Student.class, 1);
List<Enrollment> enrollments = student.getEnrollments();

double totalGradePoints = 0.0;
int totalCredits = 0;

for (Enrollment enrollment : enrollments) {
    if (enrollment.getGrade() != null && enrollment.getGrade().isPassed()) {
        Grade grade = enrollment.getGrade();
        int credits = enrollment.getCourse().getCredits();
        
        totalGradePoints += grade.getLetterGrade().getGradePoint() * credits;
        totalCredits += credits;
    }
}

double gpa = totalGradePoints / totalCredits;
student.setGpa(gpa);
em.merge(student);
```

---

## 🔍 JPQL Sorgu Örnekleri

### Bir bölümdeki tüm öğrenciler
```java
TypedQuery<Student> query = em.createQuery(
    "SELECT s FROM Student s WHERE s.department.code = :deptCode", 
    Student.class);
query.setParameter("deptCode", "CSE");
List<Student> students = query.getResultList();
```

### Bir dersi alan öğrenciler
```java
TypedQuery<Student> query = em.createQuery(
    "SELECT e.student FROM Enrollment e WHERE e.course.code = :courseCode", 
    Student.class);
query.setParameter("courseCode", "BLM101");
```

### GPA'sı belirli bir değerin üstünde olan öğrenciler
```java
TypedQuery<Student> query = em.createQuery(
    "SELECT s FROM Student s WHERE s.gpa >= :minGpa ORDER BY s.gpa DESC", 
    Student.class);
query.setParameter("minGpa", 3.0);
```

### Bir öğretim görevlisinin verdiği dersler
```java
TypedQuery<Course> query = em.createQuery(
    "SELECT c FROM Course c WHERE c.instructor.id = :instructorId", 
    Course.class);
query.setParameter("instructorId", 5);
```

### Belirli bir dönemdeki kayıtlar
```java
TypedQuery<Enrollment> query = em.createQuery(
    "SELECT e FROM Enrollment e WHERE e.semester = :semester AND e.academicYear = :year", 
    Enrollment.class);
query.setParameter("semester", "Güz");
query.setParameter("year", "2023-2024");
```

---

## ✅ Entity Özeti

| Entity | Primary Key | Foreign Keys | İlişkiler |
|--------|-------------|--------------|-----------|
| **Department** | id | - | Student, Course, Instructor (1:N) |
| **Student** | id | department_id | Department (N:1), Enrollment (1:N) |
| **Instructor** | id | department_id | Department (N:1), Course (1:N) |
| **Course** | id | department_id, instructor_id | Department (N:1), Instructor (N:1), Enrollment (1:N) |
| **Enrollment** | id | student_id, course_id | Student (N:1), Course (N:1), Grade (1:1) |
| **Grade** | id | enrollment_id | Enrollment (1:1) |

---

**Toplam Entity Sayısı**: 6  
**Toplam İlişki Sayısı**: 7  
**Many-to-Many İlişki**: Student ↔ Course (Enrollment üzerinden)


