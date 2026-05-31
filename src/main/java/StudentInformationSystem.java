/*

Anoushka Rane
May 24 - May 30 (took 20+ hours of work btw..)
Assignment 4 - StudentInformationSystem

Enhancements:
    Student window
    - view marks organized by subject 
    - best to worst subject average ranking
    - pass/fail field for each subject

    Admin window
    - Toggle editing on and off
    - Search feature in user list

    Teacher window
    - exists!
    - separate accounts for each teacher
    - each teacher is assigned to one subject and can add/delete marks of that subject
    - best to worst student average ranking in teacher's assigned subject
    - can update status of student with comment (e.g. Doing great, could do better, etc)
    - pass/fail field for each student

    Parent window
    - exists!
    - view their children's marks organized by subject
    - can have multiple children
    - pass/fail field for each child and for each subject
    - can generate a word document report card summarizing childs info, marks, comments, organized by subject 
        - had to make this a maven project due to that feature
        - side note: ignore the red lines and errors (its because of maven).. the program works fine

    Getters
    - used in user, student, teacher, parent, subject objects to get info

    Setters
    - used in student object to keep it in sync with the database

    Inheritance
    - used to make child classes of user 

    Encapsulation
    - student object
    - can get, set, and construct everything related to studen in it

    Logout button
    - in each window
    - idk if this counts as an enhancement??
    
*/

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.io.FileOutputStream;

// for generating word file
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

public class StudentInformationSystem {

    // class to store student information temporarily
    private static Student student;

    public static void main(String[] args) throws Exception {

        // triggers function to create the first window - the login portal
        SwingUtilities.invokeLater(() -> {
            loginWindow();
        });
    }

    // Creates logout button, takes window frame as parameter
    static void createLogoutButton(JFrame frame) {
        JButton lG = new JButton("Logout");
        lG.setBounds(720, 60, 100, 40); // coordinates on screen, size
        lG.setBackground(Color.BLUE);
        frame.add(lG);
        // actions to take when clicked
        lG.addActionListener(new ActionListener() {
            @Override // tells compiler im redefining function
            public void actionPerformed(ActionEvent e) {
                frame.dispose(); // closes current window
                loginWindow(); // triggers function to open login portal
            }
        });
    }

    // performs SQL queries, handles exceptions; takes query message as parameter; returns answer or null
    static ResultSet queryThis(String query) {
        try {
            // initializes connection with database
            Connection conn = DriverManager.getConnection("jdbc:ucanaccess://StudentDatabase.accdb");
            Statement state = conn.createStatement();

            // executes query - searches for something in database
            ResultSet rs = state.executeQuery(query);
            conn.close(); // closes conenction to database
            return rs; // returns answer to query
        }
        catch (Exception e) {
            System.out.println("Error connecting to database.");
            return null;
        }
    }

    // performs SQL updates, handles exceptions; takes query message as parameter
    static void updateThis(String query) {
        try {
            // initializes connection with database
            Connection conn = DriverManager.getConnection("jdbc:ucanaccess://StudentDatabase.accdb");
            Statement state = conn.createStatement();

            // executes update - changes something in database
            state.executeUpdate(query);

            conn.close(); // closes connection to database
        }
        catch (Exception e) {
            System.out.println("Error connecting to database.");
        }
    }

    // makes student list for teacher window
    static void makeStuListForTeacherWindow(DefaultListModel<String> listModel) {
        listModel.clear(); // resets list
        try {
            // query for every student who is not classified as admin
            ResultSet rs = queryThis(
                "SELECT StuID, firstName, lastName FROM tblStudents WHERE firstName != 'ad'"
            );

            while(rs.next()) { // if query is not null; while there are more lines of answers
                int id = rs.getInt("StuID");
                String name = rs.getString("firstName") + " " + rs.getString("lastName");
                listModel.addElement(id + " - " + name);
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    // makes list of children of parent
    static void makeChildList(DefaultListModel<String> listModel, String parUsername) {
        listModel.clear(); // resets list
        try {
            // query for parent ID
            ResultSet rs2 = queryThis(
                "SELECT ParentID FROM tblParents WHERE username='" + parUsername + "'"
            );
            int parId = 0;
            if(rs2.next()) {
                parId = rs2.getInt("ParentID");
            }

            // query for children of parent
            ResultSet rs = queryThis(
                "SELECT firstName FROM tblStudents WHERE firstName != 'ad' AND parentID=" + parId
            );

            while(rs.next()) { // if query is not null; while there are more lines of answers
                String firstName = rs.getString("firstName");
                listModel.addElement(firstName); // adds child name to list
            }
        } catch(Exception e) { System.out.println("Error finding children of parents and/or connecting to database."); }
    }

    // Updates/recreates list of users, takes list as parameter
    static void updateUserList(DefaultListModel<String> listModel) {
        listModel.clear(); // resets list
        try {
        
            // query for total list of students, adds each to list
            ResultSet rs = queryThis(
                "SELECT StuID, firstName, lastName FROM tblStudents WHERE firstName != 'ad'"
            );
            while (rs.next()) {
                listModel.addElement(rs.getInt("StuID") + " - " + rs.getString("firstName") + " " + rs.getString("lastName") + " (Student)");
            }

            // query for total list of teachers, adds each to list
            ResultSet rs2 = queryThis(
                "SELECT TeachID, firstName, lastName FROM tblTeachers"
            );
            while (rs2.next()) {
                listModel.addElement(rs2.getInt("TeachID") + " - " + rs2.getString("firstName") + " " + rs2.getString("lastName") + " (Teacher)");
            }

            // query for total list of parents, adds each to list
            ResultSet rs3 = queryThis(
                "SELECT ParentID, firstName, lastName FROM tblParents"
            );
            while (rs3.next()) {
                listModel.addElement(rs3.getInt("ParentID") + " - " + rs3.getString("firstName") + " " + rs3.getString("lastName") + " (Parent)");
            }

            
        } catch (Exception e) { System.out.println("Error creating user list and/or connecting to database."); }
    }

    // makes list of subjects that student is enrolled in, takes list as parameter
    static void createSubListForStudentWindow(DefaultListModel<String> listModel) {
        listModel.clear(); // resets list
        try {
            // query for subjects that student is enrolled in, prevents duplicated ones
            ResultSet rs = queryThis(
                "SELECT DISTINCT Subject FROM tblMarks WHERE StuId='" + student.getStudentId() + "'"
            );

            while(rs.next()) { // if query is not null; while there are more lines of answers
                String sub = rs.getString("subject");
                listModel.addElement(sub); // adds name of subject
            }
        } catch(Exception e) { System.out.println("Error finding subjects and/or connecting to database."); }
    }

    private static void loginWindow() {
        // basic initialization
        JFrame loginF = new JFrame("Login");
        loginF.setSize(350, 200);
        loginF.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginF.setLocationRelativeTo(null); // Center on screen
        loginF.setLayout(null); // enables absolute positioning

        // username
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(20, 20, 100, 25);
        loginF.add(usernameLabel); // initializes label
        // field for username
        JTextField usernameField = new JTextField();
        usernameField.setBounds(100, 20, 100, 25);
        loginF.add(usernameField);

        // password
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(20, 60, 100, 25);
        loginF.add(passwordLabel);
        // field for password
        JTextField passwordField = new JTextField();
        passwordField.setBounds(100, 60, 100, 25);
        loginF.add(passwordField);

        // login button
        JButton lG = new JButton("Login");
        lG.setBounds(20, 110, 80, 30);
        lG.setBackground(Color.BLUE);
        loginF.add(lG);
        lG.addActionListener(new ActionListener() {
            @Override
            // actions to take when button pressed
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText(); // gets user input from these fields
                String password = passwordField.getText();

                // check credentials with database by triggering function to check
                if (login(username, password)) {
                    loginF.dispose(); // closes login window
                    // if username is admin
                    if(username.equals("admin")) {
                        JOptionPane.showMessageDialog(null, "Logged in as admin!");
                        adminWindow(); // trigger function to display admin window
                        return;
                    } else {
                        try {
                            ResultSet rs = queryThis("SELECT * FROM tblTeachers WHERE Username = '" + username + "'");
                            ResultSet rs2 = queryThis("SELECT subject FROM tblTeachers WHERE Username = '" + username + "'");

                            // if teacher exists and has a subject
                            if(rs.next() && rs2.next()) {
                                JOptionPane.showMessageDialog(null, "Logged in as teacher!");

                                String sub = rs2.getString("subject"); // stores subject
                                teacherWindow(username, sub); // trigger functions to display teacher window, passes username and subject
                            } else {
                            // if teacher does not exist

                                // looks for the username in the parent table
                                ResultSet rs3 = queryThis("SELECT * FROM tblParents WHERE Username = '" + username + "'");

                                // if parent exists
                                if(rs3.next()) {
                                    JOptionPane.showMessageDialog(null, "Logged in as parent!");
                                    // triggers function to display parent window, passes username
                                    parentWindow(username);
                                }
                                // if parent does not exist, then it is a student
                                else {
                                    JOptionPane.showMessageDialog(null, "Logged in as student!");
                                    // triggers function to display student window, passes username
                                    studentWindow(username);
                                }
                            }

                        } catch (Exception ex) { System.out.println("Error logging in. Cannot run program."); }
                    }
                // if credentials are invalid
                } else {
                    JOptionPane.showMessageDialog(loginF, "Invalid credentials!");
                }
            }
        });

        loginF.setVisible(true); // makes window visible
    }

    // Panel for teachers, takes username and subject of teacher as parameters
    static void teacherWindow(String username, String sub) {
        // basic initializing design 
        JFrame teachF = new JFrame("Teacher Panel");
        teachF.setSize(920, 600); // size
        teachF.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // will exit when closed
        teachF.setLocationRelativeTo(null); // center window on screen
        teachF.setLayout(null); // enables absolute positioning
        createLogoutButton(teachF); // triggers creation of logout button

        // teacher personal info - triggers functions to show basic and uneditable information of teacher on screen
        makeLabelFieldTeacher("Username", teachF, 20, 30, username);
        makeLabelFieldTeacher("First Name", teachF, 20, 60, username);
        makeLabelFieldTeacher("Last Name", teachF, 20, 90, username);
        makeLabelFieldTeacher("Subject", teachF, 20, 120, username);

        // new password field
        JLabel passLabel = new JLabel("Password"); // creates a text label
        passLabel.setBounds(20, 150, 70, 25);
        teachF.add(passLabel);
        JTextField passField = new JTextField(); // creates the actual field that user types into
        passField.setBounds(100, 150, 100, 25);
        teachF.add(passField);
        JButton save = new JButton("Save"); // creates save button for this field
        save.setBounds(210, 150, 80, 25);
        save.setBackground(Color.GREEN); // changes color using system colors
        teachF.add(save);
        save.addActionListener(e -> { // actions to take when button clicked
            // prevents user from submitting blank field
            if (passField.getText().isEmpty()) { // prevents user from entering empty fields
                JOptionPane.showMessageDialog(teachF, "Password field cannot be empty");
                return;
            }
            try {
                // changes password to what user typed
                updateThis("UPDATE tblTeachers SET Password='" + passField.getText() + "' WHERE Username='" + username + "'");

                passField.setText(""); // resets field to show no text
                JOptionPane.showMessageDialog(teachF, "Password updated!"); // pop-up to let users know action was successful
            } catch (Exception ex) { 
                System.out.println("Error connecting with database and/or resetting password."); 
            }
        });

        // Creates a box which displays students ranking based on grades in current subject
        JTextArea stuList = new JTextArea(); // creates the actual box
        stuList.setEditable(false);  // uneditable
        JScrollPane scrollPane = new JScrollPane(stuList); // creates scrolling feature to prevent too large box
        scrollPane.setBounds(20, 230, 200, 230);  
        teachF.add(scrollPane);
        try {
            // very complex query to organize students by grade descending in subject
            ResultSet rs2 = queryThis(
                "SELECT s.FirstName, s.LastName, AVG(m.mark) as avg_mark " +
                "FROM tblStudents s JOIN tblMarks m ON s.StuID = m.StuID " +
                "WHERE m.Subject = '" + sub + "' " +
                "GROUP BY s.StuID, s.FirstName, s.LastName " +
                "ORDER BY avg_mark DESC"
            );
                    
            // creates resizable container to hold text 
            StringBuilder display = new StringBuilder();
            display.append(" STUDENT AVERAGE RANKING\n"); // adds text to that container
            display.append(" =======================\n\n");
                    
            // displays each student's name with their average mark in this subject while there is still more left to display
            int counter = 1;
            while (rs2.next()) {
                String firstName = rs2.getString("firstName");
                String lastName = rs2.getString("lastName");
                double avgMark = rs2.getDouble("avg_mark");
                display.append(counter + ". " + firstName + " " + lastName + " - " + avgMark + "\n"); 
                counter++;                       
            }

            // displays the finalized text in the text area box
            stuList.setText(display.toString());
        } catch (Exception ex) { 
            stuList.setText("Error displaying rankings."); // will set box to error message
        }

        // marks table - creates a table with one column for marks
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Mark"}, 0);
        // overrides default - prevents user from editing table     
        JTable marksTable = new JTable(tableModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JScrollPane scrollPane3 = new JScrollPane(marksTable); // scrolling feature 
        scrollPane3.setBounds(410, 230, 250, 250);
        teachF.add(scrollPane3);

        // field that either says pass or fail depending on student average
        JTextField passFail = new JTextField();
        passFail.setBounds(240, 495, 160, 40);
        passFail.setEditable(false);
        teachF.add(passFail);

        // clickable list of students
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> stuList2 = new JList<>(listModel);
        JScrollPane scrollPane2 = new JScrollPane(stuList2); // scrolling feature
        scrollPane2.setBounds(240, 230, 160, 250);
        teachF.add(scrollPane2);
        makeStuListForTeacherWindow(listModel); // calls function to fill list with student name and ID, passes list
        
        // comment field for selected student
        JLabel commLabel = new JLabel("Comment");
        commLabel.setBounds(410, 190, 70, 25);
        teachF.add(commLabel);
        JTextField commField = new JTextField();
        commField.setBounds(480, 190, 150, 25);
        teachF.add(commField);
        // save button for comment
        JButton saveC = new JButton("Save");
        saveC.setBounds(640, 190, 80, 25);
        saveC.setBackground(Color.GREEN);
        teachF.add(saveC);
        saveC.addActionListener(e -> {
            String selected = stuList2.getSelectedValue(); // gets selected student
            if (selected != null) {
                if (commField.getText().isEmpty()) { // prevents empty comment
                    JOptionPane.showMessageDialog(teachF, "Comment field cannot be empty");
                    return;
                }
                int stuId = Integer.parseInt(selected.split(" - ")[0]);
                try {
                    // check if comment already exists for this student and subject
                    ResultSet rs = queryThis(
                        "SELECT commentID FROM tblComments WHERE StuID=" + stuId + " AND Subject='" + sub + "'"
                    );
                    if (rs.next()) {
                        // update existing comment
                        updateThis("UPDATE tblComments SET comment='" + commField.getText() + 
                            "' WHERE StuID=" + stuId + " AND Subject='" + sub + "'");
                    } else {
                        // insert new comment
                        updateThis("INSERT INTO tblComments (StuID, Subject, comment) VALUES (" + 
                            stuId + ", '" + sub + "', '" + commField.getText() + "')");
                    }
                    commField.setText(""); // resets field
                    JOptionPane.showMessageDialog(teachF, "Comment saved!");
                } catch (Exception ex) { System.out.println("Error saving comment and/or connecting to database"); }
            }
        });
        
        // when a student is selected from the list
        stuList2.addListSelectionListener(e -> {
            String selected = stuList2.getSelectedValue(); // gets selected value
            // if user has actually selected something
            if (selected != null) {
                int stuId = Integer.parseInt(selected.split(" - ")[0]); // gets substring of student id basically
                try {
                    // query for all marks of student in this subject
                    ResultSet rs2 = queryThis(
                        "SELECT mark FROM tblMarks WHERE StuID=" + stuId + 
                        " AND Subject='" + sub + "'"
                    );

                    tableModel.setRowCount(0); // resets table of marks
                    // adds a row to the table for each mark 
                    while (rs2.next()) {
                        tableModel.addRow(new Object[]{rs2.getInt("mark")}); 
                    }

                    // query for average mark of student in this subject
                    ResultSet rs3 = queryThis(
                        "SELECT AVG(mark) as avg_mark FROM tblMarks WHERE StuID=" + stuId + 
                        " AND Subject='" + sub + "'"
                    );

                    double avg = 0;
                    if (rs3.next()) {
                        avg = rs3.getDouble("avg_mark");
                    }

                    // depending on average, pass/fail field is either set to pass or fail
                    if(avg >= 50) {
                        passFail.setText("Pass");
                        passFail.setBackground(Color.GREEN);
                    }
                    else {
                        passFail.setText("Fail");
                        passFail.setBackground(Color.RED);
                    }

                    // query for existing comment for selected student
                    ResultSet rs4 = queryThis(
                        "SELECT comment FROM tblComments WHERE StuID=" + stuId + " AND Subject='" + sub + "'"
                    );
                    if (rs4.next()) {
                        commField.setText(rs4.getString("comment"));
                    } else {
                        commField.setText(""); // resets field if no comment exists
                    }

                } catch(Exception ex) { System.out.println("Error with list of students and/or database."); }
            }
        });

        // new mark label
        JLabel markLabel = new JLabel("Add Mark");
        markLabel.setBounds(460, 495, 60, 25);
        teachF.add(markLabel);
        // field for new mark
        JTextField markField = new JTextField();
        markField.setBounds(530, 495, 60, 25);
        teachF.add(markField);
        // save button for new mark
        JButton add = new JButton("Add");
        add.setBounds(600,495, 60, 25);
        add.setBackground(Color.YELLOW);
        teachF.add(add);
        // actions to perform when button is pressed
        add.addActionListener(e -> {
            String selected = stuList2.getSelectedValue(); // gets value selected by user in list
            if (selected != null) {
                int stuId = Integer.parseInt(selected.split(" - ")[0]);

                if (markField.getText().isEmpty()) { // prevents user from entering empty fields
                    JOptionPane.showMessageDialog(teachF, "All fields must be filled in");
                    return;
                }

                int mark = 0;
                // prevents user from typing in non-numerical characters
                try {
                    mark = Integer.valueOf(markField.getText());
                } catch(Exception ex) {
                    JOptionPane.showMessageDialog(teachF, "Value must be numerical");
                    return;
                }

                try {
                    // will update database based on user input
                    updateThis("INSERT INTO tblMarks (subject, stuID, mark) VALUES ('" 
                        + sub + "', " + stuId + ", " + 
                        mark + ")");

                    // refreshes table
                    tableModel.setRowCount(0);
                    ResultSet rs = queryThis(
                        "SELECT mark FROM tblMarks WHERE StuID=" + stuId +
                        " AND Subject='" + sub + "'"
                    );
                    while (rs.next()) {
                        tableModel.addRow(new Object[]{rs.getInt("mark")});
                    }

                    markField.setText(""); // resets field

                    JOptionPane.showMessageDialog(teachF, "Added!");
                } catch(Exception ex) { System.out.println("Error saving new mark and/or connecting to database."); }
            }
        });

        // delete button for marks
        JButton delete = new JButton("Delete");
        delete.setBounds(670, 455, 80, 25);
        delete.setBackground(Color.RED);
        teachF.add(delete);
        delete.addActionListener(e -> {
            int row = marksTable.getSelectedRow(); // gets row selected by user in table
            String selected = stuList2.getSelectedValue(); // gets value selected by user in list
            if(row != -1 && selected != null) { // int type returns -1 when it doesnt have a value
                int stuId = Integer.parseInt(selected.split(" - ")[0]);

                try {
                    // query for corresponding mark ID
                    ResultSet rs = queryThis(
                        "SELECT markID FROM tblMarks WHERE StuID=" + stuId + " AND Subject='" + sub + "'"
                    );
                    // deletes first instance of that mark
                    if (rs.next()) {
                        int markID = rs.getInt("markID");
                        updateThis( 
                            "DELETE FROM tblMarks WHERE markID=" + markID
                        );
                    }

                    tableModel.removeRow(row); // updates table 
                    JOptionPane.showMessageDialog(teachF, "Deleted mark.");
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        });

        teachF.setVisible(true); // makes window visible
    }

    // Admin window - can edit
    static void adminWindow() {
        // basic initializing design 
        JFrame adminF = new JFrame("Admin Panel");
        adminF.setSize(920, 600);
        adminF.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        adminF.setLocationRelativeTo(null); // Center on screen
        adminF.setLayout(null); // enables absolute positioning

        // logout button - not using function because different coordinates
        JButton lG = new JButton("Logout");
        lG.setBounds(700, 485, 80, 30);
        lG.setBackground(Color.BLUE);
        adminF.add(lG);
        lG.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                adminF.dispose();
                loginWindow();
            }
        });

        // username
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(320, 50, 100, 25);
        adminF.add(usernameLabel);
        // field for username
        JTextField usernameField = new JTextField();
        usernameField.setBounds(420, 50, 120, 25);
        adminF.add(usernameField);

        // first name
        JLabel firstNameLabel = new JLabel("First Name");
        firstNameLabel.setBounds(320, 80, 100, 25);
        adminF.add(firstNameLabel);
        // field for first name
        JTextField firstNameField = new JTextField();
        firstNameField.setBounds(420, 80, 120, 25);
        adminF.add(firstNameField);

        // last name
        JLabel lastNameLabel = new JLabel("Last Name");
        lastNameLabel.setBounds(320, 110, 100, 25);
        adminF.add(lastNameLabel);
        // field for last name
        JTextField lastNameField = new JTextField();
        lastNameField.setBounds(420, 110, 120, 25);
        adminF.add(lastNameField);

        // birthdate (only visible for students)
        JLabel dobLabel = new JLabel("Date of Birth");
        dobLabel.setBounds(320, 140, 100, 25);
        adminF.add(dobLabel);
        // field for birthdate
        JTextField dobField = new JTextField();
        dobField.setBounds(420, 140, 120, 25);
        adminF.add(dobField);

        // subject (only visible for teachers)
        JLabel subLabel = new JLabel("Subject");
        subLabel.setBounds(320, 140, 100, 25);
        adminF.add(subLabel);
        // field for subject
        JTextField subField = new JTextField();
        subField.setBounds(420, 140, 120, 25);
        adminF.add(subField);

        // password
        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(320, 170, 100, 25);
        adminF.add(passLabel);
        // field for password
        JTextField passField = new JTextField();
        passField.setBounds(420, 170, 120, 25);
        adminF.add(passField);

        // parent id (only visible for students)
        JLabel parLabel = new JLabel("Parent ID");
        parLabel.setBounds(320, 200, 100, 25);
        adminF.add(parLabel);
        // field for parent id
        JTextField parField = new JTextField();
        parField.setBounds(420, 200, 120, 25);
        adminF.add(parField);

        // hide these conditional fields by default until a user is selected to prevent formatting errors 
        dobField.setVisible(false);
        dobLabel.setVisible(false);
        subField.setVisible(false);
        subLabel.setVisible(false);
        parField.setVisible(false);
        parLabel.setVisible(false);

        // save button for user information
        JButton save = new JButton("Save");
        save.setBounds(420, 235, 120, 25);
        save.setBackground(Color.GREEN);
        adminF.add(save);

        // marks table with two columns - subject and mark
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Subject", "Mark"}, 0);
        JTable marksTable = new JTable(tableModel);
        JScrollPane scrollPane3 = new JScrollPane(marksTable);
        scrollPane3.setBounds(560, 50, 250, 200);
        adminF.add(scrollPane3);

        // save button for marks - only works for students
        JButton save2 = new JButton("Save Marks");
        save2.setBounds(560, 260, 120, 25);
        save2.setBackground(Color.GREEN);
        adminF.add(save2);

        // clickable list of all users
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> userList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.setBounds(20, 50, 250, 400);
        adminF.add(scrollPane);

        // search bar
        JTextField searchField = new JTextField();
        searchField.setBounds(20, 20, 250, 25);
        adminF.add(searchField);
        // if user types anything, gets triggered
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filter() { // method for listeners below - filters list
                String query = searchField.getText().toLowerCase();
                listModel.clear();
                try {
                    // queries for student info
                    ResultSet rs = queryThis(
                        "SELECT StuID, username, firstName, lastName, dob FROM tblStudents WHERE firstName != 'ad'"
                    );
                    while (rs.next()) {
                        String user = rs.getInt("StuID") + " - " + rs.getString("firstName") + " " + rs.getString("lastName") + " (Student)";
                        // checks if user info contains user input into search bar or matches date of birth
                        if (user.toLowerCase().contains(query) || rs.getString("dob").substring(0,10).contains(query)) {
                            listModel.addElement(user); // adds to list
                        }
                    }

                    // does similar query for both teacher and parent

                    ResultSet rs2 = queryThis("SELECT TeachID, username, firstName, lastName, subject FROM tblTeachers");
                    while (rs2.next()) {
                        String user = rs2.getInt("TeachID") + " - " + rs2.getString("firstName") + " " + rs2.getString("lastName") + " (Teacher)";
                        if (user.toLowerCase().contains(query) || rs2.getString("subject").toLowerCase().contains(query)) {
                            listModel.addElement(user);
                        }
                    }

                    ResultSet rs3 = queryThis("SELECT ParentID, username, firstName, lastName FROM tblParents");
                    while (rs3.next()) {
                        String user = rs3.getInt("ParentID") + " - " + rs3.getString("firstName") + " " + rs3.getString("lastName") + " (Parent)";
                        if (user.toLowerCase().contains(query)) {
                            listModel.addElement(user);
                        }
                    }
                } catch (Exception ex) { System.out.println("Error searching and/or connecting to database."); }
            }

            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });
        updateUserList(listModel);

        // when a user is selected from the list
        userList.addListSelectionListener(e -> {
            String selected = userList.getSelectedValue();
            if (selected != null) {
                int id = Integer.parseInt(selected.split(" - ")[0]);
                try {
                    if (selected.contains("(Student)")) {
                        // show dob and parent id field for only students
                        dobField.setVisible(true);
                        dobLabel.setVisible(true);
                        parField.setVisible(true);
                        parLabel.setVisible(true);
                        subLabel.setVisible(false);
                        subField.setVisible(false);

                        ResultSet rs = queryThis("SELECT * FROM tblStudents WHERE StuID=" + id);
                        if (rs.next()) {
                            // create student object
                            student = new Student(
                                rs.getInt("StuID"),
                                rs.getString("Username"),
                                rs.getString("FirstName"),
                                rs.getString("LastName"),
                                rs.getString("Dob"),
                                rs.getString("Password")
                            );
                            usernameField.setText(student.getUsername());
                            firstNameField.setText(student.getFirstName());
                            lastNameField.setText(student.getLastName());
                            dobField.setText(student.getDob().substring(0, 10));
                            passField.setText(student.getPassword());
                            parField.setText(String.valueOf(rs.getInt("ParentID")));
                        }

                        ResultSet rs2 = queryThis("SELECT Subject, mark FROM tblMarks WHERE StuID=" + id);
                        tableModel.setRowCount(0);
                        while (rs2.next()) {
                            tableModel.addRow(new Object[]{rs2.getString("Subject"), rs2.getInt("mark")});
                        }

                    } else if (selected.contains("(Teacher)")) {
                        // hide dob and parent id, show subject for teachers
                        dobField.setVisible(false);
                        dobLabel.setVisible(false);
                        parField.setVisible(false);
                        parLabel.setVisible(false);
                        subLabel.setVisible(true);
                        subField.setVisible(true);

                        ResultSet rs = queryThis("SELECT * FROM tblTeachers WHERE TeachID=" + id);
                        if (rs.next()) {
                            // create teacher object
                            Teacher teacher = new Teacher(
                                rs.getInt("TeachID"),
                                rs.getString("Username"),
                                rs.getString("firstName"),
                                rs.getString("lastName"),
                                rs.getString("Password"),
                                rs.getString("subject")
                            );
                            usernameField.setText(teacher.getUsername());
                            firstNameField.setText(teacher.getFirstName());
                            lastNameField.setText(teacher.getLastName());
                            passField.setText(teacher.getPassword());
                            subField.setText(teacher.getSubject());
                        }
                        tableModel.setRowCount(0);

                    } else if (selected.contains("(Parent)")) {
                        // hide dob, parentID, and subject for parents
                        dobField.setVisible(false);
                        dobLabel.setVisible(false);
                        parField.setVisible(false);
                        parLabel.setVisible(false);
                        subLabel.setVisible(false);
                        subField.setVisible(false);

                        ResultSet rs = queryThis("SELECT * FROM tblParents WHERE ParentID=" + id);
                        if (rs.next()) {
                            // create parent object
                            Parent parent = new Parent(
                                rs.getInt("ParentID"),
                                rs.getString("Username"),
                                rs.getString("firstName"),
                                rs.getString("lastName"),
                                rs.getString("Password")
                            );
                            usernameField.setText(parent.getUsername());
                            firstNameField.setText(parent.getFirstName());
                            lastNameField.setText(parent.getLastName());
                            passField.setText(parent.getPassword());
                        }
                        tableModel.setRowCount(0);
                    }
                } catch (Exception ex) { System.out.println("Error selecting user and/or connecting with database."); }
            }
        });

        // delete user button
        JButton dS = new JButton("Delete User");
        dS.setBounds(20, 460, 120, 30);
        dS.setBackground(Color.RED);
        adminF.add(dS);
        dS.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selected = userList.getSelectedValue();
                if (selected != null) {
                    int id = Integer.parseInt(selected.split(" - ")[0]);
                    try {
                        if (selected.contains("(Student)")) {
                            updateThis("DELETE FROM tblMarks WHERE StuID=" + id);
                            updateThis("DELETE FROM tblComments WHERE StuID=" + id);
                            updateThis("DELETE FROM tblStudents WHERE StuID=" + id);
                        } else if (selected.contains("(Teacher)")) {
                            updateThis("DELETE FROM tblTeachers WHERE TeachID=" + id);
                        } else if (selected.contains("(Parent)")) {
                            updateThis("DELETE FROM tblParents WHERE ParentID=" + id);
                        }
                        updateUserList(listModel);
                        JOptionPane.showMessageDialog(adminF, "User deleted");
                    } catch (Exception ex) { System.out.println("Error deleting user and/or connecting with database."); }
                }
            }
        });

        // save button for user information action
        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selected = userList.getSelectedValue();
                if (selected != null) {
                    int id = Integer.parseInt(selected.split(" - ")[0]);
                    try {
                        // prevent these necessary fields from being null
                        if(usernameField.getText().isEmpty() || firstNameField.getText().isEmpty() || lastNameField.getText().isEmpty() || passField.getText().isEmpty()) {
                            JOptionPane.showMessageDialog(adminF, "Cannot leave fields blank.");
                            return;
                        }

                        if (selected.contains("(Student)")) {

                            if(dobField.getText().isEmpty() || parField.getText().isEmpty()) {
                                JOptionPane.showMessageDialog(adminF, "Cannot leave fields blank.");
                                return;
                            }

                            updateThis("UPDATE tblStudents SET " +
                                "Username='" + usernameField.getText() + "', " +
                                "FirstName='" + firstNameField.getText() + "', " +
                                "LastName='" + lastNameField.getText() + "', " +
                                "Dob='" + dobField.getText() + "', " +
                                "Password='" + passField.getText() + "', " +
                                "ParentID=" + parField.getText() + " " +
                                "WHERE StuID=" + id);

                            // keeps student object in sync with database
                            student.setUsername(usernameField.getText());
                            student.setFirstName(firstNameField.getText());
                            student.setLastName(lastNameField.getText());
                            student.setDob(dobField.getText());
                            student.setPassword(passField.getText());

                        } else if (selected.contains("(Teacher)")) {

                            if(subField.getText().isEmpty()) {
                                JOptionPane.showMessageDialog(adminF, "Cannot leave subject field blank.");
                                return;
                            }

                            updateThis("UPDATE tblTeachers SET " +
                                "Username='" + usernameField.getText() + "', " +
                                "FirstName='" + firstNameField.getText() + "', " +
                                "LastName='" + lastNameField.getText() + "', " +
                                "Password='" + passField.getText() + "', " +
                                "Subject='" + subField.getText() + "' " +
                                "WHERE TeachID=" + id);

                        } else if (selected.contains("(Parent)")) {
                            updateThis("UPDATE tblParents SET " +
                                "Username='" + usernameField.getText() + "', " +
                                "FirstName='" + firstNameField.getText() + "', " +
                                "LastName='" + lastNameField.getText() + "', " +
                                "Password='" + passField.getText() + "' " +
                                "WHERE ParentID=" + id);
                        }

                        updateUserList(listModel);
                        JOptionPane.showMessageDialog(adminF, "Updated successfully!");
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }
        });

        // save button for marks action - only works for students
        save2.addActionListener(e -> {
            String selected = userList.getSelectedValue();
            if (selected != null && selected.contains("(Student)")) {
                try {
                    if (marksTable.isEditing()) {
                        marksTable.getCellEditor().stopCellEditing();
                    }
                    updateThis("DELETE FROM tblMarks WHERE StuID=" + student.getStudentId());
                    for (int i = 0; i < tableModel.getRowCount(); i++) {
                        String sub = String.valueOf(tableModel.getValueAt(i, 0));
                        int mark = Integer.parseInt(String.valueOf(tableModel.getValueAt(i, 1)));
                        updateThis("INSERT INTO tblMarks (StuID, Subject, mark) VALUES (" + student.getStudentId() + ", '" + sub + "', " + mark + ")");
                    }
                    JOptionPane.showMessageDialog(adminF, "Saved!");
                } catch (Exception ex) { System.out.println("Error saving marks and/or connecting with database."); }
            } else {
                JOptionPane.showMessageDialog(adminF, "Marks can only be edited for students");
            }
        });

        // editing off button
        JButton tE = new JButton("Turn editing off");
        tE.setBounds(550, 485, 130, 30);
        tE.setBackground(Color.BLUE);
        adminF.add(tE);
        tE.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                adminF.dispose();
                adminViewWindow();
            }
        });

        // role dropdown for adding new user
        JLabel roleLabel2 = new JLabel("Role");
        roleLabel2.setBounds(320, 300, 100, 25);
        adminF.add(roleLabel2);
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"Student", "Teacher", "Parent"});
        roleBox.setBounds(420, 300, 120, 25);
        adminF.add(roleBox);

        // username for new user
        JLabel usernameLabel2 = new JLabel("Username");
        usernameLabel2.setBounds(320, 330, 100, 25);
        adminF.add(usernameLabel2);
        JTextField usernameField2 = new JTextField();
        usernameField2.setBounds(420, 330, 120, 25);
        adminF.add(usernameField2);

        // first name for new user
        JLabel firstNameLabel2 = new JLabel("First Name");
        firstNameLabel2.setBounds(320, 360, 100, 25);
        adminF.add(firstNameLabel2);
        JTextField firstNameField2 = new JTextField();
        firstNameField2.setBounds(420, 360, 120, 25);
        adminF.add(firstNameField2);

        // last name for new user
        JLabel lastNameLabel2 = new JLabel("Last Name");
        lastNameLabel2.setBounds(320, 390, 100, 25);
        adminF.add(lastNameLabel2);
        JTextField lastNameField2 = new JTextField();
        lastNameField2.setBounds(420, 390, 120, 25);
        adminF.add(lastNameField2);

        // birthdate for new user (only visible when student is selected)
        JLabel dobLabel2 = new JLabel("Date of Birth");
        dobLabel2.setBounds(320, 420, 100, 25);
        adminF.add(dobLabel2);
        JTextField dobField2 = new JTextField();
        dobField2.setBounds(420, 420, 120, 25);
        adminF.add(dobField2);

        // subject for new user (only visible when teacher is selected)
        JLabel subLabel2 = new JLabel("Subject");
        subLabel2.setBounds(320, 420, 100, 25);
        adminF.add(subLabel2);
        JTextField subField2 = new JTextField();
        subField2.setBounds(420, 420, 120, 25);
        adminF.add(subField2);

        // parent id for new user (only visible when student is selected)
        JLabel parIDLabel2 = new JLabel("Parent ID");
        parIDLabel2.setBounds(320, 450, 100, 25);
        adminF.add(parIDLabel2);
        JTextField parIDField2 = new JTextField();
        parIDField2.setBounds(420, 450, 120, 25);
        adminF.add(parIDField2);

        // password for new user
        JLabel passLabel2 = new JLabel("Password");
        passLabel2.setBounds(320, 450, 100, 25);
        adminF.add(passLabel2);
        JTextField passField2 = new JTextField();
        passField2.setBounds(420, 450, 120, 25);
        adminF.add(passField2);

        // add new user button
        JButton save3 = new JButton("Add New");
        save3.setBounds(420, 480, 120, 25);
        save3.setBackground(Color.YELLOW);
        adminF.add(save3);

        // show or hide certain fields based on role selection
        roleBox.addActionListener(e -> {
            String role = (String) roleBox.getSelectedItem();
            if (role.equals("Student")) {
                dobField2.setVisible(true);
                dobLabel2.setVisible(true);
                parIDLabel2.setVisible(true);
                parIDField2.setVisible(true);
                subLabel2.setVisible(false);
                subField2.setVisible(false);
                // password moves down to make room
                passLabel2.setBounds(320, 480, 100, 25);
                passField2.setBounds(420, 480, 120, 25);
                save3.setBounds(420, 510, 120, 25);
            } else if (role.equals("Teacher")) {
                dobField2.setVisible(false);
                dobLabel2.setVisible(false);
                parIDLabel2.setVisible(false);
                parIDField2.setVisible(false);
                subLabel2.setVisible(true);
                subField2.setVisible(true);
                passLabel2.setBounds(320, 450, 100, 25);
                passField2.setBounds(420, 450, 120, 25);
                save3.setBounds(420, 480, 120, 25);
            } else {
                dobField2.setVisible(false);
                dobLabel2.setVisible(false);
                parIDLabel2.setVisible(false);
                parIDField2.setVisible(false);
                subLabel2.setVisible(false);
                subField2.setVisible(false);
                passLabel2.setBounds(320, 420, 100, 25);
                passField2.setBounds(420, 420, 120, 25);
                save3.setBounds(420, 450, 120, 25);
            }
            adminF.revalidate();
            adminF.repaint();
        });

        // trigger once on load to set default visibility
        roleBox.getActionListeners()[0].actionPerformed(null);

        // add new user button action
        save3.addActionListener(e -> {
            String role = (String) roleBox.getSelectedItem();

            // prevents user from entering empty fields
            if (usernameField2.getText().isEmpty() || firstNameField2.getText().isEmpty() ||
                lastNameField2.getText().isEmpty() || passField2.getText().isEmpty()) {
                JOptionPane.showMessageDialog(adminF, "All fields must be filled in");
                return;
            }

            // dob only required for students and in correct format
            if (role.equals("Student")) {
                String dob = dobField2.getText();
                if (dob.isEmpty() || !dob.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    JOptionPane.showMessageDialog(adminF, "Date must be in YYYY-MM-DD format (e.g. 2004-03-14)");
                    return;
                }
            }

            try {
                if (role.equals("Student")) {
                    updateThis("INSERT INTO tblStudents (username, firstName, lastName, dob, password) VALUES ('"
                        + usernameField2.getText() + "', '" + firstNameField2.getText() + "', '"
                        + lastNameField2.getText() + "', '" + dobField2.getText() + "', '" + passField2.getText() + "')");

                } else if (role.equals("Teacher")) {
                    updateThis("INSERT INTO tblTeachers (username, firstName, lastName, password, subject) VALUES ('"
                        + usernameField2.getText() + "', '" + firstNameField2.getText() + "', '"
                        + lastNameField2.getText() + "', '" + passField2.getText() + "', '" + subField2.getText() + "')");

                } else if (role.equals("Parent")) {
                    updateThis("INSERT INTO tblParents (username, firstName, lastName, password) VALUES ('"
                        + usernameField2.getText() + "', '" + firstNameField2.getText() + "', '"
                        + lastNameField2.getText() + "', '" + passField2.getText() + "')");
                }

                updateUserList(listModel);

                // resets fields
                usernameField2.setText("");
                firstNameField2.setText("");
                lastNameField2.setText("");
                dobField2.setText("");
                subField2.setText("");
                parIDField2.setText("");
                passField2.setText("");

                JOptionPane.showMessageDialog(adminF, "Added!");
            } catch (Exception ex) { System.out.println("Error adding new user and/or connecting with database"); }
        });

        // makes it visible
        adminF.setVisible(true);
    }

    // Admin cannot edit anything in this window; same code as previous window except nothing can be changed
    static void adminViewWindow() {
        // basic initializing design 
        JFrame adminF = new JFrame("Admin View Panel");
        adminF.setSize(920, 600);
        adminF.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        adminF.setLocationRelativeTo(null); // Center on screen
        adminF.setLayout(null); // enables absolute positioning

        // username
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(320, 50, 100, 25);
        adminF.add(usernameLabel);
        // field for username
        JTextField usernameField = new JTextField();
        usernameField.setBounds(420, 50, 120, 25);
        usernameField.setEditable(false);
        adminF.add(usernameField);

        // first name
        JLabel firstNameLabel = new JLabel("First Name");
        firstNameLabel.setBounds(320, 80, 100, 25);
        adminF.add(firstNameLabel);
        // field for first name
        JTextField firstNameField = new JTextField();
        firstNameField.setBounds(420, 80, 120, 25);
        firstNameField.setEditable(false);
        adminF.add(firstNameField);

        // last name
        JLabel lastNameLabel = new JLabel("Last Name");
        lastNameLabel.setBounds(320, 110, 100, 25);
        adminF.add(lastNameLabel);
        // field for last name
        JTextField lastNameField = new JTextField();
        lastNameField.setBounds(420, 110, 120, 25);
        lastNameField.setEditable(false);
        adminF.add(lastNameField);

        // birthdate (only visible for students)
        JLabel dobLabel = new JLabel("Date of Birth");
        dobLabel.setBounds(320, 140, 100, 25);
        adminF.add(dobLabel);
        // field for birthdate
        JTextField dobField = new JTextField();
        dobField.setBounds(420, 140, 120, 25);
        dobField.setEditable(false);
        adminF.add(dobField);

        // subject (only visible for teachers)
        JLabel subLabel = new JLabel("Subject");
        subLabel.setBounds(320, 140, 100, 25);
        adminF.add(subLabel);
        // field for subject
        JTextField subField = new JTextField();
        subField.setBounds(420, 140, 120, 25);
        subField.setEditable(false);
        adminF.add(subField);

        // password
        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(320, 170, 100, 25);
        adminF.add(passLabel);
        // field for password
        JTextField passField = new JTextField();
        passField.setBounds(420, 170, 120, 25);
        passField.setEditable(false);
        adminF.add(passField);

        // parent id (only visible for students)
        JLabel parLabel = new JLabel("Parent ID");
        parLabel.setBounds(320, 200, 100, 25);
        adminF.add(parLabel);
        // field for parent id
        JTextField parField = new JTextField();
        parField.setBounds(420, 200, 120, 25);
        parField.setEditable(false);
        adminF.add(parField);

        // hide conditional fields by default until a user is selected
        dobField.setVisible(false);
        dobLabel.setVisible(false);
        subField.setVisible(false);
        subLabel.setVisible(false);
        parField.setVisible(false);
        parLabel.setVisible(false);

        // marks table
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Subject", "Mark"}, 0);
        JTable marksTable = new JTable(tableModel);
        marksTable.setEnabled(false); // read only in view mode
        JScrollPane scrollPane3 = new JScrollPane(marksTable);
        scrollPane3.setBounds(560, 50, 250, 200);
        adminF.add(scrollPane3);

        // clickable list of all users
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> userList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.setBounds(20, 50, 250, 400);
        adminF.add(scrollPane);
        updateUserList(listModel);

        // when a user is selected from the list
        userList.addListSelectionListener(e -> {
            String selected = userList.getSelectedValue();
            if (selected != null) {
                int id = Integer.parseInt(selected.split(" - ")[0]);
                try {
                    if (selected.contains("(Student)")) {
                        // show dob and parent id for students
                        dobField.setVisible(true);
                        dobLabel.setVisible(true);
                        parField.setVisible(true);
                        parLabel.setVisible(true);
                        subField.setVisible(false);
                        subLabel.setVisible(false);

                        ResultSet rs = queryThis("SELECT * FROM tblStudents WHERE StuID=" + id);
                        if (rs.next()) {
                            student = new Student(
                                rs.getInt("StuID"),
                                rs.getString("Username"),
                                rs.getString("FirstName"),
                                rs.getString("LastName"),
                                rs.getString("Dob"),
                                rs.getString("Password")
                            );
                            usernameField.setText(student.getUsername());
                            firstNameField.setText(student.getFirstName());
                            lastNameField.setText(student.getLastName());
                            dobField.setText(student.getDob().substring(0, 10));
                            passField.setText(student.getPassword());
                            parField.setText(String.valueOf(rs.getInt("ParentID")));
                        }

                        // load marks
                        ResultSet rs2 = queryThis("SELECT Subject, mark FROM tblMarks WHERE StuID=" + id);
                        tableModel.setRowCount(0);
                        while (rs2.next()) {
                            tableModel.addRow(new Object[]{rs2.getString("Subject"), rs2.getInt("mark")});
                        }

                    } else if (selected.contains("(Teacher)")) {
                        // hide dob and parent id, show subject for teachers
                        dobField.setVisible(false);
                        dobLabel.setVisible(false);
                        parField.setVisible(false);
                        parLabel.setVisible(false);
                        subField.setVisible(true);
                        subLabel.setVisible(true);

                        ResultSet rs = queryThis("SELECT * FROM tblTeachers WHERE TeachID=" + id);
                        if (rs.next()) {
                            Teacher teacher = new Teacher(
                                rs.getInt("TeachID"),
                                rs.getString("Username"),
                                rs.getString("firstName"),
                                rs.getString("lastName"),
                                rs.getString("Password"),
                                rs.getString("subject")
                            );
                            usernameField.setText(teacher.getUsername());
                            firstNameField.setText(teacher.getFirstName());
                            lastNameField.setText(teacher.getLastName());
                            passField.setText(teacher.getPassword());
                            subField.setText(teacher.getSubject());
                        }
                        tableModel.setRowCount(0);

                    } else if (selected.contains("(Parent)")) {
                        // hide all conditional fields for parents
                        dobField.setVisible(false);
                        dobLabel.setVisible(false);
                        parField.setVisible(false);
                        parLabel.setVisible(false);
                        subField.setVisible(false);
                        subLabel.setVisible(false);

                        ResultSet rs = queryThis("SELECT * FROM tblParents WHERE ParentID=" + id);
                        if (rs.next()) {
                            Parent parent = new Parent(
                                rs.getInt("ParentID"),
                                rs.getString("Username"),
                                rs.getString("firstName"),
                                rs.getString("lastName"),
                                rs.getString("Password")
                            );
                            usernameField.setText(parent.getUsername());
                            firstNameField.setText(parent.getFirstName());
                            lastNameField.setText(parent.getLastName());
                            passField.setText(parent.getPassword());
                        }
                        tableModel.setRowCount(0);
                    }
                } catch (Exception ex) { System.out.println("Error selecting user and/or connecting with database."); }
            }
        });

        // search bar
        JTextField searchField = new JTextField();
        searchField.setBounds(20, 20, 250, 25);
        adminF.add(searchField);
        // if user types anything, gets triggered
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filter() { // method for listeners below - filters list
                String query = searchField.getText().toLowerCase();
                listModel.clear();
                try {
                    ResultSet rs = queryThis(
                        "SELECT StuID, username, firstName, lastName, dob FROM tblStudents WHERE firstName != 'ad'"
                    );
                    while (rs.next()) {
                        String user = rs.getInt("StuID") + " - " + rs.getString("firstName") + " " + rs.getString("lastName") + " (Student)";
                        if (user.toLowerCase().contains(query) || rs.getString("dob").substring(0,10).contains(query)) {
                            listModel.addElement(user);
                        }
                    }

                    ResultSet rs2 = queryThis("SELECT TeachID, username, firstName, lastName, subject FROM tblTeachers");
                    while (rs2.next()) {
                        String user = rs2.getInt("TeachID") + " - " + rs2.getString("firstName") + " " + rs2.getString("lastName") + " (Teacher)";
                        if (user.toLowerCase().contains(query) || rs2.getString("subject").toLowerCase().contains(query)) {
                            listModel.addElement(user);
                        }
                    }

                    ResultSet rs3 = queryThis("SELECT ParentID, username, firstName, lastName FROM tblParents");
                    while (rs3.next()) {
                        String user = rs3.getInt("ParentID") + " - " + rs3.getString("firstName") + " " + rs3.getString("lastName") + " (Parent)";
                        if (user.toLowerCase().contains(query)) {
                            listModel.addElement(user);
                        }
                    }
                } catch (Exception ex) { System.out.println("Error searching and/or connecting to database."); }
            }

            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });
        updateUserList(listModel);

        // logout button
        JButton lG = new JButton("Logout");
        lG.setBounds(700, 485, 80, 30);
        lG.setBackground(Color.BLUE);
        adminF.add(lG);
        lG.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                adminF.dispose();
                loginWindow();
            }
        });

        // editing on button
        JButton tE = new JButton("Turn editing on");
        tE.setBounds(550, 485, 130, 30);
        tE.setBackground(Color.BLUE);
        adminF.add(tE);
        tE.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                adminF.dispose();
                adminWindow();
            }
        });

        // makes it visible
        adminF.setVisible(true);
    }

    // creates uneditable labels and fields for common things of students; takes type of input, window, and coordinates as parameters
    static void makeLabelField(String type, JFrame studentF, int xPos, int yPos) {
        // label
        JLabel label = new JLabel(type);
        label.setBounds(xPos, yPos, 100, 25);
        studentF.add(label);

        // field 
        JTextField field = new JTextField();
        field.setBounds(xPos + 80, yPos, 100, 25);
        studentF.add(field);

        if(student != null) {
            field.setEditable(false);  // user cant edit

            if(type.equals("Username")) {
                field.setText(student.getUsername());
            }
            else if(type.equals("First Name")) {
                field.setText(student.getFirstName());
            }
            else if(type.equals("Last Name")) {
                field.setText(student.getLastName());
            }
            else if(type.equals("Date of Birth")) {
                field.setText(student.getDob().substring(0,10)); 
            }
            else if(type.equals("Average")) {
                try {
                    ResultSet rs = queryThis(
                        "SELECT AVG(mark) FROM tblMarks WHERE StuID = " + student.getStudentId()
                    );

                    // gets average from above variable
                    double average = 0;
                    if (rs.next()) {
                        average = rs.getDouble(1); 
                        field.setText(String.valueOf(average));  
                    }
                } catch (Exception e) { System.out.println("Error getting data for student and/or connecting to database"); }
            }
        }
    } 

    // creates uneditable labels and fields for common things of teachers; takes type of input, window, and coordinates as parameters
    static void makeLabelFieldTeacher(String type, JFrame teachF, int xPos, int yPos, String username) {
        JLabel label = new JLabel(type);
        label.setBounds(xPos, yPos, 100, 25);
        teachF.add(label);

        JTextField field = new JTextField();
        field.setBounds(xPos + 80, yPos, 100, 25);
        field.setEditable(false);
        teachF.add(field);

        try {
            ResultSet rs = queryThis("SELECT * FROM tblTeachers WHERE Username = '" + username + "'");

            if (rs.next()) {
                // create Teacher object to use getters
                Teacher teacher = new Teacher(
                    rs.getInt("TeachID"),
                    rs.getString("Username"),
                    rs.getString("firstName"),
                    rs.getString("lastName"),
                    rs.getString("Password"),
                    rs.getString("subject")
                );

                if (type.equals("Username")) {
                    field.setText(teacher.getUsername());
                } else if (type.equals("First Name")) {
                    field.setText(teacher.getFirstName());
                } else if (type.equals("Last Name")) {
                    field.setText(teacher.getLastName());
                } else if (type.equals("Subject")) {
                    field.setText(teacher.getSubject());
                }
            }
        } catch (Exception e) { System.out.println("Error getting data for teacher and/or connecting to database"); }
    }

    // creates uneditable labels and fields for common things of parents; takes type of input, window, and coordinates as parameters
    static void makeLabelFieldParent(String type, JFrame parF, int xPos, int yPos, String username) {
        JLabel label = new JLabel(type);
        label.setBounds(xPos, yPos, 100, 25);
        parF.add(label);

        JTextField field = new JTextField();
        field.setBounds(xPos + 80, yPos, 100, 25);
        field.setEditable(false);
        parF.add(field);

        try {
            ResultSet rs = queryThis("SELECT * FROM tblParents WHERE Username = '" + username + "'");

            if (rs.next()) {
                // create Parent object to use getters
                Parent parent = new Parent(
                    rs.getInt("ParentID"),
                    rs.getString("Username"),
                    rs.getString("firstName"),
                    rs.getString("lastName"),
                    rs.getString("Password")
                );

                if (type.equals("Username")) {
                    field.setText(parent.getUsername());
                } else if (type.equals("First Name")) {
                    field.setText(parent.getFirstName());
                } else if (type.equals("Last Name")) {
                    field.setText(parent.getLastName());
                }
            }
        } catch (Exception e) { System.out.println("Error getting data for parent and/or connecting to database"); }
    }

    static void parentWindow(String username) {
        // basic initializing design 
        JFrame parF = new JFrame("Parent Panel");
        parF.setSize(920, 600);
        parF.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        parF.setLocationRelativeTo(null); // Center on screen
        parF.setLayout(null); // enables absolute positioning
        createLogoutButton(parF);

        // parent personal info
        makeLabelFieldParent("Username", parF, 20, 30, username);
        makeLabelFieldParent("First Name", parF, 20, 60, username);
        makeLabelFieldParent("Last Name", parF, 20, 90, username);

        // new password field
        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(20, 120, 70, 25);
        parF.add(passLabel);
        JTextField passField = new JTextField();
        passField.setBounds(100, 120, 100, 25);
        parF.add(passField);
        // save button for new password
        JButton save = new JButton("Save");
        save.setBounds(210, 120, 80, 25);
        save.setBackground(Color.GREEN);
        parF.add(save);
        save.addActionListener(e -> {
            if (passField.getText().isEmpty()) { // prevents user from entering empty fields
                JOptionPane.showMessageDialog(parF, "Password field cannot be empty");
                return;
            }
            try {
                updateThis("UPDATE tblParents SET Password='" + passField.getText() + "' WHERE Username='" + username + "'");
                
                passField.setText(""); // resets field
                JOptionPane.showMessageDialog(parF, "Password updated!");
            } catch (Exception ex) { System.out.println("Error saving password and/or connecting to database"); }
        });

        // marks table
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Marks"}, 0);
        JTable marksTable = new JTable(tableModel);
        JScrollPane scrollPane3 = new JScrollPane(marksTable);
        scrollPane3.setBounds(560, 260, 250, 200);
        parF.add(scrollPane3);

        // pass or fail field
        JTextField passFail = new JTextField();
        passFail.setBounds(560, 475, 250, 40);
        passFail.setEditable(false);
        parF.add(passFail);

        // title for children jlist
        JLabel childLabel = new JLabel("Children");
        childLabel.setBounds(270, 225, 80, 25);
        parF.add(childLabel);
        // clickable list of children
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> stuList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(stuList);
        scrollPane.setBounds(270, 260, 80, 80);
        parF.add(scrollPane);
        makeChildList(listModel, username); // creates list by calling function

        // title for subjects jlist
        JLabel subLabel = new JLabel("Subjects");
        subLabel.setBounds(370, 225, 80, 25);
        parF.add(subLabel);
        // clickable list of subjects
        DefaultListModel<String> subModel = new DefaultListModel<>();
        JList<String> subList = new JList<>(subModel);
        JScrollPane scrollPane2 = new JScrollPane(subList);
        scrollPane2.setBounds(370, 260, 150, 200);
        parF.add(scrollPane2);

        // when a child is selected from the list
        stuList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && stuList.getSelectedValue() != null) {
                String selectedChild = stuList.getSelectedValue(); // gets value selected by user in list
                subModel.clear(); // resets
                tableModel.setRowCount(0);
                passFail.setText(""); // resets field
                passFail.setBackground(null);

                try {
                    // query for id of selected child
                    ResultSet rs = queryThis("SELECT * FROM tblStudents WHERE firstName='" + selectedChild + "'");
                    if (rs.next()) {
                        // create student object
                        student = new Student(
                            rs.getInt("StuID"),
                            rs.getString("Username"),
                            rs.getString("FirstName"),
                            rs.getString("LastName"),
                            rs.getString("Dob"),
                            rs.getString("Password")
                        );
                    }

                    // query for subjects of child
                    ResultSet rs2 = queryThis(
                        "SELECT DISTINCT Subject FROM tblMarks WHERE StuID=" + student.getStudentId()
                    );
                    while (rs2.next()) {
                        subModel.addElement(rs2.getString("Subject")); // adds to list
                    }

                } catch (Exception ex) { System.out.println("Error selecting child and/or connecting with database"); }
            }
        });

        // when a subject is selected
        subList.addListSelectionListener(e2 -> {
                        if (!e2.getValueIsAdjusting() && subList.getSelectedValue() != null) {
                            String selectedSub = subList.getSelectedValue(); // gets value selected by user in list
                            try {
                                // get marks for selected subject
                                ResultSet rs3 = queryThis(
                                    "SELECT mark FROM tblMarks WHERE StuID=" + student.getStudentId() +
                                    " AND Subject='" + selectedSub + "'"
                                );

                                tableModel.setRowCount(0);
                                while (rs3.next()) {
                                    tableModel.addRow(new Object[]{rs3.getInt("mark")}); 
                                }

                                // get average for pass/fail
                                ResultSet rs4 = queryThis(
                                    "SELECT AVG(mark) as avg_mark FROM tblMarks WHERE StuID=" + student.getStudentId() +
                                    " AND Subject='" + selectedSub + "'"
                                );

                                // sets pass/fail color and text accordingly
                                if (rs4.next()) {
                                    double avg = rs4.getDouble("avg_mark");
                                    if (avg >= 50) {
                                        passFail.setText("Pass");
                                        passFail.setBackground(Color.GREEN);
                                    } else {
                                        passFail.setText("Fail");
                                        passFail.setBackground(Color.RED);
                                    }
                                }

                            } catch (Exception ex) { System.out.println("Error selecting subject and/or connecting with database"); }
                        }
        });

        // generate report of child button
        JButton gR = new JButton("Generate Report");
        gR.setBounds(50, 450, 150, 60);
        gR.setBackground(Color.YELLOW);
        parF.add(gR);
        // when button pressed
        gR.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selectedChild = stuList.getSelectedValue(); // gets value selected by user in list
                if(selectedChild != null) {
                    try {
                        XWPFDocument document = new XWPFDocument(); // initializes word document
                        XWPFParagraph info = document.createParagraph(); // creates paragraph required to write
                        XWPFRun r = info.createRun(); // creates text run required to write

                        // title lines
                        r.setText("STUDENT REPORT");
                        r.addBreak();
                        r.setText("==============");
                        r.addBreak();
                        r.addBreak();

                        // basic info of student
                        r.setText("Student Name:  " + student.getFirstName() + " " + student.getLastName());
                        r.addBreak();
                        r.setText("Student ID: " + student.getStudentId());
                        r.addBreak();
                        r.setText("Date of Birth: " + student.getDob().substring(0,10));
                        r.addBreak();
                        r.setText("Date: " + LocalDate.now());
                        r.addBreak();
                        r.addBreak();
                        r.setText("COURSES:");
                        r.addBreak();
                        r.addBreak();

                        // query for subjects student is enrolled in
                        ResultSet rs = queryThis("SELECT DISTINCT subject FROM tblMarks WHERE stuID=" + student.getStudentId());

                        while (rs.next()) {
                            String sub = rs.getString("subject");

                            // student average
                            ResultSet rs2 = queryThis(
                                "SELECT AVG(mark) as avg_mark FROM tblMarks WHERE StuID=" + student.getStudentId() +
                                " AND Subject='" + sub + "'"
                            );
                            if (rs2.next()) {
                                r.setText(sub + " - " + rs2.getDouble("avg_mark") + "%");
                                r.addBreak();
                            }

                            // overall class average
                            ResultSet rs4 = queryThis(
                                "SELECT AVG(mark) as avg_mark FROM tblMarks WHERE Subject='" + sub + "'"
                            );
                            if (rs4.next()) {
                                r.setText("Class average: " + rs4.getDouble("avg_mark") + "%");
                                r.addBreak();
                            }

                            // teacher
                            ResultSet rs5 = queryThis(
                                "SELECT firstName, lastName FROM tblTeachers WHERE Subject='" + sub + "'"
                            );
                            if (rs5.next()) {
                                r.setText("Teacher: " + rs5.getString("firstName") + " " + rs5.getString("lastName"));
                                r.addBreak();
                            }

                            // teacher comment
                            ResultSet rs6 = queryThis(
                                "SELECT comment FROM tblComments WHERE StuID=" + student.getStudentId() +
                                " AND Subject='" + sub + "'"
                            );
                            if (rs6.next()) {
                                r.setText("Status: " + rs6.getString("comment"));
                            } else {
                                r.setText("Status: No comment");
                            }
                            r.addBreak();

                            // marks for this subject
                            r.addBreak();
                            r.setText("Marks:");
                            r.addBreak();

                            // query for marks of this subject
                            ResultSet rs3 = queryThis("SELECT mark FROM tblMarks WHERE StuID=" + student.getStudentId() + " AND Subject='" + sub + "'");
                            while (rs3.next()) {
                                r.setText(String.valueOf(rs3.getInt("mark")));
                                r.addBreak();
                            }

                            r.addBreak();
                        }                        

                        // saves file
                        FileOutputStream out = new FileOutputStream("Report.docx");
                        document.write(out);
                        out.close();
                        document.close();

                        JOptionPane.showMessageDialog(parF, "Word report generated!");
                    } catch (Exception ex) { System.out.println("Error generating report"); }
                }
            }
        });

        parF.setVisible(true); // makes window visible
    }

    // Student window, takes username as parameter
    static void studentWindow(String username) {
        JFrame studentF = new JFrame("Student Information Panel");
        studentF.setSize(920, 600);
        studentF.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        studentF.setLocationRelativeTo(null); // Center on screen
        studentF.setLayout(null); // enables absolute positioning
        createLogoutButton(studentF);

        // student basic info
        makeLabelField("Username", studentF, 20, 30);
        makeLabelField("First Name", studentF, 20, 60);
        makeLabelField("Last Name", studentF, 20, 90);
        makeLabelField("Date of Birth", studentF, 20, 120);
        makeLabelField("Average", studentF, 20, 150);

        // new password field
        JLabel passLabel = new JLabel("Password");
        passLabel.setBounds(20, 180, 70, 25);
        studentF.add(passLabel);
        JTextField passField = new JTextField();
        passField.setBounds(100, 180, 100, 25);
        studentF.add(passField);
        // save button for new password
        JButton save = new JButton("Save");
        save.setBounds(210, 180, 80, 25);
        save.setBackground(Color.GREEN);
        studentF.add(save);
        save.addActionListener(e -> {
            if (passField.getText().isEmpty()) { // prevents user from entering empty fields
                JOptionPane.showMessageDialog(studentF, "Password field cannot be empty");
                return;
            }
            try {
                updateThis(
                    "UPDATE tblStudents SET Password='" + passField.getText() + 
                    "' WHERE Username='" + username + "'"
                );
                // keeps student object in sync with database
                student.setPassword(passField.getText());
                passField.setText(""); // resets field
                JOptionPane.showMessageDialog(studentF, "Password updated!");
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        // display list for marks
        JTextArea markList = new JTextArea();
        markList.setEditable(false);  // Read-only
        JScrollPane scrollPane = new JScrollPane(markList);
        scrollPane.setBounds(200, 230, 150, 230);  
        studentF.add(scrollPane);

        // subjects ranking from best to worst
        JTextArea subList = new JTextArea();
        subList.setEditable(false);  // Read-only
        JScrollPane scrollPane2 = new JScrollPane(subList);
        scrollPane2.setBounds(370, 230, 180, 290);  
        studentF.add(scrollPane2);
        try {
            // query for average for each subject with ranking
            ResultSet rs = queryThis(
                "SELECT Subject, AVG(mark) as avg_mark FROM tblMarks " +
                "WHERE StuID = " + student.getStudentId() + " " +
                "GROUP BY Subject " +
                "ORDER BY avg_mark DESC"
            );
                    
            StringBuilder display = new StringBuilder();
            display.append("BEST TO WORST SUBJECT\n");
            display.append("=====================\n\n");
                    
            while (rs.next()) {
                String subject = rs.getString("Subject");
                double avgMark = rs.getDouble("avg_mark");
                display.append(subject + " - " + avgMark + "%" + "\n");                        
            }

            subList.setText(display.toString());      
        } catch (Exception ex) {
            subList.setText("Error"); // sets box to error
            System.out.println("Error ranking subject list and/or connecting to database");
        }

        // pass or fail field
        JTextField passFail = new JTextField();
        passFail.setBounds(200, 470, 150, 50);
        passFail.setEditable(false);
        studentF.add(passFail);

        // clickable list of subjects
        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> subList2 = new JList<>(listModel);
        JScrollPane scrollPane4 = new JScrollPane(subList2);
        scrollPane4.setBounds(20, 230, 160, 200);
        studentF.add(scrollPane4);
        createSubListForStudentWindow(listModel);
        // when a subject is selected from the list
        subList2.addListSelectionListener(e -> {
            String subject = subList2.getSelectedValue(); // gets value selected by user in list
            if (subject != null) {
                try {
                    displayS(subject, studentF, markList, passFail); // displays marks and average of subject and pass/fail status
                } catch (Exception ex) {
                    markList.setText("Error");
                    System.out.println("Error displaying subject and/or connecting to database");
                }
            }
        });

        // get all marks button
        JButton bO = new JButton("Overall");
        bO.setBounds(20, 470, 160, 50);
        bO.setBackground(Color.YELLOW);
        studentF.add(bO);
        // action when clicking the overall button
        bO.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    // query for all marks
                    ResultSet rs2 = queryThis("SELECT mark FROM tblMarks WHERE StuID = " + student.getStudentId());
                    
                    // display text
                    StringBuilder display = new StringBuilder();
                    display.append("ALL MARKS\n");
                    display.append("==================\n");
                    
                    while (rs2.next()) {
                        int mark = rs2.getInt("mark");
                        display.append(mark + "\n");                        
                    }
                    
                    // calculate and add average
                    ResultSet rs3 = queryThis("SELECT AVG(mark) FROM tblMarks WHERE StuID = " + student.getStudentId());
                    if (rs3.next()) {
                        double avg = rs3.getDouble(1);
                        display.append("==================\n");
                        display.append("Average: " + String.format("%.2f", avg) + "\n\n");
                        if(avg >= 50) {
                            passFail.setText("Pass");
                            passFail.setBackground(Color.GREEN);
                        }
                        else {
                            passFail.setText("Fail");
                            passFail.setBackground(Color.RED);
                        }
                    }
                    
                    markList.setText(display.toString());
                } catch (Exception ex) {
                    markList.setText("Error");
                    System.out.println("Error creating overall list and/or connecting to database.");
                }
            }
        });

        studentF.setVisible(true); // makes window visible
    }

    // Displays in a specific format for a subject for student panel; takes subject, window, marks, pass/fail status
    static void displayS(String subject, JFrame studentF, JTextArea markList, JTextField passFail) {
        try {            
            // query for marks of subject
            ResultSet rs = queryThis("SELECT mark FROM tblMarks WHERE StuID = " + student.getStudentId() + " AND Subject = '" + subject + "'");
                        
            // display text
            StringBuilder display = new StringBuilder();
            display.append(subject.toUpperCase() + " MARKS\n");
            display.append("==================\n");
                        
            while (rs.next()) {
                int mark = rs.getInt("mark");
                display.append(mark + "\n");                        
            }
                        
            // calculate and add average
            ResultSet rs2 = queryThis("SELECT AVG(mark) FROM tblMarks WHERE StuID = " + student.getStudentId() + " AND Subject = '" + subject + "'");
            if (rs2.next()) {
                double avg = rs2.getDouble(1);
                display.append("==================\n");
                display.append("Average: " + String.format("%.2f", avg) + "\n\n");
            
                if(avg >= 50) {
                    passFail.setText("Pass");
                    passFail.setBackground(Color.GREEN);
                }
                else {
                    passFail.setText("Fail");
                    passFail.setBackground(Color.RED);
                }
            }
                        
            markList.setText(display.toString());
        } catch (Exception ex) {
            markList.setText("Error");
            System.out.println("Error displaying subject list and/or connecting to database.");
        }
    }

    // Checks credentials of user trying to log in, takes username and password as parameters
    static boolean login(String username, String password) {        
        try {            
            // query to search for matching username and password
            ResultSet rs = queryThis("SELECT * FROM tblStudents WHERE Username='" + username + "' AND Password='" + password + "'");
            
            // check if a matching row was found
            if (rs.next()) {
                if(!username.equals("admin")) {
                    // creates student object
                    student = new Student(
                        rs.getInt("StuID"),
                        rs.getString("Username"),
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getString("Dob"),
                        rs.getString("Password")
                    );
                }
                return true;  // login successful
            }

            // query to search for matching teacher username and password
            ResultSet rs2 = queryThis("SELECT * FROM tblTeachers WHERE Username='" + username + "' AND Password='" + password + "'");
            
            // check if a matching row was found
            if (rs2.next()) {
                return true;  // login successful
            }

            // query to search for matching parent username and password
            ResultSet rs3 = queryThis("SELECT * FROM tblParents WHERE Username='" + username + "' AND Password='" + password + "'");
            
            // check if a matching row was found
            if (rs3.next()) {
                return true;  // login successful
            }

            return false; // login unsuccessful
        } catch (Exception e) {
            System.out.println("Error logging in and/or connecting to database");
            return false;
        }
    }
}