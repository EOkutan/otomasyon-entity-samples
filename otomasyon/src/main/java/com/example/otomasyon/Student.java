package com.example.otomasyon;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Student - JPA Entity Sınıfı - Eğitim Projesi
 *
 * Bu sınıf, Jakarta Persistence API (JPA) anotasyonları kullanarak
 * veritabanında STUDENTS tablosuna eşlenir.
 *
 * JPA ANNOTATIONS AÇIKLAMASI:
 * ================================
 *
 * @Entity
 *   - Bu sınıfın bir JPA entity olduğunu belirtir
 *   - EclipseLink tarafından yönetilecek bir Java nesnesidir
 *   - Veritabanı tablosuyla eşlenir
 *
 * @Table(name = "STUDENTS")
 *   - Entity'nin eşlendiği tablo adını belirtir
 *   - Belirtilmezse sınıf adı kullanılır (Student -> STUDENT)
 *
 * @Id
 *   - Primary key alanını işaretler
 *   - Her entity için benzersiz tanımlayıcı
 *
 * @GeneratedValue(strategy = GenerationType.IDENTITY)
 *   - ID'nin otomatik olarak üretileceğini belirtir
 *   - IDENTITY: Veritabanı tarafından auto-increment (H2, MySQL, PostgreSQL)
 *
 * @Column(...)
 *   - Entity özelliğini tablo sütunuyla eşler
 *   - name: Sütun adı
 *   - nullable: null değer alabilir mi?
 *   - length: String sütunlarının uzunluğu
 *   - unique: Benzersiz değer (UNIQUE constraint)
 *   - columnDefinition: Veritabanında oluşturulacak tam SQL tipi
 *
 * VERİTABANI TİPLERİ:
 * - INTEGER: Tamsayı değerler (ID için)
 * - VARCHAR(n): Değişken uzunlukta karakter dizisi
 * - TEXT: Uzun metin değerler
 *
 * OLUŞTURULACAK SQL TABLOSU:
 * ===========================
 * CREATE TABLE STUDENTS (
 *     ID INTEGER NOT NULL AUTO_INCREMENT PRIMARY KEY,
 *     NAME VARCHAR(100) NOT NULL,
 *     SURNAME VARCHAR(100) NOT NULL,
 *     STUDENT_NUMBER VARCHAR(20) NOT NULL UNIQUE,
 *     DEPARTMENT VARCHAR(100) NOT NULL,
 *     EMAIL VARCHAR(100) NOT NULL
 * );
 *
 */
@Entity
@Table(name = "STUDENTS")
public class Student implements Serializable {

    // ========== PRIMARY KEY ==========
    /**
     * Primary Key - Otomatik artan tamsayı
     * Veritabanı tipi: INTEGER
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", columnDefinition = "INTEGER")
    private int id;

    // ========== VERI ALANLARI ==========

    /**
     * Öğrenci Adı
     * Veritabanı tipi: VARCHAR(100)
     * NOT NULL constraint
     */
    @Column(name = "NAME", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String name;

    /**
     * Öğrenci Soyadı
     * Veritabanı tipi: VARCHAR(100)
     * NOT NULL constraint
     */
    @Column(name = "SURNAME", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String surname;

    /**
     * Öğrenci Numarası
     * Veritabanı tipi: VARCHAR(20)
     * UNIQUE ve NOT NULL constraint
     * Aynı öğrenci numarası iki kez olamaz
     */
    @Column(name = "STUDENT_NUMBER", unique = true, nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
    private String studentNumber;

    /**
     * E-posta Adresi
     * Veritabanı tipi: VARCHAR(100)
     * NOT NULL constraint
     */
    @Column(name = "EMAIL", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String email;

    /**
     * Telefon Numarası
     * Veritabanı tipi: VARCHAR(20)
     */
    @Column(name = "PHONE", length = 20, columnDefinition = "VARCHAR(20)")
    private String phone;

    /**
     * Doğum Tarihi
     * @Temporal: Tarih tipini belirtir
     */
    @Temporal(TemporalType.DATE)
    @Column(name = "BIRTH_DATE", columnDefinition = "DATE")
    private Date birthDate;

    /**
     * Kayıt Tarihi
     * @Temporal: Tarih + Saat bilgisi
     */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENROLLMENT_DATE", columnDefinition = "TIMESTAMP")
    private Date enrollmentDate;

    /**
     * GPA (Genel Not Ortalaması)
     * @Column(precision, scale): Ondalıklı sayı tanımı
     * precision = 3: Toplam 3 basamak
     * scale = 2: Virgülden sonra 2 basamak
     * Örnek: 3.85
     */
    @Column(name = "GPA", precision = 3, scale = 2, columnDefinition = "DECIMAL(3,2)")
    private Double gpa;


    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "DEPARTMENT_ID", nullable = false, columnDefinition = "INTEGER")
    private Department department;



    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Enrollment> enrollments = new ArrayList<>();

    // ========== CONSTRUCTORS ==========

    /**
     * Boş Constructor (No-arg)
     * JPA tarafından reflection kullanarak entity oluştururken gerekli
     */
    public Student() {
    }

    /**
     * Parametreli Constructor
     * @param id Öğrenci ID'si (0 ise otomatik üretilecek)
     * @param name Adı
     * @param surname Soyadı
     * @param studentNumber Öğrenci numarası
     * @param department Bölüm
     * @param email E-posta adresi
     */
    public Student(int id, String name, String surname, String studentNumber, Department department, String email) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.studentNumber = studentNumber;
        this.department = department;
        this.email = email;
    }

    // ========== GETTERS ve SETTERS ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getStudentNumber() {
        return studentNumber;
    }

    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public Date getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(Date enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public Double getGpa() {
        return gpa;
    }

    public void setGpa(Double gpa) {
        this.gpa = gpa;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments;
    }

    // ========== UTILITY METHODS ==========

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", surname='" + surname + '\'' +
                ", studentNumber='" + studentNumber + '\'' +
                ", department='" + department + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
