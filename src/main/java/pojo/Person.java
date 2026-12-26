package pojo;

/** An employee a test made, with the account to log in with (empty when there is none). */
public record Person(int empNumber, String employeeId, String firstName, String middleName, String lastName, int userId, String username,
                     String password) {

    /** "Anna Maria Test", as the application writes it in lists and suggestions. */
    public String fullName() {
        return middleName.isEmpty() ? firstName + " " + lastName : firstName + " " + middleName + " " + lastName;
    }

    /** The name without the middle name. */
    public String shortName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return fullName();
    }
}
