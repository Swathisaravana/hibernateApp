package com.course.service;

import java.util.Date;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import com.course.bean.Course;
import com.course.bean.Enrollment;
import com.course.util.HibernateUtil;
import com.course.util.ValidationException;
import com.course.util.CourseFullException;
import com.course.util.ActiveEnrollmentException;

public class EnrollmentService {

    // ✅ View Single Course
    public Course viewCourseDetails(String courseID) {

        if (courseID == null || courseID.trim().isEmpty()) {
            return null;
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        Course course = session.get(Course.class, courseID);
        session.close();

        return course;
    }

    // ✅ View All Courses
    public List<Course> viewAllCourses() {

        Session session = HibernateUtil.getSessionFactory().openSession();

        Query<Course> query = session.createQuery("FROM Course", Course.class);
        List<Course> courses = query.list();

        session.close();
        return courses;
    }

    // ✅ Add New Course
    public boolean addNewCourse(Course course) throws ValidationException {

        if (course == null ||
                course.getCourseID() == null ||
                course.getTitle() == null ||
                course.getPrice() <= 0 ||
                course.getTotalSeats() <= 0 ||
                course.getStartDate() == null) {

            throw new ValidationException();
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        Course existing = session.get(Course.class, course.getCourseID());
        if (existing != null) {
            session.close();
            return false;
        }

        session.save(course);

        tx.commit();
        session.close();
        return true;
    }

    // ✅ Remove Course
    public boolean removeCourse(String courseID)
            throws ValidationException, ActiveEnrollmentException {

        if (courseID == null || courseID.trim().isEmpty()) {
            throw new ValidationException();
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        // Check active enrollments
        Query query = session.createQuery(
                "FROM Enrollment WHERE courseID = :cid AND status = 'ENROLLED'");
        query.setParameter("cid", courseID);

        if (!query.list().isEmpty()) {
            session.close();
            throw new ActiveEnrollmentException();
        }

        Course course = session.get(Course.class, courseID);
        if (course == null) {
            session.close();
            return false;
        }

        session.delete(course);

        tx.commit();
        session.close();
        return true;
    }

    // ✅ Enroll Student
    public boolean enrollStudent(String courseID,
                                 String studentID,
                                 String studentName,
                                 double paymentAmount,
                                 Date enrollmentDate)
            throws ValidationException, CourseFullException {

        if (courseID == null || studentID == null ||
                studentName == null || enrollmentDate == null) {

            throw new ValidationException();
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        try {

            Course course = session.get(Course.class, courseID);

            if (course == null) {
                return false;
            }

            if (paymentAmount < course.getPrice()) {
                throw new ValidationException();
            }

            if (course.getAvailableSeats() <= 0) {
                throw new CourseFullException();
            }

            // Reduce seat
            course.setAvailableSeats(course.getAvailableSeats() - 1);
            session.update(course);

            // Create enrollment
            Enrollment enroll = new Enrollment();
            enroll.setEnrollmentID(generateEnrollmentID(session));
            enroll.setCourseID(courseID);
            enroll.setStudentID(studentID);
            enroll.setStudentName(studentName);
            enroll.setAmountPaid(paymentAmount);
            enroll.setEnrollmentDate(enrollmentDate);
            enroll.setStatus("ENROLLED");

            session.save(enroll);

            tx.commit();
            session.close();
            return true;

        } catch (Exception e) {
            tx.rollback();
            session.close();
            return false;
        }
    }

    // ✅ Cancel Enrollment
    public boolean cancelEnrollment(int enrollmentID, boolean issueRefund)
            throws ValidationException {

        if (enrollmentID <= 0) {
            throw new ValidationException();
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        try {

            Enrollment enroll = session.get(Enrollment.class, enrollmentID);

            if (enroll == null ||
                    enroll.getStatus().equalsIgnoreCase("CANCELLED")) {
                return false;
            }

            Course course = session.get(Course.class, enroll.getCourseID());

            // Restore seat
            course.setAvailableSeats(course.getAvailableSeats() + 1);
            session.update(course);

            // Update status
            enroll.setStatus("CANCELLED");
            session.update(enroll);

            tx.commit();
            session.close();
            return true;

        } catch (Exception e) {
            tx.rollback();
            session.close();
            return false;
        }
    }

   
    private int generateEnrollmentID(Session session) {

        Query<Integer> query = session.createQuery(
                "SELECT MAX(enrollmentID) FROM Enrollment", Integer.class);

        Integer maxId = query.uniqueResult();

        return (maxId == null) ? 150001 : maxId + 1;
    }
}