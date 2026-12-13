namespace StudentApi.Models;

public class Student
{
    public int Id { get; set; }
    public string FullName { get; set; } = string.Empty;
    public string Group { get; set; } = string.Empty;
    public string Email { get; set; } = string.Empty;
    
    public List<Grade> Grades { get; set; } = new();
}

public class Grade
{
    public int Id { get; set; } 
    public string Subject { get; set; } = string.Empty;
    public int Value { get; set; } 
    
    public int StudentId { get; set; }
}