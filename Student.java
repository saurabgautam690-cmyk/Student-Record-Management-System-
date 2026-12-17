/** Undergraduate student: extends Person with course, GPA, feedback points and status. */
public class Student extends Person {
    public static final String ACTIVE = "ACTIVE", REWARDED = "REWARDED",
            WARNING = "WARNING", PROBATION = "PROBATION";

    private String course;
    private double gpa;
    private int points;       // running total of feedback points
    private String status;    // ACTIVE, REWARDED, WARNING or PROBATION

    public Student(String id, String name, String email, String course, double gpa) {
        this(id, name, email, course, gpa, 0, ACTIVE);
    }

    public Student(String id, String name, String email, String course, double gpa,
                   int points, String status) {
        super(id, name, email);
        setCourse(course);
        setGpa(gpa);
        this.points = points;
        setStatus(status);
    }

    public String getCourse() { return course; }
    public double getGpa() { return gpa; }
    public int getPoints() { return points; }
    public String getStatus() { return status; }

    public void setCourse(String course) {
        if (course == null || course.trim().isEmpty())
            throw new IllegalArgumentException("Course cannot be empty.");
        this.course = course.trim();
    }

    public void setGpa(double gpa) {
        if (gpa < 0.0 || gpa > 4.0)
            throw new IllegalArgumentException("GPA must be between 0.0 and 4.0.");
        this.gpa = gpa;
    }

    public void addPoints(int p) { this.points += p; }

    public void setStatus(String status) {
        if (!(ACTIVE.equals(status) || REWARDED.equals(status)
                || WARNING.equals(status) || PROBATION.equals(status)))
            throw new IllegalArgumentException("Unknown status: " + status);
        this.status = status;
    }

    @Override public String getType() { return "UG"; }

    @Override public String toFileString() {
        return String.join(",", getType(), getId(), getName(), getEmail(), course,
                String.valueOf(gpa), "-", String.valueOf(points), status);
    }

    @Override public String describe() {
        return String.format("%-3s %-5s %-9s %-24s %-9s GPA %.2f %-9s %3d pts",
                getType(), getId(), getName(), getEmail(), course, gpa, status, points);
    }
}
