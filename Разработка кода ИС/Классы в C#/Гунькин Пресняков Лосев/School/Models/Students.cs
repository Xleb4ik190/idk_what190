namespace  School.Models;
public class Student
{
    public int Id {get; set;}
    public string First_Name {get; set;} = string.Empty;
    public string Second_Name {get; set;} = string.Empty;
    public string Patronymic {get; set;} = string.Empty;
    public int Age {get; set;}
    public string Classroom {get; set;} = string.Empty;
}