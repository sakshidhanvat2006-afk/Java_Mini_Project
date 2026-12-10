/** A student taking the examination (Inheritance + Encapsulation). */
public class Student extends Person {
    private final String rollNumber;

    public Student(String name, String rollNumber) {
        super(name);
        this.rollNumber = rollNumber;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    @Override
    public String getDisplayName() {
        return getName() + "  |  Roll No: " + rollNumber;
    }
}
