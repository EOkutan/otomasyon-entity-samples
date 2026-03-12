package com.example.otomasyon;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Course - Ders Entity Sınıfı
 *
 * Bu entity, üniversitedeki dersleri temsil eder.
 *
 * İLİŞKİLER:
 * - ManyToOne → Department (Bir ders bir bölüme aittir)
 * - ManyToOne → Instructor (Bir dersin bir hocası vardır)
 * - OneToMany → Enrollment (Bir derse birden fazla öğrenci kayıt olabilir)
 *
 * OLUŞTURULACAK SQL:
 * CREATE TABLE COURSES (
 *     ID INTEGER NOT NULL AUTO_INCREMENT PRIMARY KEY,
 *     CODE VARCHAR(20) NOT NULL UNIQUE,
 *     NAME VARCHAR(150) NOT NULL,
 *     CREDITS INTEGER NOT NULL,
 *     SEMESTER INTEGER,
 *     DESCRIPTION TEXT,
 *     DEPARTMENT_ID INTEGER,
 *     INSTRUCTOR_ID INTEGER,
 *     FOREIGN KEY (DEPARTMENT_ID) REFERENCES DEPARTMENTS(ID),
 *     FOREIGN KEY (INSTRUCTOR_ID) REFERENCES INSTRUCTORS(ID)
 * );
 */
@Entity
@Table(name = "COURSES")
public class Course implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", columnDefinition = "INTEGER")
    private int id;

    /**
     * Ders Kodu (örn: BLM101, MAT201)
     * UNIQUE constraint
     */
    @Column(name = "CODE", unique = true, nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
    private String code;

    /**
     * Ders Adı
     */
    @Column(name = "NAME", nullable = false, length = 150, columnDefinition = "VARCHAR(150)")
    private String name;

    /**
     * Kredi Sayısı
     */
    @Column(name = "CREDITS", nullable = false, columnDefinition = "INTEGER")
    private int credits;

    /**
     * Dönem (1-8 arası)
     */
    @Column(name = "SEMESTER", columnDefinition = "INTEGER")
    private Integer semester;

    /**
     * Ders Açıklaması
     * @Lob: Large Object - Uzun metin için
     */
    @Lob
    @Column(name = "DESCRIPTION", columnDefinition = "TEXT")
    private String description;

    /**
     * ManyToOne İlişki - Dersin Bölümü
     *
     * @JoinColumn: Foreign key sütun adı
     * nullable = false: Her dersin bir bölümü olmalı
     * fetch = EAGER: Ders çekildiğinde bölüm bilgisi de otomatik gelir
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "DEPARTMENT_ID", nullable = false, columnDefinition = "INTEGER")
    private Department department;

    /**
     * ManyToOne İlişki - Dersin Öğretim Görevlisi
     *
     * nullable = true: Ders henüz bir hocaya atanmamış olabilir
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "INSTRUCTOR_ID", columnDefinition = "INTEGER")
    private Instructor instructor;

    /**
     * OneToMany İlişki - Derse Kayıtlı Öğrenciler
     */
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Enrollment> enrollments = new ArrayList<>();

    // ========== CONSTRUCTORS ==========

    public Course() {
    }

    public Course(String code, String name, int credits, Department department) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.department = department;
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

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments;
    }

    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", credits=" + credits +
                ", semester=" + semester +
                '}';
    }
}

