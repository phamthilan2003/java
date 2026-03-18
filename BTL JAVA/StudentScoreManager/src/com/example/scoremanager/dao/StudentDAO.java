package com.example.scoremanager.dao;

import com.example.scoremanager.model.Student;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.io.IOException;

public class StudentDAO implements StudentDAOInterface {
    private final Path file;

    public StudentDAO(String filePath) {
        this.file = Paths.get(filePath);
    }

    @Override
    public List<Student> loadAll() throws IOException {
        List<Student> out = new ArrayList<>();
        if (!Files.exists(file)) return out;
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (String l : lines) {
            if (l.trim().isEmpty()) continue;
            Student s = Student.fromCSV(l);
            if (s != null) out.add(s);
        }
        return out;
    }

    @Override
    public void saveAll(List<Student> students) throws IOException {
        if (!Files.exists(file.getParent())) {
            Files.createDirectories(file.getParent());
        }
        List<String> lines = new ArrayList<>();
        for (Student s : students) lines.add(s.toCSV());
        Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @Override
    public List<HistoryEntry> getHistory() throws IOException {
        List<HistoryEntry> out = new ArrayList<>();
        Path histDir = file.getParent().resolve("history");
        if (!Files.exists(histDir)) return out;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(histDir, "*.csv")) {
            for (Path p : ds) {
                String name = p.getFileName().toString();
                // filename format: yyyyMMddHHmmss.csv
                String ts = name.substring(0, name.length()-4);
                long id = 0;
                try { id = Long.parseLong(ts); } catch (Exception e) { id = p.toFile().lastModified(); }
                out.add(new HistoryEntry(id, ts));
            }
        }
        // sort descending by id (newest first)
        out.sort((a,b)-> Long.compare(b.id,a.id));
        return out;
    }

    @Override
    public void restoreHistory(long id) throws IOException {
        Path histDir = file.getParent().resolve("history");
        if (!Files.exists(histDir)) throw new IOException("No history directory");
        Path target = null;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(histDir, "*.csv")) {
            for (Path p : ds) {
                String name = p.getFileName().toString();
                String ts = name.substring(0, name.length()-4);
                long nid = 0;
                try { nid = Long.parseLong(ts); } catch (Exception ex) { nid = p.toFile().lastModified(); }
                if (nid == id) { target = p; break; }
            }
        }
        if (target == null) throw new IOException("History entry not found: " + id);
        // copy snapshot to main file
        List<String> lines = Files.readAllLines(target, StandardCharsets.UTF_8);
        if (!Files.exists(file.getParent())) Files.createDirectories(file.getParent());
        Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @Override
    public void deleteHistory(long id) throws IOException {
        Path histDir = file.getParent().resolve("history");
        if (!Files.exists(histDir)) return;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(histDir, "*.csv")) {
            for (Path p : ds) {
                String name = p.getFileName().toString();
                String ts = name.substring(0, name.length()-4);
                long nid = 0;
                try { nid = Long.parseLong(ts); } catch (Exception ex) { nid = p.toFile().lastModified(); }
                if (nid == id) { Files.deleteIfExists(p); return; }
            }
        }
    }
}
