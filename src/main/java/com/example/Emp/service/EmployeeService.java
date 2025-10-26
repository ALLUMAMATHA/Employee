package com.example.Emp.service;

import com.example.Emp.dto.Employee;
import com.example.Emp.repo.EmployeeRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class EmployeeService {
    private final EmployeeRepository repo;

    public EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }

    // Both ADMIN and USER can list
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public List<Employee> listAll() {
        return repo.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public Optional<Employee> findById(Long id) {
        return repo.findById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Employee create(Employee e) {
        e.setId(null);
        return repo.save(e);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public Employee update(Employee e) {
        if (e.getId() == null) throw new IllegalArgumentException("ID required for update");
        return repo.save(e);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
