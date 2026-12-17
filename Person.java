/** Abstract base class: common data and behaviour for every person in the system. */
public abstract class Person {
    private final String id;
    private String name;
    private String email;

    public Person(String id, String name, String email) {
        this.id = id;
        setName(name);
        setEmail(email);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name cannot be empty.");
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
            throw new IllegalArgumentException("Invalid email format: " + email);
        this.email = email.trim();
    }

    /** Each subclass states what kind of person it is (polymorphism). */
    public abstract String getType();

    /** Each subclass produces its own CSV line for the text file. */
    public abstract String toFileString();

    /** Each subclass describes itself for display. */
    public abstract String describe();

    @Override
    public String toString() { return describe(); }
}
