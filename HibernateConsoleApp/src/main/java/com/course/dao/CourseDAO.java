package com.course.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import com.course.bean.Course;
import com.course.util.HibernateUtil;

import java.util.List;

public class CourseDAO {

    public Course findCourse(String courseID) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Course course = session.get(Course.class, courseID);
        session.close();
        return course;
    }

    public boolean insertCourse(Course course) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        session.save(course);

        tx.commit();
        session.close();
        return true;
    }

    public boolean updateAvailableSeats(String courseID, int newCount) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        Course course = session.get(Course.class, courseID);
        if (course == null) return false;

        course.setAvailableSeats(newCount);
        session.update(course);

        tx.commit();
        session.close();
        return true;
    }

    public boolean deleteCourse(String courseID) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        Course course = session.get(Course.class, courseID);
        if (course != null) {
            session.delete(course);
            tx.commit();
            session.close();
            return true;
        }

        session.close();
        return false;
    }
}