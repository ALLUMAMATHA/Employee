package com.example.Emp.ui;

import com.example.Emp.service.EmployeeService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.swing.*;

/**
 * Main window that ensures login happens first.
 * Constructor receives AuthenticationManager so it can show login dialog.
 */
@Component
public class MainWindow {

    private final EmployeeService service;
    private final AuthenticationManager authenticationManager;
    private JFrame frame;

    public MainWindow(EmployeeService service, AuthenticationManager authenticationManager) {
        this.service = service;
        this.authenticationManager = authenticationManager;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        try {
            // show login dialog on EDT and wait for it to complete before continuing
            SwingUtilities.invokeAndWait(() -> {
                LoginDialog login = new LoginDialog(null, authenticationManager);
                boolean ok = login.showDialog(); // modal; returns true if login succeeded
                if (!ok) {
                    JOptionPane.showMessageDialog(null, "Authentication required. Exiting.", "Auth", JOptionPane.WARNING_MESSAGE);
                    System.exit(0);
                }

                // debug print: confirm authentication is set
                var auth = SecurityContextHolder.getContext().getAuthentication();
                System.out.println("Authenticated user: " + (auth == null ? "null" : auth.getName()));
                System.out.println("Authorities: " + (auth == null ? "null" : auth.getAuthorities()));
            });

            // Now create the main UI on EDT (non-blocking creation)
            SwingUtilities.invokeLater(this::createAndShow);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to start UI", ex);
        }
    }

    private void createAndShow() {
        frame = new JFrame("Employee Management");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 300);
        frame.setLocationRelativeTo(null);

        // The rest of your UI wiring (buttons, actions) — keep existing code here.
        // Example minimal layout:
        JPanel panel = new JPanel(new java.awt.GridLayout(2, 3, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        JButton viewById = new JButton("View Employee");
        JButton viewAll = new JButton("View All Employees");
        JButton delete = new JButton("Delete Employee");
        JButton update = new JButton("Update Employee");
        JButton add = new JButton("Add Employee");
        JButton exit = new JButton("Exit");

        panel.add(viewById);
        panel.add(viewAll);
        panel.add(delete);
        panel.add(update);
        panel.add(add);
        panel.add(exit);

        frame.getContentPane().add(panel, java.awt.BorderLayout.CENTER);

        // wire actions (use your existing code or keep simple placeholders)
        viewAll.addActionListener(e -> new ViewAllEmployeesWindow(frame, service).open());
        add.addActionListener(e -> new AddEmployeeDialog(frame, service).open());
        update.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(frame, "Enter ID to update:");
            if (idStr == null || idStr.isBlank()) return;
            try {
                Long id = Long.parseLong(idStr.trim());
                new UpdateEmployeeDialog(frame, service, id).open();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid ID");
            }
        });
        delete.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(frame, "Enter ID to delete:");
            if (idStr == null || idStr.isBlank()) return;
            try {
                Long id = Long.parseLong(idStr.trim());
                int ok = JOptionPane.showConfirmDialog(frame, "Delete employee " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (ok == JOptionPane.YES_OPTION) {
                    // call BackgroundTask or your existing deletion logic
                    // Example (assuming service.deleteById works and BackgroundTask exists)
                    com.example.Emp.util.BackgroundTask.execute(() -> { service.deleteById(id); return null; },
                            v -> JOptionPane.showMessageDialog(frame, "Delete attempted."),
                            err -> {
                                if (err instanceof org.springframework.security.access.AccessDeniedException) {
                                    JOptionPane.showMessageDialog(frame, "Access denied", "Forbidden", JOptionPane.WARNING_MESSAGE);
                                } else {
                                    JOptionPane.showMessageDialog(frame, "Delete failed: " + err.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                                }
                            });
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Invalid ID");
            }
        });

        exit.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(frame, "Exit application?", "Exit", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        frame.setVisible(true);
    }
}
