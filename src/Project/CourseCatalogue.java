package Project;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CourseCatalogue {

	private String courseCode;
	private String name;
	private int credit;
	private String prerequisite;   // "NONE" if the course has no prerequisite
	private int seatCapacity;

	public static final int maxCapacity = 6;      // max courses in the catalogue
	private static final int DEFAULT_SEATS = 30;  // used for old 3-column CSV rows
	private static final String FILE_NAME = "AvailableCourse.csv";

	public static List<CourseCatalogue> catalogue = new ArrayList<>();

	static {
		initializeFile();
		loadCoursesFromCSV();
	}

	// Constructor for creating a new course
	public CourseCatalogue(String courseCode, String name, int credit,
	                       String prerequisite, int seatCapacity) {

		if (catalogue.size() >= maxCapacity) {
			throw new IllegalStateException("Course catalogue is full!");
		}
		if (courseCode.contains(",") || name.contains(",") || prerequisite.contains(",")) {
			throw new IllegalArgumentException("Commas are not allowed in fields!");
		}
		if (findByCode(courseCode) != null) {
			throw new IllegalArgumentException("Course code already exists!");
		}
		if (credit <= 0) {
			throw new IllegalArgumentException("Credits must be greater than 0!");
		}
		if (seatCapacity <= 0) {
			throw new IllegalArgumentException("Seat capacity must be greater than 0!");
		}

		// Prerequisite: blank or NONE means no prerequisite, otherwise it must exist
		if (prerequisite.isEmpty() || prerequisite.equalsIgnoreCase("NONE")) {
			this.prerequisite = "NONE";
		} else {
			CourseCatalogue pre = findByCode(prerequisite);
			if (pre == null) {
				throw new IllegalArgumentException(
						"Prerequisite course '" + prerequisite + "' does not exist. Add it first.");
			}
			this.prerequisite = pre.courseCode;
		}

		this.courseCode = courseCode;
		this.name = name;
		this.credit = credit;
		this.seatCapacity = seatCapacity;

		catalogue.add(this);
		saveCourseToCSV(this);
	}

	// Private constructor used when loading from CSV (no validation, no saving)
	private CourseCatalogue(String courseCode, String name, int credit,
	                        String prerequisite, int seatCapacity, boolean loading) {
		this.courseCode = courseCode;
		this.name = name;
		this.credit = credit;
		this.prerequisite = prerequisite;
		this.seatCapacity = seatCapacity;
	}

	private static void initializeFile() {
		File file = new File(FILE_NAME);
		try {
			if (!file.exists() || file.length() == 0) {
				try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
					writer.write("CourseCode,Name,Credit,Prerequisite,Capacity");
					writer.newLine();
				}
				System.out.println("CSV file initialized.");
			}
		} catch (IOException e) {
			System.out.println("Error initializing CSV file.");
			e.printStackTrace();
		}
	}

	private static void loadCoursesFromCSV() {
		File file = new File(FILE_NAME);

		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

			reader.readLine(); // skip header
			String line;

			while ((line = reader.readLine()) != null) {

				String[] data = line.split(",", -1);

				// 5 columns = new format, 3 columns = old format from before this module
				if (data.length != 3 && data.length != 5) {
					continue;
				}

				String code = data[0].trim();
				String courseName = data[1].trim();
				int courseCredit = 0;
				String prereq = "NONE";
				int seats = DEFAULT_SEATS;

				try {
					courseCredit = Integer.parseInt(data[2].trim());
					if (data.length == 5) {
						prereq = data[3].trim();
						seats = Integer.parseInt(data[4].trim());
					}
				} catch (NumberFormatException e) {
					continue; // skip corrupted row
				}

				if (findByCode(code) != null) {
					continue;
				}
				if (catalogue.size() >= maxCapacity) {
					System.out.println("Maximum capacity reached. Remaining courses not loaded.");
					break;
				}

				catalogue.add(new CourseCatalogue(code, courseName, courseCredit, prereq, seats, true));
			}

		} catch (IOException e) {
			System.out.println("Error loading courses.");
			e.printStackTrace();
		}
	}

	private static void saveCourseToCSV(CourseCatalogue course) {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {

			writer.write(course.courseCode + "," + course.name + "," + course.credit + ","
					+ course.prerequisite + "," + course.seatCapacity);
			writer.newLine();
			System.out.println("Course saved successfully!");

		} catch (IOException e) {
			catalogue.remove(course);
			System.out.println("Error saving course to CSV.");
			e.printStackTrace();
		}
	}

	// Find a course by its code (case-insensitive), or null if not found
	public static CourseCatalogue findByCode(String code) {
		if (code == null) {
			return null;
		}
		for (CourseCatalogue course : catalogue) {
			if (course.courseCode.equalsIgnoreCase(code.trim())) {
				return course;
			}
		}
		return null;
	}

	public static List<CourseCatalogue> getCourseCatalogue() { return catalogue; }

	public String getCourseCode() { return courseCode; }
	public String getName() { return name; }
	public int getCredit() { return credit; }
	public String getPrerequisite() { return prerequisite; }
	public int getSeatCapacity() { return seatCapacity; }

	@Override
	public String toString() {
		return courseCode + " | " + name + " | " + credit + " credits | Prereq: "
				+ prerequisite + " | Seats: " + seatCapacity;
	}
}