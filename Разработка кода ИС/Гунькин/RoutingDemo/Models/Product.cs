using System.ComponentModel.DataAnnotations;
using RoutingDemo.Validation;

namespace RoutingDemo.Models;

public class Product
{
    public int Id {get; set;}

    [Required(ErrorMessage ="Название обязательно")]
    [StringLength(100, MinimumLength = 2)]
    public string Name {get; set;} = string.Empty;

    [Required]
    [AllowedCategories]
    public string Category {get; set;} = string.Empty;

    [Range(0.01, 100000, ErrorMessage = "Цена должна быть от 0.01 до 100000")]
    public decimal Price {get; set;}

}