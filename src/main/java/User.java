// user object, gives basic user details
// enhancement - getters, inheritance
public class User {
    // protected means that these variables can only be shared within this class and child classes
    protected int id;
    protected String username;
    protected String firstName;
    protected String lastName;
    protected String password;

    // constructor to build object
    public User(int id, String username, String firstName, String lastName, String password) {
        this.id = id;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.password = password;
    }

    // gets info of object
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPassword() { return password; }
    public String getRole() { return "User"; } // overrided by child classes
}