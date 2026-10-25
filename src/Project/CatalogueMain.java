package Project;

import java.io.*;
import java.util.Scanner;

public class CatalogueMain {

	 public static void run(Scanner sc) {


		int choice;
		String input;
		do {
			System.out.println("\n===== COURSE CATALOGUE =====");
			System.out.println("1. Add a new course");
			System.out.println("2. Display all courses");
			System.out.println("3. View CSV file in terminal");
			System.out.println("0. Exit");
			System.out.print("Enter your choice: ");

//			while (!sc.hasNextInt()) {
//				System.out.print("Enter a valid number: ");
//				sc.next();
//			}

			input = sc.nextLine();
			choice=Integer.parseInt(input.trim());


			switch (choice) {

				case 1:
					System.out.print("Enter course code: ");
					String code = sc.nextLine().trim();

					System.out.print("Enter course name: ");
					String name = sc.nextLine().trim();

					System.out.print("Enter course credits: ");
					String creditText = sc.nextLine().trim();

					System.out.print("Enter prerequisite course code (or NONE): ");
					String prereq = sc.nextLine().trim();

					System.out.print("Enter seat capacity: ");
					String seatText = sc.nextLine().trim();

					if (code.isEmpty() || name.isEmpty() || creditText.isEmpty() || seatText.isEmpty()) {
						System.out.println("Fields cannot be empty!");
						break;
					}

					try {
						int credit = Integer.parseInt(creditText);
						int seats = Integer.parseInt(seatText);
						new CourseCatalogue(code, name, credit, prereq, seats);
					} catch (NumberFormatException e) {
						System.out.println("Credits and seat capacity must be numbers!");
					} catch (IllegalArgumentException | IllegalStateException e) {
						System.out.println(e.getMessage());
					}
					break;

				case 2:
					System.out.println("\n===== AVAILABLE COURSES =====");

					for (CourseCatalogue course :
							CourseCatalogue.getCourseCatalogue()) {
						System.out.println(course);
					}
					break;

				case 3:
					viewCSVFile();
					break;

				case 0:
					System.out.println("Exiting program...");
					break;


				default:
					System.out.println("Invalid choice!");
			}

		} while (choice != 0);

	}

	// Display CSV file contents directly in the terminal
	private static void viewCSVFile() {

		File file = new File("AvailableCourse.csv");

		if (!file.exists()) {
			System.out.println("CSV file does not exist!");
			return;
		}

		System.out.println("\n===== CSV FILE CONTENTS =====");

		try (BufferedReader reader =
				     new BufferedReader(new FileReader(file))) {

			String line;

			while ((line = reader.readLine()) != null) {
				System.out.println(line);
			}

		} catch (IOException e) {
			System.out.println("Error reading CSV file.");
			e.printStackTrace();
		}
	}

}
