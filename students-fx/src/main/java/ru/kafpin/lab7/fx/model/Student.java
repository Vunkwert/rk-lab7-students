package ru.kafpin.lab7.fx.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Student {
    private Long id;
    private String name;
    private int age;
    private String groupName;
    private Department department;

    public Student() {}

    public Student(Long id, String name, int age, String groupName, Department department) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.groupName = groupName;
        this.department = department;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }

    public String getDepartmentTitle() {
        return department != null && department.getTitle() != null ? department.getTitle() : "";
    }
}