package com.example.Emp.ui;

import com.example.Emp.dto.Employee;
import com.example.Emp.service.EmployeeService;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

public class ViewEmployeeDialog {

    private final JFrame owner;
    private final EmployeeService service;
    private final Long employeeId;

    public ViewEmployeeDialog(JFrame owner, EmployeeService service, Long employeeId) {
        this.owner = owner;
        this.service = service;
        this.employeeId = employeeId;
    }

    public void open() {
        SwingWorker<Optional<Employee>, Void> loader = new SwingWorker<>() {
            @Override
            protected Optional<Employee> doInBackground() {
                return service.findById(employeeId);
            }
            @Override
            protected void done() {
                try {
                    Optional<Employee> opt = get();
                    if (opt.isEmpty()) {
                        JOptionPane.showMessageDialog(owner, "Employee not found");
                        return;
                    }
                    Employee e = opt.get();
                    showDetails(e);
                } catch (InterruptedException | ExecutionException ex) {
                    JOptionPane.showMessageDialog(owner, "Failed to load: " + ex.getMessage());
                }
            }
        };
        loader.execute();
    }

    private void showDetails(Employee e) {
        JPanel p = new JPanel(new GridLayout(0,2,6,6));
        p.add(new JLabel("ID:")); p.add(new JLabel(String.valueOf(e.getId())));
        p.add(new JLabel("First name:")); p.add(new JLabel(e.getFirstName()));
        p.add(new JLabel("Last name:")); p.add(new JLabel(e.getLastName()));
        p.add(new JLabel("Email:")); p.add(new JLabel(e.getEmail() == null ? "" : e.getEmail()));
        p.add(new JLabel("Department:")); p.add(new JLabel(e.getDepartment() == null ? "" : e.getDepartment()));
        p.add(new JLabel("Position:")); p.add(new JLabel(e.getPosition() == null ? "" : e.getPosition()));
        p.add(new JLabel("Hire date:")); p.add(new JLabel(e.getHireDate() == null ? "" : e.getHireDate().toString()));
        p.add(new JLabel("Salary:")); p.add(new JLabel(e.getSalary() == null ? "" : e.getSalary().toPlainString()));

        JOptionPane.showMessageDialog(owner, p, "Employee Details", JOptionPane.PLAIN_MESSAGE);
    }
}
