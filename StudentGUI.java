package com.kishore.sms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class StudentGUI extends JFrame {

    JTextField rollField, nameField, marksField, searchField;
    DefaultTableModel model;
    JTable table;
    ArrayList<Student> list = new ArrayList<>();
    Connection con;

    // 🔌 DATABASE CONNECTION
    void connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/studentdb",
                    "root",
                    "root123"   // ✅ your password
            );

            System.out.println("Connected to DB!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 📂 LOAD FROM DATABASE
    void loadFromDB() {
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM students");

            while (rs.next()) {
                int roll = rs.getInt("roll");
                String name = rs.getString("name");
                int marks = rs.getInt("marks");

                list.add(new Student(roll, name, marks));
                model.addRow(new Object[]{roll, name, marks});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🏗️ CONSTRUCTOR
    StudentGUI() {

        connectDB();   // ✅ connect DB

        setTitle("Student Management System");
        setSize(750, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // 🔹 FORM PANEL
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        rollField = new JTextField();
        nameField = new JTextField();
        marksField = new JTextField();
        searchField = new JTextField();

        JButton addBtn = new JButton("Add");
        JButton deleteBtn = new JButton("Delete");
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");

        panel.add(new JLabel("Roll:"));
        panel.add(rollField);

        panel.add(new JLabel("Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Marks:"));
        panel.add(marksField);

        panel.add(addBtn);
        panel.add(deleteBtn);

        panel.add(new JLabel("Search Roll:"));
        panel.add(searchField);

        add(panel, BorderLayout.NORTH);

        // 🔹 TABLE
        model = new DefaultTableModel(new String[]{"Roll", "Name", "Marks"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 🔹 BOTTOM PANEL
        JPanel bottom = new JPanel();
        bottom.add(searchBtn);
        bottom.add(clearBtn);
        add(bottom, BorderLayout.SOUTH);

        // 🔧 LOAD DATA
        loadFromDB();

        // 🔘 BUTTON ACTIONS

        // ➕ ADD
        addBtn.addActionListener(e -> addStudent());

        // ❌ DELETE
        deleteBtn.addActionListener(e -> deleteStudent());

        // 🔍 SEARCH
        searchBtn.addActionListener(e -> searchStudent());

        // 🧹 CLEAR
        clearBtn.addActionListener(e -> clearFields());

        setVisible(true);
    }

    // ➕ ADD STUDENT
    void addStudent() {
        try {
            int roll = Integer.parseInt(rollField.getText());
            String name = nameField.getText();
            int marks = Integer.parseInt(marksField.getText());

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO students VALUES (?, ?, ?)"
            );

            ps.setInt(1, roll);
            ps.setString(2, name);
            ps.setInt(3, marks);

            ps.executeUpdate();

            model.addRow(new Object[]{roll, name, marks});
            list.add(new Student(roll, name, marks));

            clearFields();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // ❌ DELETE
    void deleteStudent() {
        int selected = table.getSelectedRow();

        if (selected >= 0) {
            int roll = list.get(selected).roll;

            try {
                PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM students WHERE roll=?"
                );
                ps.setInt(1, roll);
                ps.executeUpdate();

                list.remove(selected);
                model.removeRow(selected);

            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Select a row!");
        }
    }

    // 🔍 SEARCH
    void searchStudent() {
        try {
            int roll = Integer.parseInt(searchField.getText());

            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).roll == roll) {
                    table.setRowSelectionInterval(i, i);
                    return;
                }
            }

            JOptionPane.showMessageDialog(this, "Not found!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid input!");
        }
    }

    // 🧹 CLEAR
    void clearFields() {
        rollField.setText("");
        nameField.setText("");
        marksField.setText("");
        searchField.setText("");
    }

    // 🚀 MAIN METHOD
    public static void main(String[] args) {
        try {
            com.formdev.flatlaf.FlatDarkLaf.setup(); // optional modern UI
        } catch (Exception e) {}

        new StudentGUI();
    }
}