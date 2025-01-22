package com.myapp.model;

public class Competitor {
    private int ID;
    private String firstName;
    private String lastName;
    private String level; 
    private int age;
    private String country;

    public Competitor(int ID, String firstName, String lastName, String level, int age, String country) {
        this.ID = ID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.level = level;
        this.age = age;
        this.country = country;
    }

    
    public String getInitials() {
        return firstName.charAt(0) + "" + lastName.charAt(0);
    }

    public double getOverallScore() {
        return 5; 
    }

    public String getFullDetails() {
        return "Competitor number " + ID + ", name " + firstName + " " + lastName + ", country " + country + ".\n"
        + firstName + " is a " + level + " aged " + age + " and has an overall score of " + getOverallScore() + ".";
    }

    public String getShortDetails() {
        return "CN " + ID + " (" + getInitials() + ") has overall score " + getOverallScore() + ".";
    }
}
