package com.example.Emp.ui; // adjust if your package is different

import com.example.Emp.dto.Employee;
import com.example.Emp.service.EmployeeService;
import com.example.Emp.util.BackgroundTask;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Window that lists all employees using a JTable.
 * Uses BackgroundTask to load data off the EDT (and propagate SecurityContext).
 */
public class ViewAllEmployeesWindow {
    private final JFrame owner;
    private final EmployeeService service;
    private final JDialog dialog;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public ViewAllEmployeesWindow(JFrame owner, EmployeeService service) {
        this.owner = owner;
        this.service = service;
        dialog = new JDialog(owner, "All Employees", true);

        tableModel = new DefaultTableModel(new Object[]{
                "ID", "First", "Last", "Email", "Department", "Position", "HireDate", "Salary"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSelectionAllowed(true);

        // cell renderer to alternate row background and show selection color
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final Color even = new Color(0xF7F7F7); // light gray
            private final Color odd = Color.WHITE;
            private final Color selected = new Color(0xCDE8FF); // selected blue-ish

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(selected);
                } else {
                    c.setBackground((row % 2 == 0) ? even : odd);
                }
                return c;
            }
        });

        JButton refreshBtn = new JButton("Refresh");
        JButton editSelected = new JButton("Edit Selected");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(refreshBtn);
        top.add(editSelected);

        dialog.getContentPane().add(top, BorderLayout.NORTH);
        dialog.getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.setSize(900, 400);
        dialog.setLocationRelativeTo(owner);

        refreshBtn.addActionListener(e -> refreshTable());

        editSelected.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel < 0) {
                JOptionPane.showMessageDialog(dialog, "Select a row first");
                return;
            }
            // model index = view index if you don't reorder/sort; if you use sorting, convert:
            int modelIndex = table.convertRowIndexToModel(sel);
            Long id = (Long) tableModel.getValueAt(modelIndex, 0);
            new UpdateEmployeeDialog((JFrame) dialog.getOwner(), service, id).open();
            // refresh after edit
            refreshTable();
        });
    }

    public void open() {
        refreshTable();
        dialog.setVisible(true);
    }

    private void refreshTable() {
        BackgroundTask.execute(() -> service.listAll(),
                (List<Employee> list) -> {
                    tableModel.setRowCount(0);
                    for (Employee e : list) {
                        tableModel.addRow(new Object[]{
                                e.getId(),
                                e.getFirstName(),
                                e.getLastName(),
                                e.getEmail(),
                                e.getDepartment(),
                                e.getPosition(),
                                e.getHireDate(),
                                (e.getSalary() == null ? "" : e.getSalary().toPlainString())
                        });
                    }
                },
                (err) -> {
                    if (err instanceof org.springframework.security.access.AccessDeniedException) {
                        JOptionPane.showMessageDialog(dialog, "Access denied: insufficient permissions", "Forbidden", JOptionPane.WARNING_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Failed to load: " + err.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
    }
}
