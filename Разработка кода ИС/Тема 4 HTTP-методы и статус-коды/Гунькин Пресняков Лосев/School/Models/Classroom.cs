using System.ComponentModel.DataAnnotations;

namespace  School.Models;
public class Classrooms
{
    public int Id {get; set;}
    [Required]
    public string Name {get; set;}
    public int Number_of_students {get; set;}
}