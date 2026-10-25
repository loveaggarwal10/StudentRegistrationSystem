package Project;

import java.util.List;
import java.util.Scanner;

public class SummaryMain {

	public static void run(Scanner sc) {

		int choice;

		do {
			System.out.println("\n===== STUDENT ACADEMIC SUMMARY =====");
			System.out.println("1. View summary of one student");
			System.out.println("2. View summaries of all students");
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
					viewOne(sc);
					break;
				case 2:
					viewAll();
					break;
				case 0:
					System.out.println("Returning to main menu...");
					break;
				default:
					System.out.println("Invalid choice!");
			}

		} while (choice != 0);
	}

	private static void viewOne(Scanner sc) {

		System.out.print("Enter student ID: ");
		String id = sc.nextLine().trim();

		Student s = Student.findById(id);

		if (s == null) {
			System.out.println("Student not found!");
			return;
		}

		printSummary(s);
	}

	private static void viewAll() {

		List<Student> list = Student.getAllStudents();

		if (list.isEmpty()) {
			System.out.println("No students found.");
			return;
		}

		for (Student s : list) {
			printSummary(s);
		}
	}

	private static void printSummary(Student s) {

		String id = s.getStudentId();

		List<CourseCatalogue> registered = Registration.getCoursesOf(id);
		List<CourseCatalogue> completed = Registration.getCompletedCourses(id);

		int totalCredits = Registration.getTotalCredits(id);
		int remaining = Registration.MAX_CREDITS - totalCredits;

		System.out.println("\n========== ACADEMIC SUMMARY ==========");
		System.out.println("Student ID : " + id);
		System.out.println("Name       : " + s.getName());

		System.out.println("\nRegistered Courses:");
		if (registered.isEmpty()) {
			System.out.println("  None");
		} else {
			for (CourseCatalogue c : registered) {
				System.out.println("  " + c.getCourseCode() + " | " + c.getName()
						+ " | " + c.getCredit() + " credits");
			}
		}

		System.out.println("\nTotal Registered Credits : " + totalCredits);

		System.out.println("\nCompleted Courses:");
		if (completed.isEmpty()) {
			System.out.println("  None");
		} else {
			for (CourseCatalogue c : completed) {
				String requiredFor = requiredFor(c);
				System.out.println("  " + c.getCourseCode() + " | " + c.getName()
						+ (requiredFor.isEmpty() ? "" : "  [prerequisite for " + requiredFor + "]"));
			}
		}

		System.out.println("\nRemaining Credit Allowance : " + remaining
				+ " (limit " + Registration.MAX_CREDITS + ")");
		System.out.println("======================================");
	}

	// Codes of catalogue courses that list the given course as their prerequisite
	private static String requiredFor(CourseCatalogue done) {

		StringBuilder sb = new StringBuilder();

		for (CourseCatalogue c : CourseCatalogue.getCourseCatalogue()) {
			if (c.getPrerequisite().equalsIgnoreCase(done.getCourseCode())) {
				if (sb.length() > 0) {
					sb.append(", ");
				}
				sb.append(c.getCourseCode());
			}
		}
		return sb.toString();
	}
}