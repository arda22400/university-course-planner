package planner.model;

/** One university course. Immutable; identified by its code (for example "CS201"). */
public final class Course {
    private final String code;
    private final String name;
    private final int credits;

    public Course(String code, String name, int credits) {
        this.code = normalize(code);
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Course name is empty.");
        if (name.contains(";")) throw new IllegalArgumentException("Course name must not contain ';'.");
        if (credits < 1 || credits > 30) throw new IllegalArgumentException("Credits must be between 1 and 30.");
        this.name = name.trim();
        this.credits = credits;
    }

    /** Codes are compared in upper case without surrounding spaces, so " cs201" equals "CS201". */
    public static String normalize(String code) {
        if (code == null || !code.trim().matches("[A-Za-z0-9_-]+"))
            throw new IllegalArgumentException("Invalid course code: use letters, digits, '-' or '_'.");
        return code.trim().toUpperCase(java.util.Locale.ROOT);
    }

    public String code()  { return code; }
    public String name()  { return name; }
    public int credits()  { return credits; }

    @Override public String toString() {
        return String.format("%-8s %s (%d cr)", code, name, credits);
    }
}
