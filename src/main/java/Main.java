import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Scanner;

class Main {
  private static final DateTimeFormatter DATE_FORMATTER =
      DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

  public static void main(String[] args) {
    try {
      Service s = new Service();
      Scanner scanner = new Scanner(System.in);

      while (true) {
        System.out.println("\nWybierz opcję:");
        System.out.println("1 - Dodaj nowego studenta");
        System.out.println("2 - Wypisz wszystkich studentów");
        System.out.println("3 - Znajdź studenta po numerze albumu");
        System.out.println("4 - Usuń studenta");
        System.out.println("5 - Zaktualizuj dane studenta");
        System.out.println("6 - Wyświetl posortowaną listę studentów");
        System.out.println("7 - Filtruj studentów");
        System.out.println("8 - Generuj raport");
        System.out.println("0 - Wyjdź");

        int option = readInt(scanner, "Twój wybór: ");

        switch (option) {
          case 1:
            String name = readNonEmptyString(scanner, "Podaj imię:");
            String lastName = readNonEmptyString(scanner, "Podaj nazwisko:");
            int age = readAge(scanner, "Podaj wiek (16-100):");
            int albumNumber = readUniqueAlbumNumber(scanner, s, "Podaj numer albumu:");
            String date = readDate(scanner, "Podaj datę urodzenia (YYYY-MM-DD):");

            if (s.addStudent(new Student(name, lastName, age, albumNumber, date))) {
              System.out.println("Student został dodany.");
            } else {
              System.out.println("Błąd: student o takim numerze albumu już istnieje.");
            }
            break;
          case 2:
            var students = s.getStudents();
            for (Student current : students) {
              System.out.println(current.ToString());
            }
            break;
          case 3:
            int searchAlbum = readInt(scanner, "Podaj numer albumu studenta do wyszukania:");
            Student found = s.findStudentByAlbumNumber(searchAlbum);
            if (found != null) {
              System.out.println("Znaleziono: " + found.ToString());
            } else {
              System.out.println("Nie znaleziono studenta o takim numerze albumu.");
            }
            break;
          case 4:
            int delAlbum = readInt(scanner, "Podaj numer albumu studenta do usunięcia:");
            if (s.deleteStudent(delAlbum)) {
              System.out.println("Student został usunięty.");
            } else {
              System.out.println("Nie znaleziono studenta o takim numerze albumu.");
            }
            break;
          case 5:
            int updAlbum = readInt(scanner, "Podaj numer albumu studenta:");
            if (s.findStudentByAlbumNumber(updAlbum) == null) {
              System.out.println("Nie znaleziono studenta o takim numerze albumu.");
              break;
            }
            int newAge = readAge(scanner, "Podaj nowy wiek (16-100):");
            if (s.updateStudentAge(updAlbum, newAge)) {
              System.out.println("Wiek studenta został zaktualizowany.");
            } else {
              System.out.println("Nie udało się zaktualizować wieku.");
            }
            break;
          case 6:
            System.out.println("\nWybierz kryterium sortowania:");
            System.out.println("1 - Alfabetycznie według imienia i nazwiska");
            System.out.println("2 - Według wieku (rosnąco)");
            System.out.println("3 - Według wieku (malejąco)");
            System.out.println("4 - Według numeru albumu");
            int sortOption = readInt(scanner, "Twój wybór: ");

            ArrayList<Student> sortedStudents = s.getSortedStudents(sortOption);
            if (sortedStudents == null) {
              System.out.println("Nieznane kryterium sortowania.");
            } else if (sortedStudents.isEmpty()) {
              System.out.println("Brak studentów w bazie.");
            } else {
              for (Student current : sortedStudents) {
                System.out.println(current.ToString());
              }
            }
            break;
          case 7:
            int minAge = readAge(scanner, "Podaj minimalny wiek (16-100):");
            int maxAge;
            while (true) {
              maxAge = readAge(scanner, "Podaj maksymalny wiek (16-100):");
              if (maxAge >= minAge) {
                break;
              }
              System.out.println("Błąd: maksymalny wiek nie może być mniejszy od minimalnego.");
            }
            ArrayList<Student> filteredStudents = s.filterStudentsByAge(minAge, maxAge);
            if (filteredStudents.isEmpty()) {
              System.out.println("Brak studentów w podanym przedziale wiekowym.");
            } else {
              System.out.println("Studenci w wieku od " + minAge + " do " + maxAge + " lat:");
              for (Student current : filteredStudents) {
                System.out.println(current.ToString());
              }
            }
            break;
          case 8:
            String report = s.generateReport();
            System.out.println(report);
            System.out.println("Raport został zapisany do pliku report.txt.");
            break;
          case 0:
            System.out.println("Koniec programu.");
            return;
          default:
            System.out.println("Nieznana opcja. Wybierz numer z menu.");
        }
      }
    } catch (IOException e) {
      System.out.println("Błąd pliku: " + e.getMessage());
    }
  }

  private static String readNonEmptyString(Scanner scanner, String prompt) {
    while (true) {
      System.out.println(prompt);
      String input = scanner.nextLine().trim();
      if (input.isEmpty()) {
        System.out.println("Błąd: pole nie może być puste. Spróbuj ponownie.");
      } else if (input.contains(" ")) {
        System.out.println("Błąd: wartość nie może zawierać spacji. Spróbuj ponownie.");
      } else {
        return input;
      }
    }
  }

  private static int readInt(Scanner scanner, String prompt) {
    while (true) {
      System.out.println(prompt);
      String input = scanner.nextLine().trim();
      try {
        return Integer.parseInt(input);
      } catch (NumberFormatException e) {
        System.out.println("Błąd: podaj poprawną liczbę całkowitą.");
      }
    }
  }

  private static int readAge(Scanner scanner, String prompt) {
    while (true) {
      int age = readInt(scanner, prompt);
      if (age >= 16 && age <= 100) {
        return age;
      }
      System.out.println("Błąd: wiek musi być liczbą całkowitą z przedziału od 16 do 100.");
    }
  }

  private static int readUniqueAlbumNumber(Scanner scanner, Service s, String prompt) throws IOException {
    while (true) {
      int albumNumber = readInt(scanner, prompt);
      if (s.findStudentByAlbumNumber(albumNumber) != null) {
        System.out.println("Błąd: student o tym numerze albumu już istnieje. Podaj inny numer.");
      } else {
        return albumNumber;
      }
    }
  }

  private static String readDate(Scanner scanner, String prompt) {
    while (true) {
      System.out.println(prompt);
      String input = scanner.nextLine().trim();
      try {
        LocalDate.parse(input, DATE_FORMATTER);
        return input;
      } catch (DateTimeParseException e) {
        System.out.println("Błąd: podaj poprawną datę w formacie YYYY-MM-DD (np. 2003-04-15).");
      }
    }
  }
}