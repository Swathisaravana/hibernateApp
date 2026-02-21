package com.course.util;

public class ValidationException extends Exception {
	public String toString() {
		return "the input is empty and invalid"; 
	}
}
