// child class of user
// enhancement - getters, inheritance
public class Parent extends User {
    // constructor: values needed to create this object
    public Parent(int id, String username, String firstName, String lastName, String password) {
        super(id, username, firstName, lastName, password);
    }

    @Override public String getRole() { return "Parent"; } // overrides user to display role of parent
}