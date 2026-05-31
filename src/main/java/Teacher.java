// child class of user
// enhancement - getters, inheritance
public class Teacher extends User {
    // contains extra info - subject
    private String subject;

    public Teacher(int id, String username, String firstName, String lastName, String password, String subject) {
        super(id, username, firstName, lastName, password);
        this.subject = subject;
    }

    public String getSubject() { return subject; }

    @Override public String getRole() { return "Teacher"; } // overrides user role to display role of teacher
}
