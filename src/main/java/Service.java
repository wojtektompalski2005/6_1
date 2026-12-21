import java.util.Collection;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Service {

  public boolean addStudent(Student student) throws IOException {
    if (findStudentByAlbumNumber(student.GetAlbumNumber()) != null) {
      return false;
    }
    var f = new FileWriter("db.txt", true);
    var b = new BufferedWriter(f);
    b.append(student.ToString());
    b.newLine();
    b.close();
    return true;
  }

  public Collection<Student> getStudents() throws IOException {
    var ret = new ArrayList<Student>();
    var f = new FileReader("db.txt");
    var reader = new BufferedReader(f);
    String line = "";
    while (true) {
      line = reader.readLine();
      if (line == null)
        break;
      if (line.trim().isEmpty())
        continue;
      ret.add(Student.Parse(line));
    }
    reader.close();
    return ret;
  }

  public Student findStudentByAlbumNumber(int albumNumber) throws IOException {
    var students = this.getStudents();
    for (Student current : students) {
      if (current.GetAlbumNumber() == albumNumber) {
        return current;
      }
    }
    return null;
  }

  public boolean deleteStudent(int albumNumber) throws IOException {
    var students = this.getStudents();
    boolean removed = students.removeIf(s -> s.GetAlbumNumber() == albumNumber);

    if (removed) {
      var f = new FileWriter("db.txt", false);
      var b = new BufferedWriter(f);
      for (Student s : students) {
        b.write(s.ToString());
        b.newLine();
      }
      b.close();
    }
    return removed;
  }

  public boolean updateStudentAge(int albumNumber, int newAge) throws IOException {
    var students = this.getStudents();
    boolean updated = false;

    for (Student s : students) {
      if (s.GetAlbumNumber() == albumNumber) {
        s.SetAge(newAge);
        updated = true;
      }
    }

    if (updated) {
      var f = new FileWriter("db.txt", false);
      var b = new BufferedWriter(f);
      for (Student s : students) {
        b.write(s.ToString());
        b.newLine();
      }
      b.close();
    }
    return updated;
  }

  public ArrayList<Student> getSortedStudents(int sortOption) throws IOException {
    ArrayList<Student> students = new ArrayList<>(this.getStudents());
    Comparator<Student> comparator;

    switch (sortOption) {
      case 1:
        comparator = Comparator.comparing(Student::GetName, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(Student::GetLastName, String.CASE_INSENSITIVE_ORDER);
        break;
      case 2:
        comparator = Comparator.comparingInt(Student::GetAge);
        break;
      case 3:
        comparator = Comparator.comparingInt(Student::GetAge).reversed();
        break;
      case 4:
        comparator = Comparator.comparingInt(Student::GetAlbumNumber);
        break;
      default:
        return null;
    }

    students.sort(comparator);
    return students;
  }

  public ArrayList<Student> filterStudentsByAge(int minAge, int maxAge) throws IOException {
    ArrayList<Student> filtered = new ArrayList<>();
    for (Student current : this.getStudents()) {
      int age = current.GetAge();
      if (age >= minAge && age <= maxAge) {
        filtered.add(current);
      }
    }
    return filtered;
  }

  public String generateReport() throws IOException {
    ArrayList<Student> students = new ArrayList<>(this.getStudents());
    StringBuilder report = new StringBuilder();

    report.append("=== RAPORT STUDENTÓW ===\n");

    if (students.isEmpty()) {
      report.append("Baza studentów jest pusta. Brak danych do wygenerowania statystyk.\n");
    } else {
      int total = students.size();
      int sumAge = 0;
      int minAge = students.get(0).GetAge();
      int maxAge = students.get(0).GetAge();
      int under25 = 0;

      for (Student s : students) {
        int age = s.GetAge();
        sumAge += age;
        if (age < minAge) minAge = age;
        if (age > maxAge) maxAge = age;
        if (age < 25) under25++;
      }

      double avgAge = (double) sumAge / total;

      report.append("Liczba wszystkich studentów: ").append(total).append("\n");
      report.append(String.format(Locale.US, "Średni wiek studentów: %.2f\n", avgAge));
      report.append("Liczba studentów w wieku poniżej 25 lat: ").append(under25).append("\n");

      report.append("Najmłodszy student / studenci (wiek ").append(minAge).append("):\n");
      for (Student s : students) {
        if (s.GetAge() == minAge) {
          report.append("  - ").append(s.ToString()).append("\n");
        }
      }

      report.append("Najstarszy student / studenci (wiek ").append(maxAge).append("):\n");
      for (Student s : students) {
        if (s.GetAge() == maxAge) {
          report.append("  - ").append(s.ToString()).append("\n");
        }
      }
    }

    var f = new FileWriter("report.txt", false);
    var b = new BufferedWriter(f);
    b.write(report.toString());
    b.close();

    return report.toString();
  }
}