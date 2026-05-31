// child class of user
// enhancement - getters, setters, inheritance, encapsulation
public class Student extends User {
    // contain extra info - date of birth
    private String dob;

    public Student(int id, String username, String firstName, String lastName, String dob, String password) {
        super(id, username, firstName, lastName, password);
        this.dob = dob;
    }

    // getters - gets data
    public String getDob() { return dob; }
    public int getStudentId() { return id; } // keeps existing code working

    // setters - mostly used when admin updates student info to keep object in sync with database
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setDob(String dob) { this.dob = dob; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }

    @Override public String getRole() { return "Student"; } // overrides user to display role of student
}