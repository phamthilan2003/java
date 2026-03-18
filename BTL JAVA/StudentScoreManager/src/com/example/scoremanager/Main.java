package com.example.scoremanager;

import com.example.scoremanager.dao.StudentDAO;
import com.example.scoremanager.dao.StudentDAOInterface;
import com.example.scoremanager.ui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Use CSV DAO (no external driver needed)
        final StudentDAOInterface dao = new StudentDAO("data/students.csv");

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(dao);
            frame.setVisible(true);
        });
    }
}
