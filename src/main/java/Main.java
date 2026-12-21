import java.io.IOException;
import java.util.Scanner;

class Main {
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
        System.out.println("0 - Wyjdź");

        int option = scanner.nextInt();
        scanner.nextLine();

        switch (option) {
          case 1:
            System.out.println("Podaj imię:");
            String name = scanner.nextLine();
            System.out.println("Podaj nazwisko:");
            String lastName = scanner.nextLine();
            System.out.println("Podaj wiek:");
            int age = scanner.nextInt();
            System.out.println("Podaj numer albumu:");
            int albumNumber = scanner.nextInt();
            scanner.nextLine();
            System.out.println("Podaj datę urodzenia (YYYY-MM-DD):");
            String date = scanner.nextLine();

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
            System.out.println("Podaj numer albumu studenta do wyszukania:");
            int searchAlbum = scanner.nextInt();
            scanner.nextLine();
            Student found = s.findStudentByAlbumNumber(searchAlbum);
            if (found != null) {
              System.out.println("Znaleziono: " + found.ToString());
            } else {
              System.out.println("Nie znaleziono studenta o takim numerze albumu.");
            }
            break;
          case 4:
            System.out.println("Podaj numer albumu studenta do usunięcia:");
            int delAlbum = scanner.nextInt();
            scanner.nextLine();
            if (s.deleteStudent(delAlbum)) {
              System.out.println("Student został usunięty.");
            } else {
              System.out.println("Nie znaleziono studenta o takim numerze albumu.");
            }
            break;
          case 5:
            System.out.println("Podaj numer albumu studenta:");
            int updAlbum = scanner.nextInt();
            System.out.println("Podaj nowy wiek:");
            int newAge = scanner.nextInt();
            scanner.nextLine();

            if (s.updateStudentAge(updAlbum, newAge)) {
              System.out.println("Wiek studenta został zaktualizowany.");
            } else {
              System.out.println("Nie znaleziono studenta o takim numerze albumu.");
            }
            break;
          case 0:
            System.out.println("Koniec programu.");
            return;
          default:
            System.out.println("Nieznana opcja.");
        }
      }
    } catch (IOException e) {
      System.out.println("Błąd pliku: " + e.getMessage());
    }
  }
}