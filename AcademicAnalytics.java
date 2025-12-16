import java.io.*;
import java.util.*;
import java.util.stream.*;

// ---------- INHERITANCE ----------
class Person {
    int id;
    String name;
}

class Student extends Person {
    Map<String, SubjectMarks> subjectMarks = new HashMap<>();
    int totalObtained = 0;
    int totalMax = 0;
    boolean overallPass = true;
    double average;
}

// ---------- SUBJECT MARKS ----------
class SubjectMarks {
    int theory;
    int practical;
    int total;
    String grade;
    boolean pass;
}

// ---------- INTERFACE ----------
interface AnalyticsService {
    void calculate(Student s);
}

// ---------- ABSTRACT CLASS ----------
abstract class CsvReader {
    abstract void read(String file) throws Exception;
}

// ---------- CUSTOM EXCEPTIONS ----------
class InvalidMarkException extends Exception {
    InvalidMarkException(String msg) {
        super(msg);
    }
}

class FileFormatException extends Exception {
    FileFormatException(String msg) {
        super(msg);
    }
}

// ---------- MAIN CLASS ----------
public class AcademicAnalytics implements AnalyticsService {

    static List<Student> students = new ArrayList<>();
    static Map<String, Integer> maxMarks = new HashMap<>();
    static int passMarks;
    static Map<Integer, String> gradeRules = new TreeMap<>(Collections.reverseOrder());

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        // ---------- SUBJECT CONFIG ----------
        String[] subjects = {"Java", "Web", "Maths", "English", "DTI"};

        System.out.println("ENTER TOTAL MARKS FOR EACH SUBJECT");
        for (String sub : subjects) {
            System.out.print(sub + " total marks: ");
            maxMarks.put(sub, sc.nextInt());
        }

        System.out.print("\nEnter minimum pass marks: ");
        passMarks = sc.nextInt();

        // ---------- GRADE RULES ----------
        System.out.print("\nEnter number of grade rules: ");
        int n = sc.nextInt();

        for (int i = 0; i < n; i++) {
            System.out.print("Minimum percentage: ");
            int p = sc.nextInt();
            System.out.print("Grade: ");
            String g = sc.next();
            gradeRules.put(p, g);
        }

        // ---------- READ STUDENTS ----------
        BufferedReader br = new BufferedReader(new FileReader("students.csv"));
        br.readLine();
        String line;

        while ((line = br.readLine()) != null) {
            String[] d = line.split(",");
            Student s = new Student();
            s.id = Integer.parseInt(d[0]);
            s.name = d[1];
            students.add(s);
        }
        br.close();

        // ---------- READ MARKS ----------
        br = new BufferedReader(new FileReader("marks.csv"));
        br.readLine();

        while ((line = br.readLine()) != null) {
            String[] d = line.split(",");
            int id = Integer.parseInt(d[0]);
            String subject = d[1];
            int theory = Integer.parseInt(d[2]);
            int practical = Integer.parseInt(d[3]);

            Student s = students.stream()
                    .filter(st -> st.id == id)
                    .findFirst()
                    .orElseThrow(() -> new FileFormatException("Invalid student ID"));

            SubjectMarks sm = new SubjectMarks();
            sm.theory = theory;
            sm.practical = practical;
            sm.total = theory + practical;

            s.subjectMarks.put(subject, sm);
        }
        br.close();

        // ---------- ANALYTICS ----------
        AcademicAnalytics service = new AcademicAnalytics();
        for (Student s : students) {
            service.calculate(s);
        }

        // ---------- RANKING ----------
        students.sort((a, b) -> b.totalObtained - a.totalObtained);

        // ---------- OUTPUT ----------
        int rank = 1;
        for (Student s : students) {
            System.out.println("\nRank: " + rank++);
            System.out.println("ID: " + s.id + "  Name: " + s.name);

            System.out.println("Subject | Th | Pr | Total | Grade | Result");
            System.out.println("------------------------------------------");

            for (Map.Entry<String, SubjectMarks> e : s.subjectMarks.entrySet()) {
                SubjectMarks sm = e.getValue();
                System.out.printf("%-7s | %2d | %2d | %3d | %5s | %s\n",
                        e.getKey(),
                        sm.theory,
                        sm.practical,
                        sm.total,
                        sm.grade,
                        sm.pass ? "PASS" : "FAIL");
            }

            System.out.println("Total: " + s.totalObtained + "/" + s.totalMax);
            System.out.println("Average: " + String.format("%.2f", s.average * 100) + "%");
            System.out.println("Overall Result: " + (s.overallPass ? "PASS" : "FAIL"));
        }

        // ---------- STREAMS (GRADE COUNT) ----------
        Map<String, Long> gradeCount =
                students.stream()
                        .flatMap(s -> s.subjectMarks.values().stream())
                        .collect(Collectors.groupingBy(sm -> sm.grade, Collectors.counting()));

        System.out.println("\nGrade Distribution: " + gradeCount);
    }

    // ---------- ANALYTICS LOGIC ----------
    public void calculate(Student s) {

        for (Map.Entry<String, SubjectMarks> e : s.subjectMarks.entrySet()) {
            SubjectMarks sm = e.getValue();

            s.totalObtained += sm.total;
            s.totalMax += maxMarks.get(e.getKey());

            sm.pass = sm.total >= passMarks;
            if (!sm.pass) s.overallPass = false;

            int percent = (sm.total * 100) / maxMarks.get(e.getKey());
            sm.grade = "D";

            for (Map.Entry<Integer, String> gr : gradeRules.entrySet()) {
                if (percent >= gr.getKey()) {
                    sm.grade = gr.getValue();
                    break;
                }
            }
        }

        s.average = (double) s.totalObtained / s.totalMax;
    }
}