package com.example.androidexample;

import android.util.Log;

import java.util.ArrayList;

/**
 * @author Cade N. Collson
 */
public class LeXureUser {
    private String username;
    private String password;
    private int id;
    private String classString;
    private int creditHours;
    private String favoriteFood;

    public ArrayList<String> courses;
    public LeXureUser(String username, String password, int id, String classString, int credits, String food) {
        this.username = username;
        this.password = password;
        this.id = id;
        this.classString = classString;
        this.creditHours = credits;
        this.favoriteFood = food;
        this.courses = new ArrayList<String>();
        Log.i("size", username+" "+courses.size());
    }
    public String getUsername() { return this.username; }
    public String getPassword() { return this.password; }
    public int courseCount() { return this.courses.size(); }
    public void addCourse(String course) { this.courses.add(course); }
    public String getCourse(int courseID) { return this.courses.get(courseID); }
    public String getClassString() { return this.classString; }
    public int getCreditHours() { return this.creditHours; }
    public String getFavoriteFood() { return this.favoriteFood; }
}
