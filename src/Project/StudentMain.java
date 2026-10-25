package Project;

import java.util.List;
import java.util.Scanner;

public class StudentMain {

	public static void run(Scanner sc) {

		int choice;

		do {
			System.out.println("\n===== STUDENT MANAGEMENT =====");
			System.out.println("1. Add a new student");
			System.out.println("2. Display all students");
			System.out.println("3. Search student by ID");
			System.out.println("4. Display courses registered by a student");
			System.out.println("0. Back to main menu");
			System.out.print("Enter your choice: ");

			try {
				choice = Integer.parseInt(sc.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Enter a valid number!");
				choice = -1;
				continue;
			}

			switch (choice) {

				case 1:
					addStudent(sc);
					break;

				case 2:
					displayAll();
					break;

				case 3:
					searchStudent(sc);
					break;

				case 4:
					displayRegisteredCourses(sc);
					break;

				case 0:
					System.out.println("Returning to main menu...");
					break;

				default:
					System.out.println("Invalid choice!");
			}

		} while (choice != 0);
	}

	private static void addStudent(Scanner sc) {

		System.out.print("Enter student ID: ");
		String id = sc.nextLine().trim();

		System.out.print("Enter name: ");
		String name = sc.nextLine().trim();

		System.out.print("Enter department: ");
		String dept = sc.nextLine().trim();

		System.out.print("Enter semester (1-8): ");
		int sem;
		try {
			sem = Integer.parseInt(sc.nextLine().trim());
		} catch (NumberFormatException e) {
			System.out.println("Semester must be a number!");
			return;
		}

		try {
			new Student(id, name, dept, sem);
		} catch (IllegalArgumentException e) {
			System.out.println(e.getMessage());
		}
	}

	private static void displayAll() {

		List<Student> list = Student.getAllStudents();

		if (list.isEmpty()) {
			System.out.println("No students found.");
			return;
		}

		System.out.println("\n===== ALL STUDENTS =====");
		for (Student s : list) {
			System.out.println(s);
		}
	}

	private static void searchStudent(Scanner sc) {

		System.out.print("Enter student ID to search: ");
		String id = sc.nextLine().trim();

		Student s = Student.findById(id);

		if (s == null) {
			System.out.println("Student not found!");
		} else {
			System.out.println("\nStudent found:");
			System.out.println(s);
		}
	}

	private static void displayRegisteredCourses(Scanner sc) {

		System.out.print("Enter student ID: ");
		String id = sc.nextLine().trim();

		Student s = Student.findById(id);

		if (s == null) {
			System.out.println("Student not found!");
			return;
		}

		RegistrationMain.printRegistrations(s);
	}
}