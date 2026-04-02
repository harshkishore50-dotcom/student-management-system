package com.kishore.sms;


	class Student {
	    int roll;
	    String name;
	    int marks;

	    // Constructor
	    Student(int roll, String name, int marks) {
	        this.roll = roll;
	        this.name = name;
	        this.marks = marks;
	    }

	    // Display method
	    void display() {
	        System.out.println("Roll: " + roll + ", Name: " + name + ", Marks: " + marks);
	    }
	}

