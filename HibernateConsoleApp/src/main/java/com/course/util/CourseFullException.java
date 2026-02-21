package com.course.util;

public class CourseFullException  extends Exception{
	public String toString() {
		return "NO seats available to enroll in this course";
	}
}
