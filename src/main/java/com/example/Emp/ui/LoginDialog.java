package com.example.Emp.ui;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.swing.*;
import java.awt.*;

/**
 * Simple modal login dialog that authenticates using AuthenticationManager.
 * Usage:
 *   LoginDialog dlg = new LoginDialog(parentFrame, authenticationManager);
 *   boolean ok = dlg.showDialog(); // true if authenticated
 */
public class LoginDialog {
    private final JDialog dialog;
    private final AuthenticationManager authManager;
    private final JTextField userField = new JTextField(20);
    private final JPasswordField passField = new JPasswordField(20);
    private boolean succeeded = false;

    public LoginDialog(Frame owner, AuthenticationManager authManager) {
        this.authManager = authManager;
        dialog = new JDialog(owner, "Login", true);
        initUi();
    }

    private void initUi() {
        JPanel form = new JPanel(new GridLayout(0,2,6,6));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        form.add(new JLabel("Username:")); form.add(userField);
        form.add(new JLabel("Password:")); form.add(passField);

        JButton loginBtn = new JButton("Login");
        JButton cancelBtn = new JButton("Cancel");
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(loginBtn);
        bottom.add(cancelBtn);

        loginBtn.addActionListener(e -> onLogin());
        cancelBtn.addActionListener(e -> {
            succeeded = false;
            dialog.dispose();
        });

        dialog.getContentPane().add(form, BorderLayout.CENTER);
        dialog.getContentPane().add(bottom, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(dialog.getOwner());
    }

    private void onLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());

        try {
            UsernamePasswordAuthenticationToken token =
                    new UsernamePasswordAuthenticationToken(username, password);
            Authentication result = authManager.authenticate(token);

            // store authentication in SecurityContext so other threads can pick it up (via BackgroundTask)
            SecurityContextHolder.getContext().setAuthentication(result);

            // debug prints
            System.out.println("Login successful: " + result.getName());
            System.out.println("Authorities: " + result.getAuthorities());

            succeeded = true;
            dialog.dispose();
        } catch (AuthenticationException ex) {
            JOptionPane.showMessageDialog(dialog, "Login failed: " + ex.getMessage(), "Auth", JOptionPane.ERROR_MESSAGE);
            succeeded = false;
        }
    }

    /**
     * Show dialog (modal). Returns true if authentication succeeded.
     */
    public boolean showDialog() {
        dialog.setVisible(true); // blocks until disposed
        return succeeded;
    }
}
