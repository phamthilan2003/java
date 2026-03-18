package com.example.scoremanager.dao;

import com.example.scoremanager.model.Student;
import java.io.IOException;
import java.util.List;

public interface StudentDAOInterface {
    List<Student> loadAll() throws IOException;
    void saveAll(List<Student> students) throws IOException;

    // history support: list saved snapshots, restore by id, delete snapshot
    class HistoryEntry {
        public final long id;
        public final String timestamp;
        public HistoryEntry(long id, String timestamp) { this.id = id; this.timestamp = timestamp; }
        @Override public String toString() { return id + " - " + timestamp; }
    }

    List<HistoryEntry> getHistory() throws IOException;
    void restoreHistory(long id) throws IOException;
    void deleteHistory(long id) throws IOException;
}
