package com.example.lexurefrontend;

import java.util.ArrayList;
import java.util.List;

/**
 * Course.java
 *
 * Class for a course including getters and setters
 * @author Cade Collison
 * @author John Brittain
 */
public class Course {
    private String name;
    private String instructor;
    private String days;
    private boolean isCourse;
    private String creditHours;
    private List<String> users;

    /* Default constructor for creating button for adding a course */
    public Course() { /* */ }

    /* This course object is made for displaying the course card with only the name */
    public Course(String name) {
        this.name = name;
    }

    /**
     * Constructor for Course
     * @param name
     * @param instructor
     * @param days
     * @param isCourse
     * @param creditHours
     * @param users
     */
    public Course(String name, String instructor, String days, boolean isCourse, String creditHours, List<String> users) {
        this.name = name;
        this.instructor = instructor;
        this.days = days;
        this.isCourse = isCourse;
        this.creditHours = creditHours;
        this.users = users;
    }

    public String getName() {  return this.name;  }
    public String getInstructor() {  return this.instructor;  }
    public String getDays() {  return this.days;  }
    public boolean getIsCourse() {  return this.isCourse;  }
    public String getCreditHours() {  return this.creditHours;  }
    public List<String> getLectureTimes() {  return this.users;  }
}
