package Project;

import java.io.*;
import java.util.*;

public class Registration {

	public static final int MAX_CREDITS = 20;

	private static final String REG_FILE = "registrations.csv";
	private static final String COMPLETED_FILE = "completedcourses.csv";

	private final String studentId;
	private final String courseCode;

	private static final List<Registration> registrations = new ArrayList<>();

	// studentId (upper case) -> set of completed course codes (upper case)
	private static final Map<String, Set<String>> completed = new HashMap<>();

	static {
		initializeFile(REG_FILE);
		initializeFile(COMPLETED_FILE);
		loadRegistrations();
		loadCompleted();
	}

	private Registration(String studentId, String courseCode) {
		this.studentId = studentId;
		this.courseCode = courseCode;
	}

	// ================= REGISTER (all six checks) =================
	public static void register(String studentId, String courseCode)
			throws RegistrationException {

		// 1. Student validity
		Student student = Student.findById(studentId);
		if (student == null) {
			throw new RegistrationException(
					"Registration rejected: student '" + studentId + "' does not exist.");
		}

		// 2. Course validity
		CourseCatalogue course = CourseCatalogue.findByCode(courseCode);
		if (course == null) {
			throw new RegistrationException(
					"Registration rejected: course '" + courseCode + "' does not exist.");
		}

		String sid = student.getStudentId();
		String code = course.getCourseCode();

		// 3. Duplicate registration
		if (isRegistered(sid, code)) {
			throw new RegistrationException(
					"Registration rejected: " + student.getName()
							+ " is already registered for " + code + ".");
		}

		// 4. Prerequisite completion
		String prereq = course.getPrerequisite();
		if (!prereq.equalsIgnoreCase("NONE") && !hasCompleted(sid, prereq)) {
			throw new RegistrationException(
					"Registration rejected: prerequisite " + prereq
							+ " has not been completed (required for " + code + ").");
		}

		// 5. Credit limit
		int currentCredits = getTotalCredits(sid);
		if (currentCredits + course.getCredit() > MAX_CREDITS) {
			throw new RegistrationException(
					"Registration rejected: credit limit exceeded. Current credits = "
							+ currentCredits + ", course credits = " + course.getCredit()
							+ ", maximum allowed = " + MAX_CREDITS + ".");
		}

		// 6. Course capacity
		int taken = countRegistered(code);
		if (taken >= course.getSeatCapacity()) {
			throw new RegistrationException(
					"Registration rejected: " + code + " is full ("
							+ taken + "/" + course.getSeatCapacity() + " seats taken).");
		}

		// All checks passed
		Registration r = new Registration(sid, code);
		registrations.add(r);

		try {
			appendLine(REG_FILE, sid + "," + code);
		} catch (IOException e) {
			registrations.remove(r); // keep memory and file consistent
			throw new RegistrationException("Could not save registration to file.");
		}
	}

	// ================= COMPLETED COURSES =================
	// Temporary way to record completed courses until the grades module exists.
	public static void markCompleted(String studentId, String courseCode)
			throws RegistrationException {

		Student student = Student.findById(studentId);
		if (student == null) {
			throw new RegistrationException("Student '" + studentId + "' does not exist.");
		}

		CourseCatalogue course = CourseCatalogue.findByCode(courseCode);
		if (course == null) {
			throw new RegistrationException("Course '" + courseCode + "' does not exist.");
		}

		if (hasCompleted(student.getStudentId(), course.getCourseCode())) {
			throw new RegistrationException("Course already marked as completed.");
		}

		addCompleted(student.getStudentId(), course.getCourseCode());

		try {
			appendLine(COMPLETED_FILE, student.getStudentId() + "," + course.getCourseCode());
		} catch (IOException e) {
			completed.get(student.getStudentId().toUpperCase())
					.remove(course.getCourseCode().toUpperCase());
			throw new RegistrationException("Could not save completed course to file.");
		}
	}

	// ================= QUERIES =================
	public static List<CourseCatalogue> getCompletedCourses(String studentId) {
		List<CourseCatalogue> result = new ArrayList<>();
		Set<String> set = completed.get(studentId.toUpperCase());

		if (set != null) {
			for (String code : set) {
				CourseCatalogue c = CourseCatalogue.findByCode(code);
				if (c != null) {
					result.add(c);
				}
			}
		}
		return result;
	}
	public static boolean isRegistered(String studentId, String courseCode) {
		for (Registration r : registrations) {
			if (r.studentId.equalsIgnoreCase(studentId)
					&& r.courseCode.equalsIgnoreCase(courseCode)) {
				return true;
			}
		}
		return false;
	}

	public static boolean hasCompleted(String studentId, String courseCode) {
		Set<String> set = completed.get(studentId.toUpperCase());
		return set != null && set.contains(courseCode.toUpperCase());
	}

	public static int countRegistered(String courseCode) {
		int count = 0;
		for (Registration r : registrations) {
			if (r.courseCode.equalsIgnoreCase(courseCode)) {
				count++;
			}
		}
		return count;
	}

	public static List<CourseCatalogue> getCoursesOf(String studentId) {
		List<CourseCatalogue> result = new ArrayList<>();
		for (Registration r : registrations) {
			if (r.studentId.equalsIgnoreCase(studentId)) {
				CourseCatalogue c = CourseCatalogue.findByCode(r.courseCode);
				if (c != null) {
					result.add(c);
				}
			}
		}
		return result;
	}

	public static int getTotalCredits(String studentId) {
		int total = 0;
		for (CourseCatalogue c : getCoursesOf(studentId)) {
			total += c.getCredit();
		}
		return total;
	}

	// ================= FILE HANDLING =================
	private static void initializeFile(String fileName) {
		File file = new File(fileName);
		try {
			if (!file.exists() || file.length() == 0) {
				try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
					writer.write("StudentID,CourseCode");
					writer.newLine();
				}
			}
		} catch (IOException e) {
			System.out.println("Error initializing " + fileName);
			e.printStackTrace();
		}
	}

	private static void appendLine(String fileName, String line) throws IOException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
			writer.write(line);
			writer.newLine();
		}
	}

	private static void loadRegistrations() {
		try (BufferedReader reader = new BufferedReader(new FileReader(REG_FILE))) {

			reader.readLine(); // skip header
			String line;

			while ((line = reader.readLine()) != null) {
				String[] data = line.split(",", -1);
				if (data.length != 2) {
					continue;
				}

				Student s = Student.findById(data[0]);
				CourseCatalogue c = CourseCatalogue.findByCode(data[1]);

				if (s == null || c == null) {
					continue; // student or course no longer exists
				}
				if (isRegistered(s.getStudentId(), c.getCourseCode())) {
					continue;
				}
				registrations.add(new Registration(s.getStudentId(), c.getCourseCode()));
			}

		} catch (IOException e) {
			System.out.println("Error loading registrations.");
			e.printStackTrace();
		}
	}

	private static void loadCompleted() {
		try (BufferedReader reader = new BufferedReader(new FileReader(COMPLETED_FILE))) {

			reader.readLine(); // skip header
			String line;

			while ((line = reader.readLine()) != null) {
				String[] data = line.split(",", -1);
				if (data.length != 2) {
					continue;
				}
				addCompleted(data[0].trim(), data[1].trim());
			}

		} catch (IOException e) {
			System.out.println("Error loading completed courses.");
			e.printStackTrace();
		}
	}

	private static void addCompleted(String studentId, String courseCode) {
		completed.computeIfAbsent(studentId.toUpperCase(), k -> new TreeSet<>())
				.add(courseCode.toUpperCase());
	}
}