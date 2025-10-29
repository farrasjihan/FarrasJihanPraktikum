package com.siakad.service;

import com.siakad.exception.*;
import com.siakad.repository.CourseRepository;
import com.siakad.repository.StudentRepository;
import model.Course;
import model.Enrollment;
import model.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit test untuk class EnrollmentService
 * Menggunakan kombinasi STUB dan MOCK
 */
class EnrollmentServiceTest {

    private StudentRepository studentRepository;
    private CourseRepository courseRepository;
    private NotificationService notificationService;
    private GradeCalculator gradeCalculator;
    private EnrollmentService enrollmentService;

    @BeforeEach
    void setUp() {
        studentRepository = mock(StudentRepository.class);
        courseRepository = mock(CourseRepository.class);
        notificationService = mock(NotificationService.class);
        gradeCalculator = mock(GradeCalculator.class);

        enrollmentService = new EnrollmentService(
                studentRepository,
                courseRepository,
                notificationService,
                gradeCalculator
        );
    }

    // ================================================================
    // TEST: enrollCourse() → menggunakan MOCK
    // ================================================================

    @Test
    void testEnrollCourse_Success() {
        Student student = new Student("S001", "Budi", "ACTIVE", 3.2, "budi@example.com");
        Course course = new Course("CS101", "Pemrograman", 3, 30, 25);

        when(studentRepository.findById("S001")).thenReturn(student);
        when(courseRepository.findByCourseCode("CS101")).thenReturn(course);
        when(courseRepository.isPrerequisiteMet("S001", "CS101")).thenReturn(true);

        Enrollment enrollment = enrollmentService.enrollCourse("S001", "CS101");

        assertNotNull(enrollment);
        assertEquals("S001", enrollment.getStudentId());
        assertEquals("CS101", enrollment.getCourseCode());
        assertEquals("APPROVED", enrollment.getStatus());

        verify(courseRepository).update(course);
        verify(notificationService)
                .sendEmail(eq("budi@example.com"), anyString(), contains("Pemrograman"));
    }

    @Test
    void testEnrollCourse_StudentNotFound() {
        when(studentRepository.findById("S002")).thenReturn(null);

        assertThrows(StudentNotFoundException.class,
                () -> enrollmentService.enrollCourse("S002", "CS101"));
    }

    @Test
    void testEnrollCourse_SuspendedStudent() {
        Student student = new Student("S003", "Ani", "SUSPENDED", 2.1, "ani@example.com");
        when(studentRepository.findById("S003")).thenReturn(student);

        assertThrows(EnrollmentException.class,
                () -> enrollmentService.enrollCourse("S003", "CS101"));
    }

    @Test
    void testEnrollCourse_CourseNotFound() {
        Student student = new Student("S004", "Joko", "ACTIVE", 3.0, "joko@example.com");
        when(studentRepository.findById("S004")).thenReturn(student);
        when(courseRepository.findByCourseCode("CS404")).thenReturn(null);

        assertThrows(CourseNotFoundException.class,
                () -> enrollmentService.enrollCourse("S004", "CS404"));
    }

    @Test
    void testEnrollCourse_CourseFull() {
        Student student = new Student("S005", "Rani", "ACTIVE", 3.1, "rani@example.com");
        Course course = new Course("CS999", "AI", 3, 30, 30);

        when(studentRepository.findById("S005")).thenReturn(student);
        when(courseRepository.findByCourseCode("CS999")).thenReturn(course);

        assertThrows(CourseFullException.class,
                () -> enrollmentService.enrollCourse("S005", "CS999"));
    }

    @Test
    void testEnrollCourse_PrerequisiteNotMet() {
        Student student = new Student("S006", "Dewi", "ACTIVE", 3.0, "dewi@example.com");
        Course course = new Course("CS777", "ML", 3, 40, 10);

        when(studentRepository.findById("S006")).thenReturn(student);
        when(courseRepository.findByCourseCode("CS777")).thenReturn(course);
        when(courseRepository.isPrerequisiteMet("S006", "CS777")).thenReturn(false);

        assertThrows(PrerequisiteNotMetException.class,
                () -> enrollmentService.enrollCourse("S006", "CS777"));
    }

    // ================================================================
    // TEST: validateCreditLimit() → menggunakan STUB
    // ================================================================

    @Test
    void testValidateCreditLimit_WithinLimit() {
        Student student = new Student("S010", "Nina", "ACTIVE", 3.5, "nina@example.com");
        when(studentRepository.findById("S010")).thenReturn(student);
        when(gradeCalculator.calculateMaxCredits(3.5)).thenReturn(24);

        boolean result = enrollmentService.validateCreditLimit("S010", 20);
        assertTrue(result);
    }

    @Test
    void testValidateCreditLimit_ExceedsLimit() {
        Student student = new Student("S011", "Dian", "ACTIVE", 2.2, "dian@example.com");
        when(studentRepository.findById("S011")).thenReturn(student);
        when(gradeCalculator.calculateMaxCredits(2.2)).thenReturn(18);

        boolean result = enrollmentService.validateCreditLimit("S011", 21);
        assertFalse(result);
    }

    @Test
    void testValidateCreditLimit_StudentNotFound() {
        when(studentRepository.findById("S012")).thenReturn(null);

        assertThrows(StudentNotFoundException.class,
                () -> enrollmentService.validateCreditLimit("S012", 10));
    }

    // ================================================================
    // TEST: dropCourse() → menggunakan STUB + MOCK
    // ================================================================

    @Test
    void testDropCourse_Success() {
        Student student = new Student("S020", "Agus", "ACTIVE", 3.0, "agus@example.com");
        Course course = new Course("CS202", "Database", 3, 30, 15);

        when(studentRepository.findById("S020")).thenReturn(student);
        when(courseRepository.findByCourseCode("CS202")).thenReturn(course);

        enrollmentService.dropCourse("S020", "CS202");

        verify(courseRepository).update(course);
        verify(notificationService)
                .sendEmail(eq("agus@example.com"), anyString(), contains("Database"));
    }

    @Test
    void testDropCourse_StudentNotFound() {
        when(studentRepository.findById("S999")).thenReturn(null);

        assertThrows(StudentNotFoundException.class,
                () -> enrollmentService.dropCourse("S999", "CS101"));
    }

    @Test
    void testDropCourse_CourseNotFound() {
        Student student = new Student("S888", "Lina", "ACTIVE", 3.0, "lina@example.com");
        when(studentRepository.findById("S888")).thenReturn(student);
        when(courseRepository.findByCourseCode("CS000")).thenReturn(null);

        assertThrows(CourseNotFoundException.class,
                () -> enrollmentService.dropCourse("S888", "CS000"));
    }
}
