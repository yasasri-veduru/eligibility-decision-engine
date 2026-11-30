package com.eligibility.model;

public class Applicant {
    private String name;
    private String applicantId;
    private int age;
    private long annualFamilyIncome;
    private double academicPercentage;
    private String category;
    private String institutionType;
    private String state;
    private String course;
    public Applicant(String name, String applicantId, int age, long annualFamilyIncome, double academicPercentage, String category, String institutionType, String state, String course) {
if (name == null || name.isBlank()) {
    throw new IllegalArgumentException("Name cannot be null or blank");
}
if (applicantId == null || applicantId.isBlank()) {
    throw new IllegalArgumentException("Applicant ID cannot be null or blank");
}
if (age < 0) {
    throw new IllegalArgumentException("Age cannot be negative");
}
if (annualFamilyIncome < 0) {
    throw new IllegalArgumentException("Annual family income cannot be negative");
}
if (!Double.isFinite(academicPercentage) ||
    academicPercentage < 0 || academicPercentage > 100) {
    throw new IllegalArgumentException("Academic percentage must be between 0 and 100");
}
if (category == null || category.isBlank()) {
    throw new IllegalArgumentException("Category cannot be null or blank");
}
if (institutionType == null || institutionType.isBlank()) {
    throw new IllegalArgumentException("Institution type cannot be null or blank");
}
if (state == null || state.isBlank()) {
    throw new IllegalArgumentException("State cannot be null or blank");
}
if (course == null || course.isBlank()) {
    throw new IllegalArgumentException("Course cannot be null or blank");
}
        this.name = name;
        this.applicantId = applicantId;
        this.age = age;
        this.annualFamilyIncome = annualFamilyIncome;
        this.academicPercentage = academicPercentage;
        this.category = category;
        this.institutionType = institutionType;
        this.state = state;
        this.course = course;
    }
    public String getName(){
        return name;
    }
    public String getApplicantId(){
        return applicantId;
    }
    public int getAge(){
        return age;
    }
    public long getAnnualFamilyIncome(){
        return annualFamilyIncome;
    }
    public double getAcademicPercentage(){
        return academicPercentage;
    }
    public String getCategory(){
        return category;
    }
    public String getInstitutionType(){
        return institutionType;
    }
    public String getState(){
        return state;
    }
    public String getCourse(){
        return course;
    }

}

