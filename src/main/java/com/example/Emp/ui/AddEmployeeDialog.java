package com.example.Emp.ui;

import com.example.Emp.dto.Employee;
import com.example.Emp.service.EmployeeService;
import com.example.Emp.util.BackgroundTask;

import javax.swing.*;
import java.awt.*;

/**
 * Simple modal dialog to add an employee. Uses BackgroundTask to call service.create.
 */
public class AddEmployeeDialog {
    private final JDialog dialog;
    private final EmployeeService service;
    private final JFrame owner;

    private final JTextField firstField = new JTextField(20);
    private final JTextField lastField = new JTextField(20);
    private final JTextField emailField = new JTextField(30);

    public AddEmployeeDialog(JFrame owner, EmployeeService service) {
        this.owner = owner;
        this.service = service;
        dialog = new JDialog(owner, "Add Employee", true);
        initUi();
    }

    private void initUi() {
        JPanel form = new JPanel(new java.awt.GridLayout(0,2,6,6));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        form.add(new JLabel("First name:")); form.add(firstField);
        form.add(new JLabel("Last name:")); form.add(lastField);
        form.add(new JLabel("Email:")); form.add(emailField);

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        JPanel btns = new JPanel(new java.awt.FlowLayout(FlowLayout.RIGHT));
        btns.add(save); btns.add(cancel);

        dialog.getContentPane().add(form, BorderLayout.CENTER);
        dialog.getContentPane().add(btns, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);

        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dialog.dispose());
    }

    private void onSave() {
        Employee emp = new Employee();
        emp.setFirstName(firstField.getText().trim());
        emp.setLastName(lastField.getText().trim());
        emp.setEmail(emailField.getText().trim());

        // call service in background with security context propagated
        BackgroundTask.execute(() -> service.create(emp),
                (created) -> {
                    JOptionPane.showMessageDialog(dialog, "Employee added (id=" + created.getId() + ")", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                },
                (err) -> {
                    if (err instanceof org.springframework.security.access.AccessDeniedException) {
                        JOptionPane.showMessageDialog(dialog, "Access denied: insufficient permissions", "Forbidden", JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Add failed: " + err.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
    }

    public void open() {
        dialog.setVisible(true);
    }
}
