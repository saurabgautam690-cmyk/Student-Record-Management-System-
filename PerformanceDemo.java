import java.util.*;

/**
 * Demonstrates why a HashMap index is used next to the ArrayList:
 * finding a student by ID with a loop (O(n)) versus a HashMap lookup (O(1)).
 */
public class PerformanceDemo {
    public static void main(String[] args) throws Exception {
        int n = 100_000, lookups = 2_000;
        StudentManager m = new StudentManager();
        for (int i = 0; i < n; i++)
            m.add(new Student("ID" + i, "Name" + i, "n" + i + "@aibm.edu.au", "IT", 3.0));
        Random rnd = new Random(1);
        String[] ids = new String[lookups];
        for (int i = 0; i < lookups; i++) ids[i] = "ID" + rnd.nextInt(n);

        long t1 = System.nanoTime();
        for (String id : ids) m.findByLinearScan(id);           // loop through the ArrayList
        long listMs = (System.nanoTime() - t1) / 1_000_000;

        long t2 = System.nanoTime();
        for (String id : ids) m.searchById(id);                  // HashMap lookup
        long mapMs = (System.nanoTime() - t2) / 1_000_000;

        System.out.println("Records stored: " + n + ", lookups by ID: " + lookups);
        System.out.println("ArrayList loop search : " + listMs + " ms");
        System.out.println("HashMap index lookup  : " + mapMs + " ms");
    }
}
