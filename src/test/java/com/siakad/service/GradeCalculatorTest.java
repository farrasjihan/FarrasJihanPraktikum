package com.siakad.service;

import com.siakad.service.GradeCalculator;
import model.CourseGrade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test untuk class GradeCalculator
 */
class GradeCalculatorTest {

    private GradeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new GradeCalculator();
    }

    // ----------------------------
    // TEST: calculateGPA()
    // ----------------------------

    @Test
    void testCalculateGPA_NormalCase() {
        List<CourseGrade> grades = Arrays.asList(
                new CourseGrade("Matematika", 3, 4.0),
                new CourseGrade("Fisika", 2, 3.0),
                new CourseGrade("Biologi", 2, 3.5)
        );
        double gpa = calculator.calculateGPA(grades);
        assertEquals(3.61, gpa, 0.01);  // hasil dibulatkan ke 2 desimal
    }

    @Test
    void testCalculateGPA_EmptyList_ReturnsZero() {
        double gpa = calculator.calculateGPA(Collections.emptyList());
        assertEquals(0.0, gpa);
    }

    @Test
    void testCalculateGPA_InvalidGrade_ThrowsException() {
        List<CourseGrade> grades = Arrays.asList(
                new CourseGrade("Matematika", 3, 5.0) // invalid > 4.0
        );
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateGPA(grades));
    }

    @Test
    void testCalculateGPA_ZeroCredits_ReturnsZero() {
        List<CourseGrade> grades = Arrays.asList(
                new CourseGrade("Matematika", 0, 4.0)
        );
        assertEquals(0.0, calculator.calculateGPA(grades));
    }

    // ----------------------------
    // TEST: determineAcademicStatus()
    // ----------------------------

    @Test
    void testDetermineAcademicStatus_Semester1_Active() {
        assertEquals("ACTIVE", calculator.determineAcademicStatus(2.5, 1));
    }

    @Test
    void testDetermineAcademicStatus_Semester1_Probation() {
        assertEquals("PROBATION", calculator.determineAcademicStatus(1.5, 2));
    }

    @Test
    void testDetermineAcademicStatus_Semester3_Probation() {
        assertEquals("PROBATION", calculator.determineAcademicStatus(2.1, 3));
    }

    @Test
    void testDetermineAcademicStatus_Semester3_Suspended() {
        assertEquals("SUSPENDED", calculator.determineAcademicStatus(1.8, 3));
    }

    @Test
    void testDetermineAcademicStatus_Semester5_Active() {
        assertEquals("ACTIVE", calculator.determineAcademicStatus(3.0, 6));
    }

    @Test
    void testDetermineAcademicStatus_InvalidGPA_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.determineAcademicStatus(4.5, 3));
    }

    @Test
    void testDetermineAcademicStatus_InvalidSemester_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.determineAcademicStatus(3.0, 0));
    }

    // ----------------------------
    // TEST: calculateMaxCredits()
    // ----------------------------

    @Test
    void testCalculateMaxCredits_HighGPA() {
        assertEquals(24, calculator.calculateMaxCredits(3.5));
    }

    @Test
    void testCalculateMaxCredits_MediumGPA() {
        assertEquals(21, calculator.calculateMaxCredits(2.7));
    }

    @Test
    void testCalculateMaxCredits_LowGPA() {
        assertEquals(18, calculator.calculateMaxCredits(2.1));
    }

    @Test
    void testCalculateMaxCredits_VeryLowGPA() {
        assertEquals(15, calculator.calculateMaxCredits(1.8));
    }

    @Test
    void testCalculateMaxCredits_InvalidGPA_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateMaxCredits(4.5));
    }
}
