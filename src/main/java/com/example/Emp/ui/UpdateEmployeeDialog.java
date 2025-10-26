package com.example.Emp.ui;

import com.example.Emp.dto.Employee;
import com.example.Emp.service.EmployeeService;
import com.example.Emp.util.BackgroundTask;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Update dialog: loads employee details and allows editing all fields (including salary).
 */
public class UpdateEmployeeDialog {

    private final JDialog dialog;
    private final EmployeeService service;
    private final Long employeeId;

    // form fields
    private final JTextField firstField  = new JTextField(20);
    private final JTextField lastField   = new JTextField(20);
    private final JTextField emailField  = new JTextField(30);
    private final JTextField deptField   = new JTextField(20);
    private final JTextField posField    = new JTextField(20);
    private final JTextField dateField   = new JTextField(15);
    private final JTextField salaryField = new JTextField(10);

    public UpdateEmployeeDialog(JFrame owner, EmployeeService service, Long employeeId) {
        this.service = service;
        this.employeeId = employeeId;
        this.dialog = new JDialog(owner, "Update Employee", true);
        initUi();
    }

    private void initUi() {
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        form.add(new JLabel("First name:")); form.add(firstField);
        form.add(new JLabel("Last name:"));  form.add(lastField);
        form.add(new JLabel("Email:"));      form.add(emailField);
        form.add(new JLabel("Department:")); form.add(deptField);
        form.add(new JLabel("Position:"));   form.add(posField);
        form.add(new JLabel("Hire date (YYYY-MM-DD):")); form.add(dateField);
        form.add(new JLabel("Salary:"));     form.add(salaryField);

        JButton saveBtn   = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(saveBtn);
        buttons.add(cancelBtn);

        dialog.getContentPane().add(form, BorderLayout.CENTER);
        dialog.getContentPane().add(buttons, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(dialog.getOwner());

        // button actions
        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dialog.dispose());

        // load employee details in background (so UI doesn’t freeze)
        BackgroundTask.execute(
                () -> service.findById(employeeId).orElse(null),
                this::fillForm,
                err -> {
                    JOptionPane.showMessageDialog(dialog, "Failed to load employee: " + err.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    dialog.dispose();
                });
    }

    private void fillForm(Employee emp) {
        if (emp == null) {
            JOptionPane.showMessageDialog(dialog, "Employee not found");
            dialog.dispose();
            return;
        }

        firstField.setText(emp.getFirstName());
        lastField.setText(emp.getLastName());
        emailField.setText(emp.getEmail());
        deptField.setText(emp.getDepartment());
        posField.setText(emp.getPosition());
        dateField.setText(emp.getHireDate() == null ? "" : emp.getHireDate().toString());
        salaryField.setText(emp.getSalary() == null ? "" : emp.getSalary().toPlainString());
    }

    private void onSave() {
        // gather input values
        Employee emp = new Employee();
        emp.setId(employeeId);
        emp.setFirstName(firstField.getText().trim());
        emp.setLastName(lastField.getText().trim());
        emp.setEmail(emailField.getText().trim());
        emp.setDepartment(deptField.getText().trim());
        emp.setPosition(posField.getText().trim());

        if (!dateField.getText().isBlank()) {
            try {
                emp.setHireDate(LocalDate.parse(dateField.getText().trim()));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid date format (use YYYY-MM-DD)", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        if (!salaryField.getText().isBlank()) {
            try {
                emp.setSalary(new BigDecimal(salaryField.getText().trim()));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid salary format", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // call update in background thread with SecurityContext propagated
        BackgroundTask.execute(
                () -> service.update(emp),
                updated -> {
                    JOptionPane.showMessageDialog(dialog, "Employee updated successfully",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                },
                err -> {
                    if (err instanceof org.springframework.security.access.AccessDeniedException) {
                        JOptionPane.showMessageDialog(dialog, "Access denied: insufficient permissions",
                                "Forbidden", JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Update failed: " + err.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
    }

    public void open() {
        dialog.setVisible(true);
    }
}
