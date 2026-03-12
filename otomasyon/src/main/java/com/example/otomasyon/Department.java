package com.example.otomasyon;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Department - Bölüm Entity Sınıfı
 *
 * Bu entity, üniversitedeki bölümleri temsil eder.
 *
 * İLİŞKİLER:
 * - OneToMany → Student (Bir bölümde birden fazla öğrenci olabilir)
 * - OneToMany → Course (Bir bölüm birden fazla ders verebilir)
 * - OneToMany → Instructor (Bir bölümde birden fazla öğretim görevlisi olabilir)
 *
 * OLUŞTURULACAK SQL:
 * CREATE TABLE DEPARTMENTS (
 *     ID INTEGER NOT NULL AUTO_INCREMENT PRIMARY KEY,
 *     CODE VARCHAR(10) NOT NULL UNIQUE,
 *     NAME VARCHAR(100) NOT NULL,
 *     FACULTY VARCHAR(100) NOT NULL,
 *     ESTABLISHED_YEAR INTEGER,
 *     HEAD_OF_DEPARTMENT VARCHAR(100)
 * );
 */
@Entity
@Table(name = "DEPARTMENTS")
public class Department implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", columnDefinition = "INTEGER")
    private int id;

    /**
     * Bölüm Kodu (örn: BLM, EEE, MAK)
     * UNIQUE constraint
     */
    @Column(name = "CODE", unique = true, nullable = false, length = 10, columnDefinition = "VARCHAR(10)")
    private String code;

    /**
     * Bölüm Adı
     */
    @Column(name = "NAME", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String name;

    /**
     * Fakülte Adı
     */
    @Column(name = "FACULTY", nullable = false, length = 100, columnDefinition = "VARCHAR(100)")
    private String faculty;

    /**
     * Kuruluş Yılı
     */
    @Column(name = "ESTABLISHED_YEAR", columnDefinition = "INTEGER")
    private Integer establishedYear;

    /**
     * Bölüm Başkanı
     */
    @Column(name = "HEAD_OF_DEPARTMENT", length = 100, columnDefinition = "VARCHAR(100)")
    private String headOfDepartment;

    /**
     * OneToMany İlişki - Bölümdeki Öğrenciler
     *
     * mappedBy: Student entity'sindeki "department" field'ı ile eşleşir
     * cascade: Bölüm silindiğinde öğrenciler silinmez (CascadeType yok)
     * fetch: LAZY - Öğrenciler sadece talep edildiğinde yüklenir
     */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private List<Student> students = new ArrayList<>();

    /**
     * OneToMany İlişki - Bölümün Dersleri
     */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private List<Course> courses = new ArrayList<>();

    /**
     * OneToMany İlişki - Bölümün Öğretim Görevlileri
     */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private List<Instructor> instructors = new ArrayList<>();

    // ========== CONSTRUCTORS ==========

    public Department() {
    }

    public Department(String code, String name, String faculty) {
        this.code = code;
        this.name = name;
        this.faculty = faculty;
    }

    // ========== GETTERS & SETTERS ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public Integer getEstablishedYear() {
        return establishedYear;
    }

    public void setEstablishedYear(Integer establishedYear) {
        this.establishedYear = establishedYear;
    }

    public String getHeadOfDepartment() {
        return headOfDepartment;
    }

    public void setHeadOfDepartment(String headOfDepartment) {
        this.headOfDepartment = headOfDepartment;
    }

    public List<Student> getStudents() {
        return students;
    }

    public void setStudents(List<Student> students) {
        this.students = students;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }

    public List<Instructor> getInstructors() {
        return instructors;
    }

    public void setInstructors(List<Instructor> instructors) {
        this.instructors = instructors;
    }

    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", faculty='" + faculty + '\'' +
                '}';
    }
}

