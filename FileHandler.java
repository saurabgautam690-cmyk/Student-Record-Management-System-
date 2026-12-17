import java.io.*;
import java.util.*;

/** Reads and writes records to text files. */
public class FileHandler {

    public static List<Person> load(String path) throws IOException {
        List<Person> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                try {
                    list.add(parse(line));
                } catch (RuntimeException e) {
                    System.out.println("Skipping bad line " + lineNo + ": " + e.getMessage());
                }
            }
        }
        return list;
    }

    // Line format: type,id,name,email,course,gpa,researchTopic,points,status
    private static Person parse(String line) {
        String[] f = line.split(",");
        if (f.length < 7) throw new IllegalArgumentException("expected at least 7 fields but found " + f.length);
        double gpa = Double.parseDouble(f[5].trim());
        int points = f.length >= 9 ? Integer.parseInt(f[7].trim()) : 0;
        String status = f.length >= 9 ? f[8].trim() : Student.ACTIVE;
        if (f[0].equals("PG"))
            return new PostgraduateStudent(f[1], f[2], f[3], f[4], gpa, f[6], points, status);
        return new Student(f[1], f[2], f[3], f[4], gpa, points, status);
    }

    public static void save(String path, Collection<Person> people) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (Person p : people) pw.println(p.toFileString());
        }
    }

    public static void saveQueryResults(String path, String title, List<Person> results) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path, true))) {
            pw.println("=== " + title + " (" + results.size() + " result(s)) ===");
            for (Person p : results) pw.println(p.describe());
            pw.println();
        }
    }

    /** Appends the transactions of one evaluation run to the transaction log file. */
    public static void appendTransactions(String path, List<String> lines) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path, true))) {
            for (String l : lines) pw.println(l);
        }
    }
}
