package com.example.scoremanager.model;

public class Student {
    private String id;
    private String name;
    private String subject;
    private double score;

    public Student() {}

    public Student(String id, String name, String subject, double score) {
        this.id = id;
        this.name = name;
        this.subject = subject;
        this.score = score;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public String toCSV() {
        return escape(id) + "," + escape(name) + "," + escape(subject) + "," + score;
    }

    public static Student fromCSV(String line) {
        // simple CSV parser that handles quoted fields and commas inside quotes
        java.util.List<String> cols = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                // handle escaped double-quote inside quoted field ("" -> ")
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"');
                    i++; // skip next quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                cols.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        cols.add(cur.toString());

        if (cols.size() < 4) return null;
        Student s = new Student();
        s.id = unescape(cols.get(0));
        s.name = unescape(cols.get(1));
        s.subject = unescape(cols.get(2));
        try { s.score = Double.parseDouble(cols.get(3)); } catch (Exception e) { s.score = 0; }
        return s;
    }

    private static String escape(String v) {
        if (v == null) return "";
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    private static String unescape(String v) {
        if (v == null) return "";
        v = v.trim();
        if (v.startsWith("\"") && v.endsWith("\"")) {
            v = v.substring(1, v.length()-1).replace("\"\"", "\"");
        }
        return v;
    }
}
