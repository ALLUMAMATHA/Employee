package com.example.Emp.dto;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="first_name", nullable=false, length=100)
    private String firstName;

    @Column(name="last_name", nullable=false, length=100)
    private String lastName;

    @Column(unique=true, length=200)
    private String email;

    @Column(length=100)
    private String department;

    @Column(length=100)
    private String position;

    private LocalDate hireDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal salary;

    public Employee() {}

    public Employee(String firstName, String lastName, String email,
                    String department, String position, LocalDate hireDate, BigDecimal salary) {
        this.firstName = firstName; this.lastName = lastName; this.email = email;
        this.department = department; this.position = position; this.hireDate = hireDate;
        this.salary = salary;
    }

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
}
