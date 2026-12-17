/** Postgraduate student: a Student with an extra research topic (inheritance). */
public class PostgraduateStudent extends Student {
    private String researchTopic;

    public PostgraduateStudent(String id, String name, String email,
                               String course, double gpa, String researchTopic) {
        this(id, name, email, course, gpa, researchTopic, 0, ACTIVE);
    }

    public PostgraduateStudent(String id, String name, String email, String course,
                               double gpa, String researchTopic, int points, String status) {
        super(id, name, email, course, gpa, points, status);
        this.researchTopic = researchTopic;
    }

    public String getResearchTopic() { return researchTopic; }
    public void setResearchTopic(String t) { this.researchTopic = t; }

    @Override public String getType() { return "PG"; }

    @Override public String toFileString() {
        return String.join(",", getType(), getId(), getName(), getEmail(), getCourse(),
                String.valueOf(getGpa()), researchTopic, String.valueOf(getPoints()), getStatus());
    }

    @Override public String describe() {
        return super.describe() + " | Research: " + researchTopic;
    }
}
