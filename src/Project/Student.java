package Project;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Student {

	private String studentId;
	private String name;
	private String department;
	private int semester;

	// Course codes this student has registered for (filled by the Registration module later)
	private List<String> registeredCourses = new ArrayList<>();

	private static final String FILE_NAME = "studentsmanagement.csv";
	private static final List<Student> students = new ArrayList<>();

	// Create the file and load existing students when the class is first used
	static {
		initializeFile();
		loadStudentsFromCSV();
	}

	// Constructor for a NEW student (validates, adds to list, saves to CSV)
	public Student(String studentId, String name, String department, int semester) {

		validate(studentId, name, department, semester);

		if (findById(studentId) != null) {
			throw new IllegalArgumentException("Student ID already exists!");
		}

		this.studentId = studentId.trim();
		this.name = name.trim();
		this.department = department.trim();
		this.semester = semester;

		students.add(this);
		saveStudentToCSV(this);
	}

	// Private constructor used only when loading from CSV
	private Student(String studentId, String name, String department,
	                int semester, boolean loading) {
		this.studentId = studentId;
		this.name = name;
		this.department = department;
		this.semester = semester;
	}

	// ---------- Validation ----------
	private static void validate(String id, String name, String dept, int sem) {

		if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty()
				|| dept == null || dept.trim().isEmpty()) {
			throw new IllegalArgumentException("Fields cannot be empty!");
		}
		if (id.contains(",") || name.contains(",") || dept.contains(",")) {
			throw new IllegalArgumentException("Commas are not allowed in fields!");
		}
		if (!name.trim().matches("[A-Za-z .]+")) {
			throw new IllegalArgumentException("Name can contain only letters, spaces and dots!");
		}
		if (sem < 1 || sem > 8) {
			throw new IllegalArgumentException("Semester must be between 1 and 8!");
		}
	}

	// ---------- File handling ----------
	private static void initializeFile() {
		File file = new File(FILE_NAME);
		try {
			if (!file.exists() || file.length() == 0) {
				try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
					writer.write("StudentID,Name,Department,Semester");
					writer.newLine();
				}
			}
		} catch (IOException e) {
			System.out.println("Error initializing students file.");
			e.printStackTrace();
		}
	}

	private static void loadStudentsFromCSV() {
		File file = new File(FILE_NAME);

		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

			reader.readLine(); // skip header
			String line;

			while ((line = reader.readLine()) != null) {

				String[] data = line.split(",", -1);
				if (data.length != 4) {
					continue;
				}

				String id = data[0].trim();
				if (findById(id) != null) {
					continue; // skip duplicate IDs
				}

				try {
					int sem = Integer.parseInt(data[3].trim());
					students.add(new Student(id, data[1].trim(), data[2].trim(), sem, true));
				} catch (NumberFormatException e) {
					// skip corrupted row
				}
			}

		} catch (IOException e) {
			System.out.println("Error loading students.");
			e.printStackTrace();
		}
	}

	private static void saveStudentToCSV(Student s) {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {

			writer.write(s.studentId + "," + s.name + "," + s.department + "," + s.semester);
			writer.newLine();
			System.out.println("Student saved successfully!");

		} catch (IOException e) {
			students.remove(s); // keep memory and file consistent
			System.out.println("Error saving student to CSV.");
			e.printStackTrace();
		}
	}

	// ---------- Lookup ----------
	public static Student findById(String id) {
		for (Student s : students) {
			if (s.studentId.equalsIgnoreCase(id.trim())) {
				return s;
			}
		}
		return null;
	}

	public static List<Student> getAllStudents() {
		return students;
	}

	// ---------- Getters ----------
	public String getStudentId() { return studentId; }
	public String getName() { return name; }
	public String getDepartment() { return department; }
	public int getSemester() { return semester; }
	public List<String> getRegisteredCourses() { return registeredCourses; }

	@Override
	public String toString() {
		return studentId + " | " + name + " | " + department + " | Semester " + semester;
	}
}