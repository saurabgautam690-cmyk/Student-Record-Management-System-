import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/** Holds all records in memory and performs CRUD, queries, feedback and periodic evaluation. */
public class StudentManager {
    // ArrayList: ordered list of all record objects (easy to loop, sort and display).
    private final List<Person> records = new ArrayList<>();
    // HashMap: ID -> record, so lookup by ID is O(1) instead of looping through the list.
    private final Map<String, Person> index = new HashMap<>();
    // Queue (FIFO): feedback events wait here and are processed in the order they arrived.
    private final Queue<FeedbackEvent> pendingEvents = new LinkedList<>();
    // Deque used as a stack: remembers deleted records so the last delete can be undone.
    private final Deque<Person> deletedStack = new ArrayDeque<>();

    // thresholds used by the periodic evaluation
    public static final int REWARD_POINTS = 10, WARNING_POINTS = -5, PROBATION_POINTS = -10;

    // ---------- CRUD ----------
    public void add(Person p) throws DuplicateRecordException {
        if (index.containsKey(p.getId())) throw new DuplicateRecordException(p.getId());
        records.add(p);
        index.put(p.getId(), p);
    }

    public Person get(String id) throws RecordNotFoundException {
        Person p = index.get(id);
        if (p == null) throw new RecordNotFoundException(id);
        return p;
    }

    public void update(String id, String name, String email, String course, Double gpa)
            throws RecordNotFoundException {
        Person p = get(id);
        if (name != null && !name.isBlank()) p.setName(name);
        if (email != null && !email.isBlank()) p.setEmail(email);
        if (p instanceof Student s) {
            if (course != null && !course.isBlank()) s.setCourse(course);
            if (gpa != null) s.setGpa(gpa);
        }
    }

    public void delete(String id) throws RecordNotFoundException {
        Person p = get(id);
        records.remove(p);
        index.remove(id);
        deletedStack.push(p);
    }

    public Person undoDelete() {
        if (deletedStack.isEmpty()) return null;
        Person p = deletedStack.pop();
        records.add(p);
        index.put(p.getId(), p);
        return p;
    }

    public List<Person> getAll() { return new ArrayList<>(records); }

    public void replaceAll(List<Person> loaded) {
        records.clear();
        index.clear();
        for (Person p : loaded) {
            if (!index.containsKey(p.getId())) { records.add(p); index.put(p.getId(), p); }
        }
    }

    // ---------- queries ----------
    public List<Person> searchById(String id) {
        List<Person> r = new ArrayList<>();
        Person p = index.get(id);
        if (p != null) r.add(p);
        return r;
    }

    public List<Person> searchByName(String text) {
        return records.stream()
                .filter(p -> p.getName().toLowerCase().contains(text.toLowerCase()))
                .collect(Collectors.toList());
    }

    /** Used by the GUI search box: matches an exact ID or part of a name. */
    public List<Person> searchByIdOrName(String text) {
        List<Person> r = searchById(text.trim());
        for (Person p : searchByName(text.trim())) if (!r.contains(p)) r.add(p);
        return r;
    }

    public List<Person> searchByCourse(String course) {
        return records.stream()
                .filter(p -> p instanceof Student s && s.getCourse().equalsIgnoreCase(course))
                .collect(Collectors.toList());
    }

    public List<Person> searchByMinGpa(double min) {
        return records.stream()
                .filter(p -> p instanceof Student s && s.getGpa() >= min)
                .collect(Collectors.toList());
    }

    public List<Person> searchByStatus(String status) {
        return records.stream()
                .filter(p -> p instanceof Student s && s.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    public List<Person> sortedByGpa() {
        List<Person> list = getAll();
        list.sort((a, b) -> Double.compare(((Student) b).getGpa(), ((Student) a).getGpa()));
        return list;
    }

    /** Slow search that loops through the list (used only to compare speed with the HashMap). */
    public Person findByLinearScan(String id) {
        for (Person p : records) if (p.getId().equals(id)) return p;
        return null;
    }

    // ---------- feedback, rewards and penalties ----------
    /** Adds a positive or negative feedback event to the queue. */
    public int addFeedback(String id, boolean positive, int points, String note)
            throws RecordNotFoundException {
        get(id); // must exist
        if (points <= 0) throw new IllegalArgumentException("Points must be greater than 0.");
        pendingEvents.add(new FeedbackEvent(id, positive ? points : -points,
                (note == null || note.isBlank()) ? "no note" : note.trim()));
        return pendingEvents.size();
    }

    public int getPendingCount() { return pendingEvents.size(); }

    /**
     * Periodic evaluation: (1) apply every queued event in first-in-first-out order,
     * (2) check every student's status, (3) carry out rewards or penalties.
     * Returns a list of transaction lines describing what happened.
     */
    public List<String> runEvaluation() {
        List<String> log = new ArrayList<>();
        String date = LocalDate.now().toString();
        while (!pendingEvents.isEmpty()) {
            FeedbackEvent e = pendingEvents.poll();
            Person p = index.get(e.getStudentId());
            if (p instanceof Student s) {
                s.addPoints(e.getPoints());
                log.add(date + " EVENT   " + s.getId() + " " + s.getName() + ": " + e);
            } else {
                log.add(date + " SKIPPED " + e.getStudentId() + ": record no longer exists");
            }
        }
        for (Person p : records) {
            if (!(p instanceof Student s)) continue;
            String old = s.getStatus();
            int pts = s.getPoints();
            String now = pts >= REWARD_POINTS ? Student.REWARDED
                    : pts <= PROBATION_POINTS ? Student.PROBATION
                    : pts <= WARNING_POINTS ? Student.WARNING : Student.ACTIVE;
            if (now.equals(old)) continue;
            double oldGpa = s.getGpa();
            String action;
            switch (now) {
                case Student.REWARDED -> {
                    s.setGpa(round2(Math.min(4.0, oldGpa + 0.1)));
                    action = "REWARD  merit award, GPA " + fmt(oldGpa) + " -> " + fmt(s.getGpa());
                }
                case Student.PROBATION -> {
                    s.setGpa(round2(Math.max(0.0, oldGpa - 0.1)));
                    action = "PENALTY placed on probation, GPA " + fmt(oldGpa) + " -> " + fmt(s.getGpa());
                }
                case Student.WARNING -> action = "PENALTY warning issued";
                default -> action = "STATUS  returned to ACTIVE";
            }
            s.setStatus(now);
            log.add(date + " " + action + " | " + s.getId() + " " + s.getName()
                    + " (" + pts + " pts, " + old + " -> " + now + ")");
        }
        return log;
    }

    /** Rounds to 2 decimals so values like 3.6999999999999997 are never saved. */
    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }

    private static String fmt(double g) { return String.format("%.2f", g); }
}
