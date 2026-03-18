package com.example.scoremanager.report;

import com.example.scoremanager.model.Student;
import java.util.*;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportGenerator {
    private List<Student> students;

    public ReportGenerator(List<Student> students) {
        this.students = new ArrayList<>(students);
    }

    /**
     * Get all unique subjects from student list
     */
    public List<String> getSubjects() {
        return students.stream()
            .map(Student::getSubject)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    /**
     * Get students ranked by score for a specific subject (highest to lowest)
     */
    public List<StudentRank> getRankingBySubject(String subject) {
        List<StudentRank> ranked = new ArrayList<>();
        List<Student> filtered = students.stream()
            .filter(s -> s.getSubject().equalsIgnoreCase(subject))
            .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
            .collect(Collectors.toList());

        int rank = 1;
        double prevScore = -1;
        for (int i = 0; i < filtered.size(); i++) {
            Student s = filtered.get(i);
            if (i > 0 && s.getScore() < prevScore) {
                rank = i + 1;
            }
            ranked.add(new StudentRank(rank, s.getId(), s.getName(), s.getSubject(), s.getScore()));
            prevScore = s.getScore();
        }
        return ranked;
    }

    /**
     * Get full report for all subjects with rankings
     */
    public String getFullReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(80)).append("\n");
        sb.append("STUDENT SCORE RANKING REPORT\n");
        sb.append("Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sb.append("=".repeat(80)).append("\n\n");

        List<String> subjects = getSubjects();
        if (subjects.isEmpty()) {
            sb.append("No data available.\n");
            return sb.toString();
        }

        for (String subject : subjects) {
            List<StudentRank> ranking = getRankingBySubject(subject);
            sb.append("Subject: ").append(subject).append(" (").append(ranking.size()).append(" students)\n");
            sb.append("-".repeat(80)).append("\n");
            sb.append(String.format("%-6s %-15s %-20s %s\n", "Rank", "ID", "Name", "Score"));
            sb.append("-".repeat(80)).append("\n");

            for (StudentRank sr : ranking) {
                sb.append(String.format("%-6d %-15s %-20s %.2f\n", sr.rank, sr.id, sr.name, sr.score));
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * Get report for a single subject
     */
    public String getSubjectReport(String subject) {
        List<StudentRank> ranking = getRankingBySubject(subject);
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(80)).append("\n");
        sb.append("RANKING: ").append(subject).append("\n");
        sb.append("=".repeat(80)).append("\n");
        sb.append(String.format("%-6s %-15s %-20s %s\n", "Rank", "ID", "Name", "Score"));
        sb.append("-".repeat(80)).append("\n");

        for (StudentRank sr : ranking) {
            sb.append(String.format("%-6d %-15s %-20s %.2f\n", sr.rank, sr.id, sr.name, sr.score));
        }

        if (!ranking.isEmpty()) {
            StudentRank highest = ranking.get(0);
            StudentRank lowest = ranking.get(ranking.size() - 1);
            sb.append("-".repeat(80)).append("\n");
            sb.append(String.format("Highest: %s (%.2f)\n", highest.name, highest.score));
            sb.append(String.format("Lowest: %s (%.2f)\n", lowest.name, lowest.score));
            double avg = ranking.stream().mapToDouble(r -> r.score).average().orElse(0);
            sb.append(String.format("Average: %.2f\n", avg));
        }

        return sb.toString();
    }

    /**
     * Simple ranking entry
     */
    public static class StudentRank {
        public final int rank;
        public final String id;
        public final String name;
        public final String subject;
        public final double score;

        public StudentRank(int rank, String id, String name, String subject, double score) {
            this.rank = rank;
            this.id = id;
            this.name = name;
            this.subject = subject;
            this.score = score;
        }

        @Override
        public String toString() {
            return rank + ". " + name + " (" + id + ") - " + score;
        }
    }
}
