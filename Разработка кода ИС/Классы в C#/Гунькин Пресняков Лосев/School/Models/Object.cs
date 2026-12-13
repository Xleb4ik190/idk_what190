using System.ComponentModel.DataAnnotations;

namespace  School.Models;
public class Objects
{
    public int Id {get; set;}
    [Required]
    public string Name {get; set;} = string.Empty;
    public string Description {get; set;} = string.Empty;
}