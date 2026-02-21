package com.course.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import com.course.bean.Course;
import com.course.bean.Enrollment;
import com.course.util.HibernateUtil;

import java.util.List;

public class EnrollmentDAO {

    public boolean recordEnrollment(Enrollment enroll) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        session.save(enroll);

        tx.commit();
        session.close();
        return true;
    }

    public Enrollment findEnrollment(int id) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Enrollment enroll = session.get(Enrollment.class, id);
        session.close();
        return enroll;
    }

    public boolean cancelEnrollment(int id) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        Enrollment enroll = session.get(Enrollment.class, id);
        if (enroll != null) {
            enroll.setStatus("CANCELLED");
            session.update(enroll);
            tx.commit();
            session.close();
            return true;
        }

        session.close();
        return false;
    }
}