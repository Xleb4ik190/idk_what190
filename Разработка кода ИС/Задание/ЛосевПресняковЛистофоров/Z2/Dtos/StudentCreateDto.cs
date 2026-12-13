    namespace StudentApi.Dtos;

public class StudentCreateDto
{
    public string FullName { get; set; } = string.Empty;
    public string Group { get; set; } = string.Empty;
    public string Email { get; set; } = string.Empty;
    public List<GradeDto> Grades { get; set; } = new();
}

public class GradeDto
{
    public string Subject { get; set; } = string.Empty;
    public int Value { get; set; }
}