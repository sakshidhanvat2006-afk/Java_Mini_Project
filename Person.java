/** Abstract base class for any person using the system (Abstraction). */
public abstract class Person {
    private final String name;

    protected Person(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** Each subclass decides how it is displayed (Polymorphism). */
    public abstract String getDisplayName();
}
