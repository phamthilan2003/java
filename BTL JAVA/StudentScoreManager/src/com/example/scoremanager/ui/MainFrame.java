package com.example.scoremanager.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane; // Import mới
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.example.scoremanager.dao.StudentDAOInterface;
import com.example.scoremanager.model.Student;

public class MainFrame extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private StudentDAOInterface dao;
    private java.util.List<Student> students = new ArrayList<>();

    public MainFrame(StudentDAOInterface dao) {
        super("Student Score Manager");
        this.dao = dao;
        initUI();
        loadData();
        setSize(1000, 600); // Tăng kích thước cửa sổ để phù hợp với giao diện mới
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void showHistoryDialog() {
        try {
            java.util.List<com.example.scoremanager.dao.StudentDAOInterface.HistoryEntry> hist = dao.getHistory();
            if (hist.isEmpty()) { JOptionPane.showMessageDialog(this, "No history entries"); return; }

            DefaultListModel<com.example.scoremanager.dao.StudentDAOInterface.HistoryEntry> listModel = new DefaultListModel<>();
            for (com.example.scoremanager.dao.StudentDAOInterface.HistoryEntry h : hist) listModel.addElement(h);
            JList<com.example.scoremanager.dao.StudentDAOInterface.HistoryEntry> jlist = new JList<>(listModel);
            jlist.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            JScrollPane sp = new JScrollPane(jlist);

            int option = JOptionPane.showOptionDialog(this, sp, "History", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, new Object[]{"Restore","Delete","Close"}, "Restore");
            if (option == 0) {
                com.example.scoremanager.dao.StudentDAOInterface.HistoryEntry sel = jlist.getSelectedValue();
                if (sel == null) { JOptionPane.showMessageDialog(this, "Select an entry first"); return; }
                int ok = JOptionPane.showConfirmDialog(this, "Restore selected snapshot? This will overwrite current data.", "Confirm", JOptionPane.YES_NO_OPTION);
                if (ok == JOptionPane.YES_OPTION) {
                    dao.restoreHistory(sel.id);
                    loadData();
                }
            } else if (option == 1) {
                com.example.scoremanager.dao.StudentDAOInterface.HistoryEntry sel = jlist.getSelectedValue();
                if (sel == null) { JOptionPane.showMessageDialog(this, "Select an entry first"); return; }
                int ok = JOptionPane.showConfirmDialog(this, "Delete selected snapshot?","Confirm", JOptionPane.YES_NO_OPTION);
                if (ok == JOptionPane.YES_OPTION) {
                    dao.deleteHistory(sel.id);
                    // Không cần loadData() ở đây nếu việc xóa không ảnh hưởng đến dữ liệu hiện tại
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "History operation failed: " + ex.getMessage());
        }
    }

    private void initUI() {
        model = new DefaultTableModel(new Object[]{"ID","Name","Subject","Score"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        JScrollPane tableScrollPane = new JScrollPane(table);

        // --- 1. Khởi tạo JTabbedPane ---
        JTabbedPane tabbedPane = new JTabbedPane();

        // --- 2. Panel Quản lý Sinh viên ---
        JPanel studentManagementPanel = new JPanel(new BorderLayout(10, 10)); // Thêm khoảng cách

        // Nút thao tác chính (CRUD)
        JPanel crudButtons = new JPanel(new GridLayout(1, 3, 10, 0));
        JButton addBtn = new JButton("➕ Thêm");
        JButton editBtn = new JButton("✏️ Sửa");
        JButton delBtn = new JButton("❌ Xóa");
        crudButtons.add(addBtn);
        crudButtons.add(editBtn);
        crudButtons.add(delBtn);

        // Nút hệ thống (Save, Load, History, Report, Exit)
        JPanel systemButtons = new JPanel(new GridLayout(1, 5, 10, 0));
        JButton loadBtn = new JButton("📥 Tải");
        JButton saveBtn = new JButton("💾 Lưu");
        JButton historyBtn = new JButton("🕒 Lịch sử");
        JButton reportBtn = new JButton("📊 Báo cáo");
        JButton exitBtn = new JButton("🚪 Thoát");
        systemButtons.add(loadBtn);
        systemButtons.add(saveBtn);
        systemButtons.add(historyBtn);
        systemButtons.add(reportBtn);
        systemButtons.add(exitBtn);

        // Kết hợp các nút vào một panel chung ở phía dưới
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.add(crudButtons, BorderLayout.WEST); // Nút CRUD bên trái
        bottomPanel.add(systemButtons, BorderLayout.EAST); // Nút Hệ thống bên phải

        // Cài đặt Panel Quản lý
        studentManagementPanel.add(tableScrollPane, BorderLayout.CENTER);
        studentManagementPanel.add(bottomPanel, BorderLayout.SOUTH);

        // --- 3. Panel Báo cáo (Hiển thị thông báo hoặc tùy chọn) ---
        JPanel reportPanel = new JPanel(new BorderLayout());
        reportPanel.add(new JLabel("<html><h3 style='text-align: center;'>Sử dụng nút '📊 Báo cáo' trong tab Quản lý để xem các tùy chọn báo cáo chi tiết.</h3></html>", JLabel.CENTER), BorderLayout.CENTER);

        // --- 4. Thêm các panel vào TabbedPane ---
        tabbedPane.addTab("🧑‍🎓 Quản lý Điểm", studentManagementPanel);
        tabbedPane.addTab("📊 Tóm tắt", reportPanel);

        // --- 5. Thiết lập Frame chính ---
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(tabbedPane, BorderLayout.CENTER);

        // --- 6. Thêm Listeners (Giữ nguyên logic cũ) ---
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        delBtn.addActionListener(e -> onDelete());
        loadBtn.addActionListener(e -> loadData());
        saveBtn.addActionListener(e -> saveData());
        historyBtn.addActionListener(e -> showHistoryDialog());
        reportBtn.addActionListener(e -> showReportDialog());
        exitBtn.addActionListener(e -> dispose());
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Student s : students) model.addRow(new Object[]{s.getId(), s.getName(), s.getSubject(), s.getScore()});
    }

    private void onAdd() {
        Student s = showEditDialog(null);
        if (s != null) { students.add(s); refreshTable(); }
    }

    private void onEdit() {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        Student old = students.get(r);
        Student edited = showEditDialog(old);
        if (edited != null) {
            // Cập nhật sinh viên trong danh sách
            students.set(r, edited);
            refreshTable();
        }
    }

    private void onDelete() {
        int r = table.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Delete selected record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) { students.remove(r); refreshTable(); }
    }

    private Student showEditDialog(Student s) {
        JTextField idF = new JTextField();
        JTextField nameF = new JTextField();
        JTextField subjF = new JTextField();
        JTextField scoreF = new JTextField();

        // Nếu là Edit, điền dữ liệu cũ vào form
        if (s != null) {
            idF.setText(s.getId());
            nameF.setText(s.getName());
            subjF.setText(s.getSubject());
            scoreF.setText(String.valueOf(s.getScore()));
        }

        JPanel p = new JPanel(new GridLayout(0,1));
        p.add(new JLabel("ID:")); p.add(idF);
        p.add(new JLabel("Name:")); p.add(nameF);
        p.add(new JLabel("Subject:")); p.add(subjF);
        p.add(new JLabel("Score:")); p.add(scoreF);

        int ok = JOptionPane.showConfirmDialog(this, p, s == null ? "Add Student" : "Edit Student", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (ok != JOptionPane.OK_OPTION) return null;

        String id = idF.getText().trim();
        String name = nameF.getText().trim();
        String subj = subjF.getText().trim();
        double sc = 0;

        try {
            sc = Double.parseDouble(scoreF.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid score, set to 0");
        }

        return new Student(id, name, subj, sc);
    }

    private void loadData() {
        try {
            students = dao.loadAll();
            refreshTable();
            JOptionPane.showMessageDialog(this, "Data loaded successfully.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Load failed: " + ex.getMessage());
        }
    }

    private void saveData() {
        try {
            dao.saveAll(students);
            JOptionPane.showMessageDialog(this, "Saved successfully");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage());
        }
    }

    private void showReportDialog() {
        // Cần giả định ReportGenerator đã được triển khai đầy đủ
        com.example.scoremanager.report.ReportGenerator report = new com.example.scoremanager.report.ReportGenerator(students);
        List<String> subjects = report.getSubjects();
        if (subjects.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No data to report");
            return;
        }

        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (String subj : subjects) listModel.addElement(subj);
        JList<String> jlist = new JList<>(listModel);
        jlist.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jlist.setSelectedIndex(0);
        JScrollPane sp = new JScrollPane(jlist);

        int option = JOptionPane.showOptionDialog(this, sp, "Select Subject to Report", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, new Object[]{"View Full Report","View Subject Report","Export to File","Close"}, "View Full Report");

        if (option == 0) {
            String fullReport = report.getFullReport();
            showReportText("Full Report", fullReport);
        } else if (option == 1) {
            String subj = jlist.getSelectedValue();
            if (subj != null) {
                String subjReport = report.getSubjectReport(subj);
                showReportText("Report: " + subj, subjReport);
            }
        } else if (option == 2) {
            exportReportToFile(report);
        }
    }

    private void showReportText(String title, String text) {
        JTextArea ta = new JTextArea(text);
        ta.setEditable(false);
        ta.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12)); // Tăng font size
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new java.awt.Dimension(750, 550)); // Tăng kích thước hộp thoại
        JOptionPane.showMessageDialog(this, sp, title, JOptionPane.PLAIN_MESSAGE);
    }

    private void exportReportToFile(com.example.scoremanager.report.ReportGenerator report) {
        javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
        fc.setSelectedFile(new java.io.File("student_report.txt"));
        int ret = fc.showSaveDialog(this);
        if (ret != javax.swing.JFileChooser.APPROVE_OPTION) return;

        try {
            java.io.File file = fc.getSelectedFile();
            String text = report.getFullReport();
            java.nio.file.Files.write(file.toPath(), text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(this, "Report exported to " + file.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
        }
    }
}