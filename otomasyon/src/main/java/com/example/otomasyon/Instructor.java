package com.example.otomasyon;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Instructor - Öğretim Görevlisi Entity Sınıfı
 *
 * Bu entity, üniversitedeki öğretim görevlilerini temsil eder.
 *
 * İLİŞKİLER:
 * - ManyToOne → Department (Bir öğretim görevlisi bir bölüme aittir)
 * - OneToMany → Course (Bir öğretim görevlisinin birden fazla dersi olabilir)
 *
 * OLUŞTURULACAK SQL:
 * CREATE TABLE INSTRUCTORS (
 *     ID INTEGER NOT NULL AUTO_INCREMENT PRIMARY KEY,
 *     TITLE VARCHAR(50) NOT NULL,
 *     FIRST_NAME VARCHAR(100) NOT NULL,
 *     LAST_NAME VARCHAR(100) NOT NULL,
 *     EMAIL VARCHAR(100) NOT NULL UNIQUE,
 *     PHONE VARCHAR(20),
 *     OFFICE_NUMBER VARCHAR(50),
 *     HIRE_DATE DATE,
 *     DEPARTMENT_ID INTEGER,
 *     FOREIGN KEY (DEPARTMENT_ID) REFERENCES DEPARTMENTS(ID)
 * );
 */
@Entity
@Table(name = "INSTRUCTORS")
public class Instructor implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", columnDefinition = "INTEGER")
    private int id;

    /**
     * Unvan (Prof., Doç., Dr., Öğr. Gör.)
     *
     * @Enumerated: Enum tipini veritabanında nasıl saklayacağımızı belirtir
     * EnumType.STRING: Enum'un adını string olarak saklar (önerilir)
     * EnumType.ORDINAL: Enum'un sıra numarasını saklar (0,1,2...)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "TITLE", nullable = false, length = 50, columnDefinition = "VARCHAR(50)")
    private AcademicTitle title;

    /**
     * Ad
     */
    @Column(name = "FIRST_NAME", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String firstName;

    /**
     * Soyad
     */
    @Column(name = "LAST_NAME", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String lastName;

    /**
     * E-posta (UNIQUE)
     */
    @Column(name = "EMAIL", unique = true, nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String email;

    /**
     * Telefon
     */
    @Column(name = "PHONE", length = 20, columnDefinition = "VARCHAR(20)")
    private String phone;

    /**
     * Ofis Numarası
     */
    @Column(name = "OFFICE_NUMBER", length = 50, columnDefinition = "VARCHAR(50)")
    private String officeNumber;

    /**
     * İşe Giriş Tarihi
     *
     * @Temporal: Tarih/Saat tipini belirtir
     * TemporalType.DATE: Sadece tarih (2024-01-15)
     * TemporalType.TIME: Sadece saat (14:30:00)
     * TemporalType.TIMESTAMP: Tarih + Saat (2024-01-15 14:30:00)
     */
    @Temporal(TemporalType.DATE)
    @Column(name = "HIRE_DATE", columnDefinition = "DATE")
    private Date hireDate;

    /**
     * ManyToOne İlişki - Öğretim Görevlisinin Bölümü
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "DEPARTMENT_ID", nullable = false, columnDefinition = "INTEGER")
    private Department department;

    /**
     * OneToMany İlişki - Öğretim Görevlisinin Verdiği Dersler
     */
    @OneToMany(mappedBy = "instructor", fetch = FetchType.LAZY)
    private List<Course> courses = new ArrayList<>();

    // ========== ENUM: Academic Title ==========

    /**
     * Akademik Unvanlar
     */
    public enum AcademicTitle {
        PROFESSOR("Prof. Dr."),
        ASSOCIATE_PROFESSOR("Doç. Dr."),
        ASSISTANT_PROFESSOR("Dr. Öğr. Üyesi"),
        LECTURER("Öğr. Gör."),
        RESEARCH_ASSISTANT("Arş. Gör.");

        private final String displayName;

        AcademicTitle(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ========== CONSTRUCTORS ==========

    public Instructor() {
    }

    public Instructor(AcademicTitle title, String firstName, String lastName, String email, Department department) {
        this.title = title;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.department = department;
    }

    // ========== GETTERS & SETTERS ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public AcademicTitle getTitle() {
        return title;
    }

    public void setTitle(AcademicTitle title) {
        this.title = title;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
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

    public String getOfficeNumber() {
        return officeNumber;
    }

    public void setOfficeNumber(String officeNumber) {
        this.officeNumber = officeNumber;
    }

    public Date getHireDate() {
        return hireDate;
    }

    public void setHireDate(Date hireDate) {
        this.hireDate = hireDate;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }

    /**
     * Tam isim (Unvan + Ad + Soyad)
     */
    public String getFullName() {
        return title.getDisplayName() + " " + firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return "Instructor{" +
                "id=" + id +
                ", title=" + title +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}

