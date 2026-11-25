using System.ComponentModel.DataAnnotations;

namespace RoutingDemo.Validation;

public class AllowedCategoriesAttribute : ValidationAttribute
{

    private static readonly string[] AllowedValues = 
    {
        "Электроника",
        "Продукты",
        "Одежда",
        "Книги"
    };

    protected override ValidationResult? IsValid(object? value, ValidationContext validationContext)
    {
        if (value is string category && AllowedValues.Contains(category))
        {
            return ValidationResult.Success;
        }

        return new ValidationResult(
            $"Категория должна быть одной из: {string.Join(", ", AllowedValues)}"
        );
    }
}