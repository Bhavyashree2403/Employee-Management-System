import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Scanner;

class Employee {
    int id;
    String name;
    int casualLeaveBalance = 10;
    int sickLeaveBalance = 10;
    ArrayList<Leave> leaveList = new ArrayList<>();

    Employee(int id, String name) {
        this.id = id;
        this.name = name;
    }
}

class Leave {
    String fromDate;
    String toDate;
    String type;
    String reason;
    String status;

    Leave(String fromDate, String toDate, String type, String reason) {
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.type = type;
        this.reason = reason;
        this.status = "Pending";
    }
}

class Holiday {
    String date;
    String name;

    Holiday(String date, String name) {
        this.date = date;
        this.name = name;
    }
}

public class miniProject {
    static ArrayList<Employee> employees = new ArrayList<>();
    static ArrayList<Holiday> holidays = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nWelcome to the Employee Leave & Holiday Management System\n");
            System.out.println("1. Login as Employee");
            System.out.println("2. Login as Admin");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    employeeLogin();
                    break;
                case 2:
                    adminLogin();
                    break;
                case 3:
                    System.out.println("Thank you for using the system!");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    static void employeeLogin() {
        System.out.print("Enter Employee ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        Employee emp = null;
        for (Employee e : employees) {
            if (e.id == id) {
                emp = e;
                break;
            }
        }
        if (emp == null) {
            emp = new Employee(id, name);
            employees.add(emp);
        }

        System.out.println("Welcome, " + emp.name + "!");
        while (true) {
            System.out.println("1. Apply for Leave");
            System.out.println("2. View Applied Leaves");
            System.out.println("3. Cancel Leave");
            System.out.println("4. Check Leave Balance");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    System.out.print("Enter From Date (dd-mm-yyyy): ");
                    String from = sc.nextLine();
                    System.out.print("Enter To Date (dd-mm-yyyy): ");
                    String to = sc.nextLine();
                    System.out.print("Enter Leave Type (Casual/Sick): ");
                    String type = sc.nextLine().trim();

                    if (!type.equalsIgnoreCase("Casual") && !type.equalsIgnoreCase("Sick")) {
                        System.out.println("Invalid leave type. Please enter either Casual or Sick.");
                        break;
                    }

                    System.out.print("Enter Reason: ");
                    String reason = sc.nextLine();

                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                    LocalDate start = LocalDate.parse(from, formatter);
                    LocalDate end = LocalDate.parse(to, formatter);
                    long leaveDays = ChronoUnit.DAYS.between(start, end) + 1;

                    if (leaveDays <= 0) {
                        System.out.println("Invalid date range. 'To Date' must be after 'From Date'.");
                        break;
                    }

                    if (type.equalsIgnoreCase("Casual")) {
                        if (emp.casualLeaveBalance >= leaveDays) {
                            emp.casualLeaveBalance -= leaveDays;
                            emp.leaveList.add(new Leave(from, to, "Casual", reason));
                            System.out.println("Leave applied successfully. Remaining Casual Leaves: " + emp.casualLeaveBalance);
                        } else {
                            System.out.println("Insufficient casual leave balance.");
                        }
                    } else {
                        if (emp.sickLeaveBalance >= leaveDays) {
                            emp.sickLeaveBalance -= leaveDays;
                            emp.leaveList.add(new Leave(from, to, "Sick", reason));
                            System.out.println("Leave applied successfully. Remaining Sick Leaves: " + emp.sickLeaveBalance);
                        } else {
                            System.out.println("Insufficient sick leave balance.");
                        }
                    }
                    break;
                case 2:
                    if (emp.leaveList.isEmpty()) {
                        System.out.println("No leaves applied.");
                    } else {
                        int i = 1;
                        for (Leave l : emp.leaveList) {
                            System.out.println(i++ + ". " + l.fromDate + " to " + l.toDate + " - " + l.type + ": " + l.reason + " [Status: " + l.status + "]");
                        }
                    }
                    break;
                case 3:
                    if (emp.leaveList.isEmpty()) {
                        System.out.println("No leaves to cancel.");
                    } else {
                        System.out.print("Enter leave number to cancel: ");
                        int index = sc.nextInt();
                        sc.nextLine();
                        if (index < 1 || index > emp.leaveList.size()) {
                            System.out.println("Invalid index.");
                        } else {
                            emp.leaveList.remove(index - 1);
                            System.out.println("Leave cancelled.");
                        }
                    }
                    break;
                case 4:
                    System.out.println("Casual Leave Balance: " + emp.casualLeaveBalance);
                    System.out.println("Sick Leave Balance: " + emp.sickLeaveBalance);
                    break;
                case 5:
                    System.out.println("Logging out successfully...");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    static void adminLogin() {
        System.out.print("Enter admin password: ");
        String password = sc.nextLine();
        if (!password.equals("1234")) {
            System.out.println("Wrong password.");
            return;
        }
        System.out.println("Admin login successful.");

        while (true) {
            System.out.println("\n1. Approve/Reject Leave Requests");
            System.out.println("2. View Public Holidays");
            System.out.println("3. Add Public Holiday");
            System.out.println("4. Remove Holiday");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    System.out.println("Leave Requests Pending Approval:");
                    int leaveIndex = 1;
                    for (Employee e : employees) {
                        for (Leave l : e.leaveList) {
                            if (l.status.equals("Pending")) {
                                System.out.println(leaveIndex++ + ". " + e.name + " - " + l.fromDate + " to " + l.toDate + " [" + l.type + "] - Reason: " + l.reason);
                            }
                        }
                    }
                    System.out.print("Enter leave number to approve/reject: ");
                    int leaveChoice = sc.nextInt();
                    sc.nextLine();
                    boolean found = false;
                    for (Employee e : employees) {
                        for (Leave l : e.leaveList) {
                            if (l.status.equals("Pending")) {
                                if (--leaveChoice == 0) {
                                    found = true;
                                    System.out.println("1. Approve");
                                    System.out.println("2. Reject");
                                    System.out.print("Enter your choice: ");
                                    int action = sc.nextInt();
                                    sc.nextLine();
                                    if (action == 1) {
                                        l.status = "Approved";
                                        System.out.println("Leave approved.");
                                    } else if (action == 2) {
                                        l.status = "Rejected";
                                        System.out.println("Leave rejected.");
                                    } else {
                                        System.out.println("Invalid choice.");
                                    }
                                    break;
                                }
                            }
                        }
                        if (found) break;
                    }
                    if (!found) {
                        System.out.println("Leave not found.");
                    }
                    break;
                case 2:
                    if (holidays.isEmpty()) {
                        System.out.println("No holidays added.");
                    } else {
                        int i = 1;
                        for (Holiday h : holidays) {
                            System.out.println(i++ + ". " + h.date + " - " + h.name);
                        }
                    }
                    break;
                case 3:
                    System.out.print("Enter Holiday Date (dd-mm-yyyy): ");
                    String date = sc.nextLine();
                    System.out.print("Enter Holiday Name: ");
                    String name = sc.nextLine();
                    holidays.add(new Holiday(date, name));
                    System.out.println("Holiday added.");
                    break;
                case 4:
                    if (holidays.isEmpty()) {
                        System.out.println("No holidays to remove.");
                    } else {
                        System.out.print("Enter holiday number to remove: ");
                        int index = sc.nextInt();
                        sc.nextLine();
                        if (index < 1 || index > holidays.size()) {
                            System.out.println("Invalid index.");
                        } else {
                            holidays.remove(index - 1);
                            System.out.println("Holiday removed.");
                        }
                    }
                    break;
                case 5:
                    System.out.println("Logging out successfully...");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
