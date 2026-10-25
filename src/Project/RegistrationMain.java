package Project;

import java.util.List;
import java.util.Scanner;

public class RegistrationMain {

	public static void run(Scanner sc) {

		int choice;

		do {
			System.out.println("\n===== COURSE REGISTRATION =====");
			System.out.println("1. Register a student for a course");
			System.out.println("2. View a student's registrations and total credits");
			System.out.println("3. Mark a course as completed (for prerequisites)");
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
					registerStudent(sc);
					break;
				case 2:
					viewRegistrations(sc);
					break;
				case 3:
					markCompleted(sc);
					break;
				case 0:
					System.out.println("Returning to main menu...");
					break;
				default:
					System.out.println("Invalid choice!");
			}

		} while (choice != 0);
	}

	private static void registerStudent(Scanner sc) {

		System.out.print("Enter student ID: ");
		String id = sc.nextLine().trim();

		System.out.print("Enter course code: ");
		String code = sc.nextLine().trim();

		try {
			Registration.register(id, code);
			System.out.println("Registration successful! Total credits now: "
					+ Registration.getTotalCredits(id) + "/" + Registration.MAX_CREDITS);
		} catch (RegistrationException e) {
			System.out.println(e.getMessage());
		}
	}

	private static void viewRegistrations(Scanner sc) {

		System.out.print("Enter student ID: ");
		String id = sc.nextLine().trim();

		Student s = Student.findById(id);
		if (s == null) {
			System.out.println("Student not found!");
			return;
		}

		printRegistrations(s);
	}

	// Shared with StudentMain
	public static void printRegistrations(Student s) {

		List<CourseCatalogue> courses = Registration.getCoursesOf(s.getStudentId());

		System.out.println("\nCourses registered by " + s.getName() + ":");

		if (courses.isEmpty()) {
			System.out.println("No courses registered yet.");
			return;
		}

		for (CourseCatalogue c : courses) {
			System.out.println(c.getCourseCode() + " | " + c.getName()
					+ " | " + c.getCredit() + " credits");
		}
		System.out.println("Total credits: " + Registration.getTotalCredits(s.getStudentId())
				+ "/" + Registration.MAX_CREDITS);
	}

	private static void markCompleted(Scanner sc) {

		System.out.print("Enter student ID: ");
		String id = sc.nextLine().trim();

		System.out.print("Enter completed course code: ");
		String code = sc.nextLine().trim();

		try {
			Registration.markCompleted(id, code);
			System.out.println("Course marked as completed.");
		} catch (RegistrationException e) {
			System.out.println(e.getMessage());
		}
	}
}