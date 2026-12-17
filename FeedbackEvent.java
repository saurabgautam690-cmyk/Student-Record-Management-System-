/** A positive or negative feedback event waiting in the queue for the next periodic evaluation. */
public class FeedbackEvent {
    private final String studentId;
    private final int points;      // positive = reward points, negative = penalty points
    private final String note;

    public FeedbackEvent(String studentId, int points, String note) {
        this.studentId = studentId;
        this.points = points;
        this.note = note;
    }

    public String getStudentId() { return studentId; }
    public int getPoints() { return points; }
    public String getNote() { return note; }
    public boolean isPositive() { return points > 0; }

    @Override public String toString() {
        return (isPositive() ? "+" : "") + points + " pts for " + studentId + " (" + note + ")";
    }
}
