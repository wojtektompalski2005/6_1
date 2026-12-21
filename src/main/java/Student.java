public class Student {

  private String Name;
  private String LastName;
  private int Age;
  private int albumNumber;
  private String Date;

  public Student(String name, String lastName, int age, int albumNumber, String date) {
    Name = name;
    LastName = lastName;
    Age = age;
    this.albumNumber = albumNumber;
    Date = date;
  }

  public String GetName() { return Name; }
  public String GetLastName() { return LastName; }
  public int GetAge() { return Age; }
  public int GetAlbumNumber() { return albumNumber; }
  public String GetDate() { return Date; }
  public void SetAge(int age) { Age = age; }

  public String ToString() {
    return Name + " " + LastName + " " + Integer.toString(Age) + " " + Integer.toString(albumNumber) + " " + Date;
  }

  public static Student Parse(String str) {
    String[] data = str.split(" ");
    if (data.length != 5) {
      return new Student("Parse", "Error", -1, -1, "");
    }
    return new Student(
      data[0],
      data[1],
      Integer.parseInt(data[2]),
      Integer.parseInt(data[3]),
      data[4]
    );
  }
}