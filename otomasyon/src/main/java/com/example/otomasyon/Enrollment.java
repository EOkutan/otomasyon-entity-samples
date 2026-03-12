package com.example.otomasyon;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * Enrollment - Ders Kayıt Entity Sınıfı
 *
 * Bu entity, öğrencilerin derslere kayıt işlemlerini temsil eder.
 * Student ve Course arasındaki Many-to-Many ilişkisini sağlar.
 *
 * İLİŞKİLER:
 * - ManyToOne → Student (Bir öğrencinin birden fazla ders kaydı olabilir)
 * - ManyToOne → Course (Bir derse birden fazla öğrenci kayıt olabilir)
 * - OneToOne → Grade (Bir ders kaydının bir notu olabilir)
 *
 * OLUŞTURULACAK SQL:
 * CREATE TABLE ENROLLMENTS (
 *     ID INTEGER NOT NULL AUTO_INCREMENT PRIMARY KEY,
 *     STUDENT_ID INTEGER NOT NULL,
 *     COURSE_ID INTEGER NOT NULL,
 *     ENROLLMENT_DATE TIMESTAMP NOT NULL,
 *     STATUS VARCHAR(20) NOT NULL,
 *     SEMESTER VARCHAR(20),
 *     ACADEMIC_YEAR VARCHAR(10),
 *     FOREIGN KEY (STUDENT_ID) REFERENCES STUDENTS(ID),
 *     FOREIGN KEY (COURSE_ID) REFERENCES COURSES(ID),
 *     UNIQUE (STUDENT_ID, COURSE_ID, SEMESTER, ACADEMIC_YEAR)
 * );
 */
@Entity
@Table(name = "ENROLLMENTS")
public class Enrollment implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", columnDefinition = "INTEGER")
    private int id;

    /**
     * ManyToOne İlişki - Kayıt Yapan Öğrenci
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "STUDENT_ID", nullable = false, columnDefinition = "INTEGER")
    private Student student;

    /**
     * ManyToOne İlişki - Kayıt Olunan Ders
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "COURSE_ID", nullable = false, columnDefinition = "INTEGER")
    private Course course;

    /**
     * Kayıt Tarihi
     */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENROLLMENT_DATE", nullable = false, columnDefinition = "TIMESTAMP")
    private Date enrollmentDate;

    /**
     * Kayıt Durumu (Enum)
     *
     * @Enumerated(EnumType.STRING): Enum değerini string olarak saklar
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20, columnDefinition = "VARCHAR(20)")
    private EnrollmentStatus status;

    /**
     * Dönem (Güz, Bahar, Yaz)
     */
    @Column(name = "SEMESTER", length = 20, columnDefinition = "VARCHAR(20)")
    private String semester;

    /**
     * Akademik Yıl (örn: 2023-2024)
     */
    @Column(name = "ACADEMIC_YEAR", length = 10, columnDefinition = "VARCHAR(10)")
    private String academicYear;

    /**
     * OneToOne İlişki - Ders Notu
     *
     * cascade = ALL: Enrollment silinirse Grade de silinir
     * orphanRemoval = true: Grade ilişkisi koparsa silinir
     */
    @OneToOne(mappedBy = "enrollment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Grade grade;

    // ========== ENUM: Enrollment Status ==========

    /**
     * Kayıt Durumları
     */
    public enum EnrollmentStatus {
        ACTIVE("Aktif"),           // Aktif kayıt
        DROPPED("Bırakıldı"),      // Ders bırakıldı
        COMPLETED("Tamamlandı"),   // Ders tamamlandı
        FAILED("Başarısız");       // Ders başarısız

        private final String displayName;

        EnrollmentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // ========== CONSTRUCTORS ==========

    public Enrollment() {
        this.enrollmentDate = new Date(); // Varsayılan: Şimdi
        this.status = EnrollmentStatus.ACTIVE; // Varsayılan: Aktif
    }

    public Enrollment(Student student, Course course, String semester, String academicYear) {
        this();
        this.student = student;
        this.course = course;
        this.semester = semester;
        this.academicYear = academicYear;
    }

    // ========== GETTERS & SETTERS ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Date getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(Date enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Grade getGrade() {
        return grade;
    }

    public void setGrade(Grade grade) {
        this.grade = grade;
    }

    @Override
    public String toString() {
        return "Enrollment{" +
                "id=" + id +
                ", student=" + (student != null ? student.getName() : "null") +
                ", course=" + (course != null ? course.getName() : "null") +
                ", status=" + status +
                ", semester='" + semester + '\'' +
                ", academicYear='" + academicYear + '\'' +
                '}';
    }
}

