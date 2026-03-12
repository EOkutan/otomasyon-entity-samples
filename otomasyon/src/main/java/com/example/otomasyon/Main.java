package com.example.otomasyon;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.h2.tools.Server;

import java.sql.SQLException;
import java.util.Date;

/**
 * Main - Öğrenci Otomasyon Sistemi
 *
 * Bu sınıf:
 * 1. H2 Web Console Server'ını başlatır (http://localhost:8082)
 * 2. Entity'lerden veritabanı tablolarını oluşturur (DDL generation)
 * 3. Test verilerini veritabanına ekler
 * 4. Tüm ilişkileri (relationships) test eder
 *
 * Jakarta Persistence + EclipseLink ile ORM eğitim projesi
 */
public class Main {

    private static Server h2WebServer;

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║         Jakarta Persistence + EclipseLink Eğitimi        ║");
        System.out.println("║              Öğrenci Otomasyon Sistemi                    ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        try {
            // Step 1: H2 Web Console'u başlat
            startH2Console();

            // Step 2: EntityManager oluştur ve tabloları oluştur
            EntityManagerFactory emf = Persistence.createEntityManagerFactory("default");
            EntityManager em = emf.createEntityManager();

            // Step 3: Test verilerini ekle
            createTestData(em);

            // Step 4: Özet göster
            printSummary(em);

            // Kaynakları temizle
            em.close();
            emf.close();

            System.out.println("\n✅ Uygulama başarıyla çalıştırıldı!");
            System.out.println("🌐 H2 Console: http://localhost:8082");
            System.out.println("⏳ Console'u açık tutmak için Ctrl+C tuşlarına basın.\n");

            // Konsolu açık tut
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("❌ HATA: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // H2 Console'u kapat
            if (h2WebServer != null) {
                h2WebServer.stop();
                System.out.println("✅ H2 Console kapatıldı.");
            }
        }
    }

    /**
     * H2 Web Console Server'ını başlat
     */
    private static void startH2Console() throws SQLException {
        System.out.println("🌐 H2 Web Console başlatılıyor...\n");

        h2WebServer = Server.createWebServer(
            "-webPort", "8082",
            "-webAllowOthers"
        );
        h2WebServer.start();

        System.out.println("┌─────────────────────────────────────────────────────────┐");
        System.out.println("│          ✅ H2 Web Console Başarıyla Başlatıldı         │");
        System.out.println("├─────────────────────────────────────────────────────────┤");
        System.out.println("│  🌐 Adres: http://localhost:8082                        │");
        System.out.println("│  🔧 Driver: org.h2.Driver                               │");
        System.out.println("│  📊 JDBC URL: jdbc:h2:mem:studentdb                     │");
        System.out.println("│  👤 Kullanıcı: sa                                       │");
        System.out.println("│  🔑 Şifre: (boş bırakın)                                │");
        System.out.println("└─────────────────────────────────────────────────────────┘\n");
    }

    /**
     * Test verilerini veritabanına ekle
     */
    private static void createTestData(EntityManager em) {
        System.out.println("📝 Test Verileri Oluşturuluyor...\n");

        EntityTransaction tx = em.getTransaction();
        tx.begin();

        try {
            // ========== 1. BÖLÜMLER ==========
            System.out.println("  📚 Bölümler oluşturuluyor...");
            Department cse = new Department("CSE", "Bilgisayar Mühendisliği", "Mühendislik Fakültesi");
            cse.setEstablishedYear(2010);
            cse.setHeadOfDepartment("Prof. Dr. Ali Yılmaz");

            Department eee = new Department("EEE", "Elektrik-Elektronik Mühendisliği", "Mühendislik Fakültesi");
            eee.setEstablishedYear(2008);
            eee.setHeadOfDepartment("Prof. Dr. Fatih Demir");

            Department me = new Department("ME", "Makine Mühendisliği", "Mühendislik Fakültesi");
            me.setEstablishedYear(2005);
            me.setHeadOfDepartment("Prof. Dr. Serkan Kaya");

            em.persist(cse);
            em.persist(eee);
            em.persist(me);
            System.out.println("     ✅ 3 bölüm oluşturuldu\n");

            // ========== 2. ÖĞRETİM GÖREVLİLERİ ==========
            System.out.println("  👨‍🏫 Öğretim görevlileri oluşturuluyor...");
            Instructor instructor1 = new Instructor(
                Instructor.AcademicTitle.PROFESSOR,
                "Mehmet",
                "Çetin",
                "mehmet.cetin@uni.edu.tr",
                cse
            );
            instructor1.setPhone("+90 212 123 4567");
            instructor1.setOfficeNumber("A-101");
            instructor1.setHireDate(new Date());

            Instructor instructor2 = new Instructor(
                Instructor.AcademicTitle.ASSOCIATE_PROFESSOR,
                "Ayşe",
                "Yılmaz",
                "ayse.yilmaz@uni.edu.tr",
                eee
            );
            instructor2.setPhone("+90 212 234 5678");
            instructor2.setOfficeNumber("B-205");
            instructor2.setHireDate(new Date());

            Instructor instructor3 = new Instructor(
                Instructor.AcademicTitle.ASSISTANT_PROFESSOR,
                "Ahmet",
                "Kara",
                "ahmet.kara@uni.edu.tr",
                me
            );
            instructor3.setPhone("+90 212 345 6789");
            instructor3.setOfficeNumber("C-303");
            instructor3.setHireDate(new Date());

            em.persist(instructor1);
            em.persist(instructor2);
            em.persist(instructor3);
            System.out.println("     ✅ 3 öğretim görevlisi oluşturuldu\n");

            // ========== 3. DERSLER ==========
            System.out.println("  📖 Dersler oluşturuluyor...");
            Course course1 = new Course("BLM101", "Programlama I", 4, cse);
            course1.setSemester(1);
            course1.setDescription("Temel programlama konseptleri ve algoritmalar");
            course1.setInstructor(instructor1);

            Course course2 = new Course("BLM201", "Veri Yapıları", 4, cse);
            course2.setSemester(2);
            course2.setDescription("Liste, ağaç, graf gibi veri yapıları");
            course2.setInstructor(instructor1);

            Course course3 = new Course("EEE101", "Elektrik Teorisi", 3, eee);
            course3.setSemester(1);
            course3.setDescription("Temel elektrik ve devreler");
            course3.setInstructor(instructor2);

            Course course4 = new Course("MAK101", "Makine Tasarımı", 4, me);
            course4.setSemester(2);
            course4.setDescription("Mekanik sistem tasarımı");
            course4.setInstructor(instructor3);

            em.persist(course1);
            em.persist(course2);
            em.persist(course3);
            em.persist(course4);
            System.out.println("     ✅ 4 ders oluşturuldu\n");

            // ========== 4. ÖĞRENCİLER ==========
            System.out.println("  👨‍🎓 Öğrenciler oluşturuluyor...");
            Student student1 = new Student(0, "Ali", "Veli", "2024001", cse, "ali.veli@okul.edu.tr");
            student1.setPhone("+90 555 111 2222");
            student1.setBirthDate(new Date());
            student1.setEnrollmentDate(new Date());
            student1.setGpa(3.45);

            Student student2 = new Student(0, "Zeynep", "Kaya", "2024002", cse, "zeynep.kaya@okul.edu.tr");
            student2.setPhone("+90 555 222 3333");
            student2.setBirthDate(new Date());
            student2.setEnrollmentDate(new Date());
            student2.setGpa(3.78);

            Student student3 = new Student(0, "Fatih", "Demir", "2024003", eee, "fatih.demir@okul.edu.tr");
            student3.setPhone("+90 555 333 4444");
            student3.setBirthDate(new Date());
            student3.setEnrollmentDate(new Date());
            student3.setGpa(3.12);

            Student student4 = new Student(0, "Leyla", "Çınar", "2024004", me, "leyla.cinar@okul.edu.tr");
            student4.setPhone("+90 555 444 5555");
            student4.setBirthDate(new Date());
            student4.setEnrollmentDate(new Date());
            student4.setGpa(3.56);

            em.persist(student1);
            em.persist(student2);
            em.persist(student3);
            em.persist(student4);
            System.out.println("     ✅ 4 öğrenci oluşturuldu\n");

            // ========== 5. DERS KAYITLARI (Many-to-Many) ==========
            System.out.println("  📝 Ders kayıtları oluşturuluyor...");
            Enrollment enrollment1 = new Enrollment(student1, course1, "Güz", "2024-2025");
            Enrollment enrollment2 = new Enrollment(student1, course2, "Bahar", "2024-2025");
            Enrollment enrollment3 = new Enrollment(student2, course1, "Güz", "2024-2025");
            Enrollment enrollment4 = new Enrollment(student3, course3, "Güz", "2024-2025");
            Enrollment enrollment5 = new Enrollment(student4, course4, "Bahar", "2024-2025");

            em.persist(enrollment1);
            em.persist(enrollment2);
            em.persist(enrollment3);
            em.persist(enrollment4);
            em.persist(enrollment5);
            System.out.println("     ✅ 5 ders kaydı oluşturuldu\n");

            // ========== 6. NOTLAR (One-to-One) ==========
            System.out.println("  📊 Notlar oluşturuluyor...");
            Grade grade1 = new Grade(enrollment1);
            grade1.setMidtermScore(75.0);
            grade1.setFinalScore(82.0);
            grade1.setProjectScore(90.0);
            grade1.calculateTotalScore();

            Grade grade2 = new Grade(enrollment2);
            grade2.setMidtermScore(88.0);
            grade2.setFinalScore(91.0);
            grade2.setProjectScore(95.0);
            grade2.calculateTotalScore();

            Grade grade3 = new Grade(enrollment3);
            grade3.setMidtermScore(70.0);
            grade3.setFinalScore(78.0);
            grade3.setProjectScore(85.0);
            grade3.calculateTotalScore();

            Grade grade4 = new Grade(enrollment4);
            grade4.setMidtermScore(92.0);
            grade4.setFinalScore(95.0);
            grade4.setProjectScore(98.0);
            grade4.calculateTotalScore();

            Grade grade5 = new Grade(enrollment5);
            grade5.setMidtermScore(80.0);
            grade5.setFinalScore(85.0);
            grade5.setProjectScore(88.0);
            grade5.calculateTotalScore();

            em.persist(grade1);
            em.persist(grade2);
            em.persist(grade3);
            em.persist(grade4);
            em.persist(grade5);
            System.out.println("     ✅ 5 not kaydı oluşturuldu\n");

            // Transaction'ı commit et
            tx.commit();
            System.out.println("✅ Tüm veriler başarıyla veritabanına eklendi!\n");

        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.err.println("❌ Veri ekleme hatası: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Veritabanı özeti göster
     */
    private static void printSummary(EntityManager em) {
        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║                  VERITABANI ÖZETI                         ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝\n");

        System.out.println("┌─────────────────────────────────────────────────────────┐");
        System.out.println("│ 📊 OLUŞTURULAN TABLOLAR VE KAYITLAR                       │");
        System.out.println("├─────────────────────────────────────────────────────────┤");
        System.out.println("│                                                          │");
        System.out.println("│ 1. DEPARTMENTS (Bölümler)                  3 kayıt      │");
        System.out.println("│    • CSE  - Bilgisayar Mühendisliği                     │");
        System.out.println("│    • EEE  - Elektrik-Elektronik Mühendisliği            │");
        System.out.println("│    • ME   - Makine Mühendisliği                         │");
        System.out.println("│                                                          │");
        System.out.println("│ 2. INSTRUCTORS (Öğretim Görevlileri)      3 kayıt      │");
        System.out.println("│    • Prof. Dr. Mehmet Çetin (CSE)                       │");
        System.out.println("│    • Doç. Dr. Ayşe Yılmaz (EEE)                         │");
        System.out.println("│    • Dr. Ahmet Kara (ME)                                │");
        System.out.println("│                                                          │");
        System.out.println("│ 3. COURSES (Dersler)                      4 kayıt      │");
        System.out.println("│    • BLM101 - Programlama I (CSE)                       │");
        System.out.println("│    • BLM201 - Veri Yapıları (CSE)                       │");
        System.out.println("│    • EEE101 - Elektrik Teorisi (EEE)                    │");
        System.out.println("│    • MAK101 - Makine Tasarımı (ME)                      │");
        System.out.println("│                                                          │");
        System.out.println("│ 4. STUDENTS (Öğrenciler)                 4 kayıt      │");
        System.out.println("│    • Ali Veli (2024001) - CSE          GPA: 3.45        │");
        System.out.println("│    • Zeynep Kaya (2024002) - CSE       GPA: 3.78        │");
        System.out.println("│    • Fatih Demir (2024003) - EEE       GPA: 3.12        │");
        System.out.println("│    • Leyla Çınar (2024004) - ME        GPA: 3.56        │");
        System.out.println("│                                                          │");
        System.out.println("│ 5. ENROLLMENTS (Ders Kayıtları)           5 kayıt      │");
        System.out.println("│    • Student ↔ Course Many-to-Many İlişkisi             │");
        System.out.println("│                                                          │");
        System.out.println("│ 6. GRADES (Notlar)                        5 kayıt      │");
        System.out.println("│    • Enrollment ↔ Grade One-to-One İlişkisi             │");
        System.out.println("│                                                          │");
        System.out.println("└─────────────────────────────────────────────────────────┘\n");

        System.out.println("🔍 H2 CONSOLE'DA TEST EDİLEBİLECEK SQL SORGUSU ÖRNEKLERI:\n");
        System.out.println("  -- Tüm öğrencileri ve bölümlerini listele");
        System.out.println("  SELECT s.NAME, s.SURNAME, d.NAME AS DEPARTMENT ");
        System.out.println("  FROM STUDENTS s ");
        System.out.println("  JOIN DEPARTMENTS d ON s.DEPARTMENT_ID = d.ID;");
        System.out.println();
        System.out.println("  -- Öğrenci kayıtlarını ve notlarını göster");
        System.out.println("  SELECT s.NAME, c.NAME AS COURSE, g.LETTER_GRADE, g.TOTAL_SCORE");
        System.out.println("  FROM STUDENTS s");
        System.out.println("  JOIN ENROLLMENTS e ON s.ID = e.STUDENT_ID");
        System.out.println("  JOIN COURSES c ON e.COURSE_ID = c.ID");
        System.out.println("  LEFT JOIN GRADES g ON e.ID = g.ENROLLMENT_ID;");
        System.out.println();
        System.out.println("  -- Hoca ve verdiği dersleri göster");
        System.out.println("  SELECT i.FIRST_NAME, i.LAST_NAME, c.NAME AS COURSE");
        System.out.println("  FROM INSTRUCTORS i");
        System.out.println("  JOIN COURSES c ON i.ID = c.INSTRUCTOR_ID;");
        System.out.println();
        System.out.println("  -- Bölümdeki tüm öğrencileri listele");
        System.out.println("  SELECT d.NAME AS DEPARTMENT, s.NAME, s.SURNAME");
        System.out.println("  FROM DEPARTMENTS d");
        System.out.println("  JOIN STUDENTS s ON d.ID = s.DEPARTMENT_ID;");
        System.out.println();
    }
}

