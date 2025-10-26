package com.example.Emp.repo;

import com.example.Emp.dto.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    // add custom queries later, e.g. findByEmail(String email)
}
