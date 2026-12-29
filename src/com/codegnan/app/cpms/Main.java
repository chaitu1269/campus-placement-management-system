package com.codegnan.app.cpms;

import java.sql.*;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        String url = "jdbc:mysql://localhost:3306/campus_placement_db";
        String username = "root";
        String password = "root";

        try (Connection con = DriverManager.getConnection(url, username, password)) {

            System.out.println("Database Connected Successfully!");

            int mainChoice = -1;

            while (mainChoice != 0) {

                System.out.println("\n========================================");
                System.out.println(" CAMPUS PLACEMENT MANAGEMENT SYSTEM");
                System.out.println("========================================");
                System.out.println("1. Register Student");
                System.out.println("2. Admin Menu");
                System.out.println("3. Student Menu");
                System.out.println("0. Exit");
                System.out.print("Enter your choice: ");

                try {
                    mainChoice = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }

                switch (mainChoice) {

                    // STUDENT REGISTRATION
                    case 1: {

                        System.out.print("Enter Student Name: ");
                        String studentName = sc.nextLine().trim();

                        System.out.print("Enter Department: ");
                        String department = sc.nextLine().trim();

                        if (studentName.isEmpty() || department.isEmpty()) {
                            System.out.println("Name and department cannot be empty.");
                            break;
                        }

                        int[] marks = new int[6];
                        double total = 0;
                        boolean validMarks = true;

                        System.out.println("Enter Six Semester Marks:");

                        for (int i = 0; i < 6; i++) {
                            System.out.print("Semester " + (i + 1) + ": ");

                            try {
                                marks[i] = Integer.parseInt(sc.nextLine());

                                if (marks[i] < 0 || marks[i] > 100) {
                                    System.out.println("Marks must be between 0 and 100.");
                                    validMarks = false;
                                    break;
                                }

                                total += marks[i];

                            } catch (NumberFormatException e) {
                                System.out.println("Enter valid numeric marks.");
                                validMarks = false;
                                break;
                            }
                        }

                        if (!validMarks) {
                            break;
                        }

                        double average = total / 6;

                        System.out.print("Enter Skills (comma separated): ");
                        String skillInput = sc.nextLine();

                        LinkedHashSet<String> skills = new LinkedHashSet<>();

                        for (String skill : skillInput.split(",")) {
                            if (!skill.trim().isEmpty()) {
                                skills.add(skill.trim().toUpperCase(Locale.ROOT));
                            }
                        }

                        boolean oldAutoCommit = con.getAutoCommit();

                        try {
                            con.setAutoCommit(false);

                            int studentId = 0;

                            String studentSql =
                                    "INSERT INTO students (student_name, department) VALUES (?, ?)";

                            try (PreparedStatement ps = con.prepareStatement(
                                    studentSql, Statement.RETURN_GENERATED_KEYS)) {

                                ps.setString(1, studentName);
                                ps.setString(2, department);
                                ps.executeUpdate();

                                try (ResultSet rs = ps.getGeneratedKeys()) {
                                    if (rs.next()) {
                                        studentId = rs.getInt(1);
                                    } else {
                                        throw new SQLException("Student ID was not generated.");
                                    }
                                }
                            }

                            String marksSql =
                                    "INSERT INTO student_semester_marks "
                                    + "(student_id, semester_no, percentage) VALUES (?, ?, ?)";

                            try (PreparedStatement ps = con.prepareStatement(marksSql)) {

                                for (int i = 0; i < 6; i++) {
                                    ps.setInt(1, studentId);
                                    ps.setInt(2, i + 1);
                                    ps.setInt(3, marks[i]);
                                    ps.addBatch();
                                }

                                ps.executeBatch();
                            }

                            String skillsSql =
                                    "INSERT INTO student_skills (student_id, skill_name) VALUES (?, ?)";

                            try (PreparedStatement ps = con.prepareStatement(skillsSql)) {

                                for (String skill : skills) {
                                    ps.setInt(1, studentId);
                                    ps.setString(2, skill);
                                    ps.addBatch();
                                }

                                if (!skills.isEmpty()) {
                                    ps.executeBatch();
                                }
                            }

                            con.commit();

                            System.out.println("\nStudent Registered Successfully!");
                            System.out.println("Student ID: " + studentId);
                            System.out.println("Student Name: " + studentName);
                            System.out.println("Department: " + department);
                            System.out.printf("Average Percentage: %.2f%%\n", average);
                            System.out.println("Skills: " + skills);

                        } catch (SQLException e) {
                            con.rollback();
                            System.out.println("Registration Failed: " + e.getMessage());

                        } finally {
                            con.setAutoCommit(oldAutoCommit);
                        }

                        break;
                    }

                    // ADMIN MENU
                    case 2: {

                        int adminChoice = -1;

                        while (adminChoice != 0) {

                            System.out.println("\n========== ADMIN MENU ==========");
                            System.out.println("1. View All Students");
                            System.out.println("2. Add Job");
                            System.out.println("3. View All Jobs");
                            System.out.println("4. View All Applications");
                            System.out.println("5. Update Application Status");
                            System.out.println("6. Admin Reports");
                            System.out.println("0. Back to Main Menu");
                            System.out.print("Enter your choice: ");

                            try {
                                adminChoice = Integer.parseInt(sc.nextLine());
                            } catch (NumberFormatException e) {
                                System.out.println("Please enter a valid number.");
                                continue;
                            }

                            switch (adminChoice) {

                                // VIEW ALL STUDENTS
                                case 1: {

                                    String sql = "SELECT * FROM students ORDER BY student_id";

                                    try (PreparedStatement ps = con.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        System.out.println("\n========== ALL STUDENTS ==========");

                                        boolean found = false;

                                        while (rs.next()) {
                                            found = true;

                                            System.out.println("--------------------------------");
                                            System.out.println("Student ID: " + rs.getInt("student_id"));
                                            System.out.println("Name: " + rs.getString("student_name"));
                                            System.out.println("Department: " + rs.getString("department"));
                                            System.out.println("Created At: " + rs.getTimestamp("created_at"));
                                        }

                                        if (!found) {
                                            System.out.println("No students found.");
                                        }
                                    }

                                    break;
                                }

                                // ADD JOB
                                case 2: {

                                    System.out.print("Enter Company Name: ");
                                    String companyName = sc.nextLine().trim();

                                    System.out.print("Enter Job Title: ");
                                    String jobTitle = sc.nextLine().trim();

                                    if (companyName.isEmpty() || jobTitle.isEmpty()) {
                                        System.out.println("Company name and job title cannot be empty.");
                                        break;
                                    }

                                    System.out.print("Enter Minimum Percentage: ");

                                    double minPercentage;

                                    try {
                                        minPercentage = Double.parseDouble(sc.nextLine());

                                        if (!Double.isFinite(minPercentage)
                                                || minPercentage < 0
                                                || minPercentage > 100) {
                                            System.out.println("Percentage must be between 0 and 100.");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid percentage.");
                                        break;
                                    }

                                    String sql = "INSERT INTO jobs "
                                            + "(company_name, job_title, min_percentage) VALUES (?, ?, ?)";

                                    try (PreparedStatement ps = con.prepareStatement(
                                            sql, Statement.RETURN_GENERATED_KEYS)) {

                                        ps.setString(1, companyName);
                                        ps.setString(2, jobTitle);
                                        ps.setDouble(3, minPercentage);

                                        ps.executeUpdate();

                                        try (ResultSet rs = ps.getGeneratedKeys()) {
                                            if (rs.next()) {
                                                System.out.println("\nJob Added Successfully!");
                                                System.out.println("Job ID: " + rs.getInt(1));
                                                System.out.println("Company: " + companyName);
                                                System.out.println("Job Title: " + jobTitle);
                                                System.out.println("Minimum Percentage: " + minPercentage);
                                            }
                                        }
                                    }

                                    break;
                                }

                                // VIEW ALL JOBS
                                case 3: {

                                    String sql = "SELECT * FROM jobs ORDER BY job_id";

                                    try (PreparedStatement ps = con.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        System.out.println("\n========== ALL JOBS ==========");

                                        boolean found = false;

                                        while (rs.next()) {
                                            found = true;

                                            System.out.println("--------------------------------");
                                            System.out.println("Job ID: " + rs.getInt("job_id"));
                                            System.out.println("Company: " + rs.getString("company_name"));
                                            System.out.println("Job Title: " + rs.getString("job_title"));
                                            System.out.println("Minimum Percentage: "
                                                    + rs.getDouble("min_percentage") + "%");
                                            System.out.println("Created At: " + rs.getTimestamp("created_at"));
                                        }

                                        if (!found) {
                                            System.out.println("No jobs available.");
                                        }
                                    }

                                    break;
                                }

                                // VIEW ALL APPLICATIONS
                                case 4: {

                                    String sql = "SELECT ja.application_id, ja.student_id, "
                                            + "s.student_name, s.department, j.company_name, "
                                            + "j.job_title, ja.application_status, ja.applied_at "
                                            + "FROM job_applications ja "
                                            + "JOIN students s ON ja.student_id = s.student_id "
                                            + "JOIN jobs j ON ja.job_id = j.job_id "
                                            + "ORDER BY ja.application_id";

                                    try (PreparedStatement ps = con.prepareStatement(sql);
                                         ResultSet rs = ps.executeQuery()) {

                                        System.out.println("\n========== ALL APPLICATIONS ==========");

                                        boolean found = false;

                                        while (rs.next()) {
                                            found = true;

                                            System.out.println("--------------------------------");
                                            System.out.println("Application ID: "
                                                    + rs.getInt("application_id"));
                                            System.out.println("Student ID: "
                                                    + rs.getInt("student_id"));
                                            System.out.println("Student Name: "
                                                    + rs.getString("student_name"));
                                            System.out.println("Department: "
                                                    + rs.getString("department"));
                                            System.out.println("Company: "
                                                    + rs.getString("company_name"));
                                            System.out.println("Job Title: "
                                                    + rs.getString("job_title"));
                                            System.out.println("Status: "
                                                    + rs.getString("application_status"));
                                            System.out.println("Applied At: "
                                                    + rs.getTimestamp("applied_at"));
                                        }

                                        if (!found) {
                                            System.out.println("No applications found.");
                                        }
                                    }

                                    break;
                                }

                                // UPDATE APPLICATION STATUS
                                case 5: {

                                    System.out.println("\n========== UPDATE APPLICATION STATUS ==========");

                                    System.out.print("Enter Application ID: ");

                                    int applicationId;

                                    try {
                                        applicationId = Integer.parseInt(sc.nextLine());

                                        if (applicationId <= 0) {
                                            System.out.println("Application ID must be positive.");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Please enter a valid Application ID.");
                                        break;
                                    }

                                    String checkSql =
                                            "SELECT application_status FROM job_applications "
                                            + "WHERE application_id = ?";

                                    String currentStatus = null;

                                    try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                                        ps.setInt(1, applicationId);

                                        try (ResultSet rs = ps.executeQuery()) {
                                            if (rs.next()) {
                                                currentStatus = rs.getString("application_status");
                                            }
                                        }
                                    }

                                    if (currentStatus == null) {
                                        System.out.println("Application ID not found.");
                                        break;
                                    }

                                    System.out.println("Current Status: " + currentStatus);

                                    if (!currentStatus.equalsIgnoreCase("PENDING")) {
                                        System.out.println("Only PENDING applications can be updated.");
                                        System.out.println("This application is already " + currentStatus + ".");
                                        break;
                                    }

                                    System.out.println("\nSelect New Status:");
                                    System.out.println("1. SELECTED");
                                    System.out.println("2. REJECTED");
                                    System.out.print("Enter your choice: ");

                                    int statusChoice;

                                    try {
                                        statusChoice = Integer.parseInt(sc.nextLine());
                                    } catch (NumberFormatException e) {
                                        System.out.println("Please enter a valid choice.");
                                        break;
                                    }

                                    String newStatus;

                                    if (statusChoice == 1) {
                                        newStatus = "SELECTED";
                                    } else if (statusChoice == 2) {
                                        newStatus = "REJECTED";
                                    } else {
                                        System.out.println("Invalid status choice.");
                                        break;
                                    }

                                    String updateSql =
                                            "UPDATE job_applications "
                                            + "SET application_status = ? "
                                            + "WHERE application_id = ? "
                                            + "AND application_status = 'PENDING'";

                                    try (PreparedStatement ps = con.prepareStatement(updateSql)) {

                                        ps.setString(1, newStatus);
                                        ps.setInt(2, applicationId);

                                        int rowsUpdated = ps.executeUpdate();

                                        if (rowsUpdated > 0) {
                                            System.out.println("\nApplication Status Updated Successfully!");
                                            System.out.println("Application ID: " + applicationId);
                                            System.out.println("Old Status: PENDING");
                                            System.out.println("New Status: " + newStatus);
                                        } else {
                                            System.out.println("Status was not updated.");
                                            System.out.println("The application may have already been updated.");
                                        }
                                    }

                                    break;
                                }

                                // ADMIN REPORTS
                                case 6: {

                                    System.out.println("\n========== ADMIN REPORTS ==========");

                                    String reportSql =
                                            "SELECT "
                                            + "(SELECT COUNT(*) FROM students) AS total_students, "
                                            + "(SELECT COUNT(*) FROM jobs) AS total_jobs, "
                                            + "(SELECT COUNT(*) FROM job_applications) AS total_applications, "
                                            + "(SELECT COUNT(*) FROM job_applications "
                                            + "WHERE application_status = 'PENDING') AS pending_applications, "
                                            + "(SELECT COUNT(*) FROM job_applications "
                                            + "WHERE application_status = 'SELECTED') AS selected_applications, "
                                            + "(SELECT COUNT(*) FROM job_applications "
                                            + "WHERE application_status = 'REJECTED') AS rejected_applications";

                                    try (PreparedStatement ps = con.prepareStatement(reportSql);
                                         ResultSet rs = ps.executeQuery()) {

                                        if (rs.next()) {

                                            System.out.println("--------------------------------");
                                            System.out.println("Total Students: "
                                                    + rs.getInt("total_students"));

                                            System.out.println("Total Jobs: "
                                                    + rs.getInt("total_jobs"));

                                            System.out.println("Total Applications: "
                                                    + rs.getInt("total_applications"));

                                            System.out.println("--------------------------------");
                                            System.out.println("Pending Applications: "
                                                    + rs.getInt("pending_applications"));

                                            System.out.println("Selected Applications: "
                                                    + rs.getInt("selected_applications"));

                                            System.out.println("Rejected Applications: "
                                                    + rs.getInt("rejected_applications"));

                                            System.out.println("--------------------------------");
                                            System.out.println("Report Generated Successfully!");
                                        }
                                    }

                                    break;
                                }

                                case 0:
                                    System.out.println("Returning to Main Menu...");
                                    break;

                                default:
                                    System.out.println("Invalid Admin Choice.");
                            }
                        }

                        break;
                    }

                    // STUDENT MENU
                    case 3: {

                        int studentChoice = -1;

                        while (studentChoice != 0) {

                            System.out.println("\n========== STUDENT MENU ==========");
                            System.out.println("1. View Own Profile");
                            System.out.println("2. View Available Jobs");
                            System.out.println("3. Apply for Jobs");
                            System.out.println("4. View My Applications");
                            System.out.println("0. Back to Main Menu");
                            System.out.print("Enter your choice: ");

                            try {
                                studentChoice = Integer.parseInt(sc.nextLine());
                            } catch (NumberFormatException e) {
                                System.out.println("Please enter a valid number.");
                                continue;
                            }

                            switch (studentChoice) {

                                // VIEW OWN PROFILE
                                case 1: {

                                    System.out.print("Enter Student ID: ");

                                    int studentId;

                                    try {
                                        studentId = Integer.parseInt(sc.nextLine());

                                        if (studentId <= 0) {
                                            System.out.println("Student ID must be positive.");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid Student ID.");
                                        break;
                                    }

                                    String studentSql =
                                            "SELECT * FROM students WHERE student_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(studentSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            if (!rs.next()) {
                                                System.out.println("Student not found.");
                                                break;
                                            }

                                            System.out.println("\n========== STUDENT PROFILE ==========");
                                            System.out.println("Student ID: " + rs.getInt("student_id"));
                                            System.out.println("Name: " + rs.getString("student_name"));
                                            System.out.println("Department: " + rs.getString("department"));
                                            System.out.println("Created At: " + rs.getTimestamp("created_at"));
                                        }
                                    }

                                    double totalMarks = 0;
                                    int markCount = 0;

                                    String marksSql =
                                            "SELECT semester_no, percentage "
                                            + "FROM student_semester_marks "
                                            + "WHERE student_id = ? ORDER BY semester_no";

                                    try (PreparedStatement ps = con.prepareStatement(marksSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.println("\nSemester Marks:");

                                            while (rs.next()) {
                                                System.out.println("Semester "
                                                        + rs.getInt("semester_no") + ": "
                                                        + rs.getDouble("percentage"));

                                                totalMarks += rs.getDouble("percentage");
                                                markCount++;
                                            }
                                        }
                                    }

                                    if (markCount > 0) {
                                        System.out.printf("Average Percentage: %.2f%%\n",
                                                totalMarks / markCount);
                                    }

                                    String skillsSql =
                                            "SELECT skill_name FROM student_skills WHERE student_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(skillsSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.println("\nSkills:");

                                            boolean found = false;

                                            while (rs.next()) {
                                                found = true;
                                                System.out.println("- " + rs.getString("skill_name"));
                                            }

                                            if (!found) {
                                                System.out.println("No skills found.");
                                            }
                                        }
                                    }

                                    break;
                                }

                                // VIEW AVAILABLE JOBS
                                case 2: {

                                    System.out.print("Enter Student ID: ");

                                    int studentId;

                                    try {
                                        studentId = Integer.parseInt(sc.nextLine());

                                        if (studentId <= 0) {
                                            System.out.println("Student ID must be positive.");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid Student ID.");
                                        break;
                                    }

                                    double average = 0;
                                    boolean studentFound = false;

                                    String avgSql =
                                            "SELECT AVG(percentage) AS average_marks "
                                            + "FROM student_semester_marks WHERE student_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(avgSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {
                                            if (rs.next() && rs.getObject("average_marks") != null) {
                                                average = rs.getDouble("average_marks");
                                                studentFound = true;
                                            }
                                        }
                                    }

                                    if (!studentFound) {
                                        System.out.println("Student not found or marks unavailable.");
                                        break;
                                    }

                                    String jobsSql = "SELECT * FROM jobs ORDER BY job_id";

                                    try (PreparedStatement ps = con.prepareStatement(jobsSql);
                                         ResultSet rs = ps.executeQuery()) {

                                        System.out.println("\n========== AVAILABLE JOBS ==========");
                                        System.out.printf("Your Average: %.2f%%\n", average);

                                        boolean found = false;

                                        while (rs.next()) {
                                            found = true;

                                            double minimum = rs.getDouble("min_percentage");

                                            System.out.println("--------------------------------");
                                            System.out.println("Job ID: " + rs.getInt("job_id"));
                                            System.out.println("Company: " + rs.getString("company_name"));
                                            System.out.println("Job Title: " + rs.getString("job_title"));
                                            System.out.println("Minimum Percentage: " + minimum + "%");

                                            if (average >= minimum) {
                                                System.out.println("Eligibility: ELIGIBLE");
                                            } else {
                                                System.out.println("Eligibility: NOT ELIGIBLE");
                                            }
                                        }

                                        if (!found) {
                                            System.out.println("No jobs available.");
                                        }
                                    }

                                    break;
                                }

                                // APPLY FOR JOBS
                                case 3: {

                                    System.out.print("Enter Student ID: ");

                                    int studentId;

                                    try {
                                        studentId = Integer.parseInt(sc.nextLine());

                                        if (studentId <= 0) {
                                            System.out.println("Student ID must be positive.");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid Student ID.");
                                        break;
                                    }

                                    System.out.print("Enter Job ID: ");

                                    int jobId;

                                    try {
                                        jobId = Integer.parseInt(sc.nextLine());

                                        if (jobId <= 0) {
                                            System.out.println("Job ID must be positive.");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid Job ID.");
                                        break;
                                    }

                                    double average = 0;
                                    boolean studentFound = false;

                                    String avgSql =
                                            "SELECT AVG(percentage) AS average_marks "
                                            + "FROM student_semester_marks WHERE student_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(avgSql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {
                                            if (rs.next() && rs.getObject("average_marks") != null) {
                                                average = rs.getDouble("average_marks");
                                                studentFound = true;
                                            }
                                        }
                                    }

                                    if (!studentFound) {
                                        System.out.println("Student not found or marks unavailable.");
                                        break;
                                    }

                                    double minimum = 0;
                                    boolean jobFound = false;

                                    String jobSql =
                                            "SELECT min_percentage FROM jobs WHERE job_id = ?";

                                    try (PreparedStatement ps = con.prepareStatement(jobSql)) {

                                        ps.setInt(1, jobId);

                                        try (ResultSet rs = ps.executeQuery()) {
                                            if (rs.next()) {
                                                minimum = rs.getDouble("min_percentage");
                                                jobFound = true;
                                            }
                                        }
                                    }

                                    if (!jobFound) {
                                        System.out.println("Job ID not found.");
                                        break;
                                    }

                                    if (average < minimum) {
                                        System.out.println("You are not eligible for this job.");
                                        System.out.printf("Your Average: %.2f%%\n", average);
                                        System.out.println("Required Percentage: " + minimum + "%");
                                        break;
                                    }

                                    String applySql =
                                            "INSERT INTO job_applications (student_id, job_id) "
                                            + "VALUES (?, ?)";

                                    try (PreparedStatement ps = con.prepareStatement(
                                            applySql, Statement.RETURN_GENERATED_KEYS)) {

                                        ps.setInt(1, studentId);
                                        ps.setInt(2, jobId);

                                        ps.executeUpdate();

                                        try (ResultSet rs = ps.getGeneratedKeys()) {
                                            if (rs.next()) {
                                                System.out.println("Application Submitted Successfully!");
                                                System.out.println("Application ID: " + rs.getInt(1));
                                                System.out.println("Status: PENDING");
                                            }
                                        }

                                    } catch (SQLIntegrityConstraintViolationException e) {
                                        System.out.println("You have already applied for this job.");

                                    } catch (SQLException e) {
                                        if ("23000".equals(e.getSQLState())) {
                                            System.out.println("Duplicate application or invalid reference.");
                                        } else {
                                            throw e;
                                        }
                                    }

                                    break;
                                }

                                // VIEW MY APPLICATIONS
                                case 4: {

                                    System.out.print("Enter Student ID: ");

                                    int studentId;

                                    try {
                                        studentId = Integer.parseInt(sc.nextLine());

                                        if (studentId <= 0) {
                                            System.out.println("Student ID must be positive.");
                                            break;
                                        }

                                    } catch (NumberFormatException e) {
                                        System.out.println("Enter a valid Student ID.");
                                        break;
                                    }

                                    String sql =
                                            "SELECT ja.application_id, j.company_name, "
                                            + "j.job_title, ja.application_status, ja.applied_at "
                                            + "FROM job_applications ja "
                                            + "JOIN jobs j ON ja.job_id = j.job_id "
                                            + "WHERE ja.student_id = ? "
                                            + "ORDER BY ja.application_id";

                                    try (PreparedStatement ps = con.prepareStatement(sql)) {

                                        ps.setInt(1, studentId);

                                        try (ResultSet rs = ps.executeQuery()) {

                                            System.out.println("\n========== MY APPLICATIONS ==========");

                                            boolean found = false;

                                            while (rs.next()) {
                                                found = true;

                                                System.out.println("--------------------------------");
                                                System.out.println("Application ID: "
                                                        + rs.getInt("application_id"));
                                                System.out.println("Company: "
                                                        + rs.getString("company_name"));
                                                System.out.println("Job Title: "
                                                        + rs.getString("job_title"));
                                                System.out.println("Status: "
                                                        + rs.getString("application_status"));
                                                System.out.println("Applied At: "
                                                        + rs.getTimestamp("applied_at"));
                                            }

                                            if (!found) {
                                                System.out.println("No applications found for this student.");
                                            }
                                        }
                                    }

                                    break;
                                }

                                case 0:
                                    System.out.println("Returning to Main Menu...");
                                    break;

                                default:
                                    System.out.println("Invalid Student Choice.");
                            }
                        }

                        break;
                    }

                    case 0:
                        System.out.println("Thank you for using Campus Placement Management System!");
                        break;

                    default:
                        System.out.println("Invalid Main Menu Choice.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }

        sc.close();
    }
}
