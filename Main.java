import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    static Scanner input = new Scanner(System.in);
    static ArrayList<Department> departments = new ArrayList<>();
    static ArrayList<CustomerInfo> customers = new ArrayList<>();
    static ArrayList<User> users = new ArrayList<>();
    static ArrayList<ErrorRecord> errors = new ArrayList<>();


    static int nextDepartmentId = 1;
    static int nextCustomerId = 1;

    public static void main(String[] args) {
        createStartData();

        System.out.println("======================");
        System.out.println("  BUSINESS MANGEMENT SYSTEM ");
        System.out.println("======================");

        User currentUser = login();
        if (currentUser == null){
            System.out.println("Too many failed attempts. The program will close.");
            return;
        }

        System.out.println("\nWelcome, " + currentUser.getUsername()
                + " (" + currentUser.getRole() + ")");
        mainMenu(currentUser);
        System.out.println("you have been logged out. Goodbye!");
    

    }
        static void createStartData(){
        departments.add(new Department(nextDepartmentId++,"Sales","Ahmed"));
        departments.add(new Department(nextDepartmentId++,"Accounting","Sara"));
        departments.add(new Department(nextDepartmentId++,"Support","Omar"));

        customers.add(new CustomerInfo(nextCustomerId++,"Mona Ali","01011111111","mona@mail.com"));
        customers.add(new CustomerInfo(nextCustomerId++,"Karim Hassan","01022222222","karim@mail.com"));

        users.add(new User("owner", "Owner@123", "Owner", 0));
        users.add(new User("admin","Admin@123", "Admin", 0));
        users.add(new User("employee","Emp@123", "Employee", 0));
        users.add(new User("customer","Cust@123", "Customer", 1));


}
        
static User login() {
    int unknownTries = 0;

    while (true) {
        System.out.println("\n--- LOGIN ---");

        String username = readText("Username: ");
        String password = readText("Password: ");

        User user = findUser(username);

        if (user == null) {
            unknownTries++;

            System.out.println("Error: Wrong username or password.");

            if (unknownTries >= 3) {
                return null;
            }

            continue;
        }

        if (user.isLocked()) {
            System.out.println("Error: This account is locked after 3 failed attempts.");
            return null;
        }

        if (user.checkPassword(password)) {
            user.resetAttempts();
            return user;
        } else {
            user.addFailedAttempts();

            if (user.isLocked()) {
                System.out.println("Account locked after 3 failed attempts.");
                return null;
            } else {
                System.out.println("Wrong password. Attempts left: "
                        + user.getAttemptsLeft());
            }
        }
    }
}

static User findUser(String username) {
    for (User u : users) {
        if (u.getUsername().equals(username)) {
            return u;
        }
    }

    return null;
}



        static void mainMenu(User user) {

        boolean running = true;

        while (running) {

            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Department Management");
            System.out.println("2. Customer Management");
            System.out.println("3. Responsibility Management");
            System.out.println("4. View Reports");
            System.out.println("5. Log Out");

            int choice = readNumber("Choose (1-5): ", 1, 5);

            switch (choice) {

                case 1:
                    departmentMenu(user);
                    break;

                case 2:
                    customerMenu(user);
                    break;

                case 3:
                    responsibilityMenu(user);
                    break;

                case 4:
                    reportsMenu(user);
                    break;

                case 5:
                    running = false;
                    System.out.println("Logged out successfully.");
                    break;
            }
        }
    }

    // Check user roles
    static boolean isStaff(User user) {

        String role = user.getRole();

        return role.equals("Owner") ||
               role.equals("Admin") ||
               role.equals("Employee");
    }

    static boolean isManager(User user) {

        return user.getRole().equals("Owner") ||
               user.getRole().equals("Admin");
    }

    static void accessDenied() {

        System.out.println("Access denied: your role cannot use this feature.");
    }

    // Department Management
    static void departmentMenu(User user) {

        if (!isStaff(user)) {
            accessDenied();
            return;
        }

        boolean back = false;

        while (!back) {

            System.out.println("\n--- Department Management ---");
            System.out.println("1. View departments");
            System.out.println("2. Add department");
            System.out.println("3. Change department manager");
            System.out.println("4. Back");

            int choice = readNumber("Choose (1-4): ", 1, 4);

            if (choice == 1) {
                showDepartments();

            } else if (choice == 2 || choice == 3) {

                if (!isManager(user)) {
                    System.out.println("Access denied: employees can only view departments.");

                } else if (choice == 2) {
                    addDepartment();

                } else {
                    changeManager();
                }

            } else {
                back = true;
            }
        }
    }

    static void showDepartments() {

        System.out.println("\nDepartments:");

        for (Department d : departments) {
            System.out.println(d);
        }
    }

    static void addDepartment() {

        String name = readText("Department name: ");
        String manager = readText("Manager name: ");

        departments.add(new Department(nextDepartmentId++, name, manager));

        System.out.println("Department added.");
    }

    static void changeManager() {

        showDepartments();

        int id = readNumber("Department id: ", 1, 100000);

        Department d = findDepartment(id);

        if (d == null) {
            System.out.println("Error: no department with that id.");
            return;
        }

        d.setManager(readText("New manager name: "));

        System.out.println("Manager updated.");
    }

    static Department findDepartment(int id) {

        for (Department d : departments) {

            if (d.getId() == id) {
                return d;
            }
        }

        return null;
    }

    // Customer Management
    // Only the owner can access customer information
    static void customerMenu(User user) {

        if (!user.getRole().equals("Owner")) {
            accessDenied();
            return;
        }

        boolean back = false;

        while (!back) {

            System.out.println("\n--- Customer Management ---");
            System.out.println("1. View all customers");
            System.out.println("2. Add customer");
            System.out.println("3. Update customer");
            System.out.println("4. Search customer by name");
            System.out.println("5. Back");

            int choice = readNumber("Choose (1-5): ", 1, 5);

            switch (choice) {

                case 1:
                    showCustomers();
                    break;

                case 2:
                    addCustomer();
                    break;

                case 3:
                    updateCustomer();
                    break;

                case 4:
                    searchCustomer();
                    break;

                case 5:
                    back = true;
                    break;
            }
        }
    }

    static void showCustomers() {

        System.out.println("\nCustomers:");

        if (customers.isEmpty()) {
            System.out.println("No customers yet.");
        }

        for (CustomerInfo c : customers) {
            System.out.println(c);
        }
    }

    static void addCustomer() {

        String name = readText("Customer name: ");
        String phone = readPhone("Phone (digits only): ");
        String email = readEmail("Email: ");

        customers.add(new CustomerInfo(nextCustomerId++, name, phone, email));

        System.out.println("Customer added.");
    }

    static void updateCustomer() {

        showCustomers();

        int id = readNumber("Customer id to update: ", 1, 100000);

        CustomerInfo c = findCustomer(id);

        if (c == null) {
            System.out.println("Error: no customer with that id.");
            return;
        }

        c.setName(readText("New name: "));
        c.setPhone(readPhone("New phone (digits only): "));
        c.setEmail(readEmail("New email: "));

        System.out.println("Customer updated.");
    }

    static void searchCustomer() {

        String word = readText("Search for: ").toLowerCase();

        boolean found = false;

        for (CustomerInfo c : customers) {

            if (c.getName().toLowerCase().contains(word)) {
                System.out.println(c);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No customer found.");
        }
    }

    static CustomerInfo findCustomer(int id) {

        for (CustomerInfo c : customers) {

            if (c.getId() == id) {
                return c;
            }
        }

        return null;
    }

    // Responsibility Management
    static void responsibilityMenu(User user) {

        if (!isStaff(user)) {
            accessDenied();
            return;
        }

        boolean back = false;

        while (!back) {

            System.out.println("\n--- Responsibility Management ---");
            System.out.println("1. Record an error");
            System.out.println("2. View recorded errors");
            System.out.println("3. Back");

            int choice = readNumber("Choose (1-3): ", 1, 3);

            if (choice == 1) {

                showDepartments();

                int id = readNumber("Department id: ", 1, 100000);

                Department d = findDepartment(id);

                if (d == null) {
                    System.out.println("Error: no department with that id.");

                } else {

                    String description = readText("What was the error? ");
                    String person = readText("Who is responsible? ");

                    errors.add(new ErrorRecord(
                        description,
                        d.getName(),
                        person,
                        user.getUsername()
                    ));

                    System.out.println("Error recorded.");
                }

            } else if (choice == 2) {

                System.out.println("\nRecorded errors:");

                if (errors.isEmpty()) {
                    System.out.println("No errors recorded.");
                }

                for (ErrorRecord e : errors) {
                    System.out.println(e);
                }

            } else {
                back = true;
            }
        }
    }

    // Reports
    static void reportsMenu(User user) {

        String role = user.getRole();

        if (role.equals("Owner")) {

            System.out.println("\n===== FULL REPORT =====");

            printDepartmentReport();

            System.out.println("\nCustomers: " + customers.size());

            for (CustomerInfo c : customers) {
                System.out.println(c);
            }

            System.out.println("\nTotal errors recorded: " + errors.size());

        } else if (role.equals("Admin") || role.equals("Employee")) {

            System.out.println("\n===== DEPARTMENT REPORT =====");

            printDepartmentReport();

        } else {

            System.out.println("\n===== MY ACCOUNT =====");

            CustomerInfo me = findCustomer(user.getCustomerId());

            if (me == null) {
                System.out.println("No customer details found.");
            } else {
                System.out.println(me);
            }
        }
    }

    static void printDepartmentReport() {

        for (Department d : departments) {

            int count = 0;

            for (ErrorRecord e : errors) {

                if (e.getDepartment().equals(d.getName())) {
                    count++;
                }
            }

            System.out.println(d + " - errors: " + count);
        }
    }

    // Input methods
    static String readText(String message) {

        while (true) {

            System.out.print(message);

            String text = input.nextLine().trim();

            if (!text.isEmpty()) {
                return text;
            }

            System.out.println("Error: this field cannot be empty.");
        }
    }

    static int readNumber(String message, int min, int max) {

        while (true) {

            System.out.print(message);

            String text = input.nextLine().trim();

            try {

                int number = Integer.parseInt(text);

                if (number >= min && number <= max) {
                    return number;
                }

                System.out.println("Error: enter a number from " + min + " to " + max + ".");

            } catch (NumberFormatException e) {

                System.out.println("Error: please enter a valid number.");
            }
        }
    }

    static String readPhone(String message) {

        while (true) {

            String phone = readText(message);

            if (phone.matches("[0-9]{8,15}")) {
                return phone;
            }

            System.out.println("Error: phone must be 8 to 15 digits.");
        }
    }

    static String readEmail(String message) {

        while (true) {

            String email = readText(message);

            if (email.contains("@") && email.contains(".") && !email.contains(" ")) {
                return email;
            }

            System.out.println("Error: email must look like name@mail.com");
        }
    }
}

// User Class

class User {

    private String username;
    private String password;
    private String role;
    private int customerId;


    private int failedAttempts = 0;
    private boolean locked = false;

    public User(String username, String password,
                String role, int customerId) {

        this.username = username;
        this.password = password;
        this.role = role;
        this.customerId = customerId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public int getCustomerId() {
        return customerId;
    }

    public boolean isLocked() {
        return locked;
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    public void resetAttempts() {
        failedAttempts = 0;
    }

    public void addFailedAttempts() {
        failedAttempts++;

        if (failedAttempts >= 3) {
            locked = true;
        }
    }

    public int getAttemptsLeft() {
        return 3 - failedAttempts;
    }
}


// Department Class
class Department {

    private int id;
    private String name;
    private String manager;

    public Department(int id, String name, String manager) {

        this.id = id;
        this.name = name;
        this.manager = manager;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    public String toString() {
        return "ID: " + id + " | Department: " + name + " | Manager: " + manager;
    }
}

// Customer Class
class CustomerInfo {

    private int id;
    private String name;
    private String phone;
    private String email;

    public CustomerInfo(int id, String name, String phone, String email) {

        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String toString() {
        return "ID: " + id + " | Name: " + name +
               " | Phone: " + phone + " | Email: " + email;
    }
}

// Error Record Class
class ErrorRecord {

    private String description;
    private String department;
    private String person;
    private String recordedBy;

    public ErrorRecord(String description, String department,
                       String person, String recordedBy) {

        this.description = description;
        this.department = department;
        this.person = person;
        this.recordedBy = recordedBy;
    }

    public String getDepartment() {
        return department;
    }

    public String toString() {

        return "Department: " + department +
               " | Error: " + description +
               " | Responsible: " + person +
               " | Recorded by: " + recordedBy;
    }
}

