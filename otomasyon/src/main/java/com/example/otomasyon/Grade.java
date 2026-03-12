package com.example.otomasyon;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * Grade - Not Entity Sınıfı
 *
 * Bu entity, öğrencilerin aldıkları derslerin notlarını temsil eder.
 *
 * İLİŞKİLER:
 * - OneToOne → Enrollment (Bir kayda bir not)
 *
 * OLUŞTURULACAK SQL:
 * CREATE TABLE GRADES (
 *     ID INTEGER NOT NULL AUTO_INCREMENT PRIMARY KEY,
 *     ENROLLMENT_ID INTEGER NOT NULL UNIQUE,
 *     MIDTERM_SCORE DECIMAL(5,2),
 *     FINAL_SCORE DECIMAL(5,2),
 *     PROJECT_SCORE DECIMAL(5,2),
 *     TOTAL_SCORE DECIMAL(5,2),
 *     LETTER_GRADE VARCHAR(2),
 *     GRADED_DATE TIMESTAMP,
 *     COMMENTS TEXT,
 *     FOREIGN KEY (ENROLLMENT_ID) REFERENCES ENROLLMENTS(ID)
 * );
 */
@Entity
@Table(name = "GRADES")
public class Grade implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", columnDefinition = "INTEGER")
    private int id;

    /**
     * OneToOne İlişki - Ders Kaydı
     *
     * @JoinColumn: Foreign key
     * unique = true: Her enrollment için bir grade
     */
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ENROLLMENT_ID", unique = true, nullable = false, columnDefinition = "INTEGER")
    private Enrollment enrollment;

    /**
     * Vize Notu
     * @Column(precision, scale): DECIMAL(5,2) → 0.00 - 999.99 arası
     */
    @Column(name = "MIDTERM_SCORE", precision = 5, scale = 2, columnDefinition = "DECIMAL(5,2)")
    private Double midtermScore;

    /**
     * Final Notu
     */
    @Column(name = "FINAL_SCORE", precision = 5, scale = 2, columnDefinition = "DECIMAL(5,2)")
    private Double finalScore;

    /**
     * Proje Notu
     */
    @Column(name = "PROJECT_SCORE", precision = 5, scale = 2, columnDefinition = "DECIMAL(5,2)")
    private Double projectScore;

    /**
     * Toplam Not (Hesaplanan)
     */
    @Column(name = "TOTAL_SCORE", precision = 5, scale = 2, columnDefinition = "DECIMAL(5,2)")
    private Double totalScore;

    /**
     * Harf Notu (AA, BA, BB, CB, CC, DC, DD, FD, FF)
     *
     * @Enumerated: Enum tipini string olarak sakla
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "LETTER_GRADE", length = 2, columnDefinition = "VARCHAR(2)")
    private LetterGrade letterGrade;

    /**
     * Notlandırma Tarihi
     */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "GRADED_DATE", columnDefinition = "TIMESTAMP")
    private Date gradedDate;

    /**
     * Öğretmen Yorumu
     * @Lob: Large Object - Uzun metin
     */
    @Lob
    @Column(name = "COMMENTS", columnDefinition = "TEXT")
    private String comments;

    // ========== ENUM: Letter Grade ==========

    /**
     * Harf Notları ve Karşılık Gelen Katsayılar
     */
    public enum LetterGrade {
        AA(4.0, "Mükemmel"),
        BA(3.5, "Pekiyi"),
        BB(3.0, "İyi"),
        CB(2.5, "Orta Üstü"),
        CC(2.0, "Orta"),
        DC(1.5, "Ortanın Altı"),
        DD(1.0, "Geçer"),
        FD(0.5, "Başarısız (Devam)"),
        FF(0.0, "Başarısız");

        private final double gradePoint;
        private final String description;

        LetterGrade(double gradePoint, String description) {
            this.gradePoint = gradePoint;
            this.description = description;
        }

        public double getGradePoint() {
            return gradePoint;
        }

        public String getDescription() {
            return description;
        }

        /**
         * Sayısal notu harf notuna çevir
         */
        public static LetterGrade fromScore(double score) {
            if (score >= 90) return AA;
            if (score >= 85) return BA;
            if (score >= 80) return BB;
            if (score >= 70) return CB;
            if (score >= 60) return CC;
            if (score >= 55) return DC;
            if (score >= 50) return DD;
            if (score >= 40) return FD;
            return FF;
        }
    }

    // ========== CONSTRUCTORS ==========

    public Grade() {
    }

    public Grade(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    // ========== GETTERS & SETTERS ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Enrollment getEnrollment() {
        return enrollment;
    }

    public void setEnrollment(Enrollment enrollment) {
        this.enrollment = enrollment;
    }

    public Double getMidtermScore() {
        return midtermScore;
    }

    public void setMidtermScore(Double midtermScore) {
        this.midtermScore = midtermScore;
        calculateTotalScore();
    }

    public Double getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(Double finalScore) {
        this.finalScore = finalScore;
        calculateTotalScore();
    }

    public Double getProjectScore() {
        return projectScore;
    }

    public void setProjectScore(Double projectScore) {
        this.projectScore = projectScore;
        calculateTotalScore();
    }

    public Double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(Double totalScore) {
        this.totalScore = totalScore;
    }

    public LetterGrade getLetterGrade() {
        return letterGrade;
    }

    public void setLetterGrade(LetterGrade letterGrade) {
        this.letterGrade = letterGrade;
    }

    public Date getGradedDate() {
        return gradedDate;
    }

    public void setGradedDate(Date gradedDate) {
        this.gradedDate = gradedDate;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    // ========== UTILITY METHODS ==========

    /**
     * Toplam notu hesapla
     * Formül: Vize 30% + Final 50% + Proje 20%
     */
    public void calculateTotalScore() {
        double midterm = (midtermScore != null) ? midtermScore : 0.0;
        double finalExam = (finalScore != null) ? finalScore : 0.0;
        double project = (projectScore != null) ? projectScore : 0.0;

        this.totalScore = (midterm * 0.30) + (finalExam * 0.50) + (project * 0.20);
        this.letterGrade = LetterGrade.fromScore(this.totalScore);
        this.gradedDate = new Date();
    }

    /**
     * Dersten geçti mi?
     */
    public boolean isPassed() {
        return letterGrade != null &&
               letterGrade != LetterGrade.FD &&
               letterGrade != LetterGrade.FF;
    }

    @Override
    public String toString() {
        return "Grade{" +
                "id=" + id +
                ", midtermScore=" + midtermScore +
                ", finalScore=" + finalScore +
                ", projectScore=" + projectScore +
                ", totalScore=" + totalScore +
                ", letterGrade=" + letterGrade +
                ", passed=" + isPassed() +
                '}';
    }
}

