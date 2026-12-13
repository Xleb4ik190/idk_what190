using System.ComponentModel.DataAnnotations;
using ГунькинПР11.Validation;

namespace ГунькинПР11.Models.Dtos
{
    public class CreateProductRequest
    {
        [Required(ErrorMessage = "Название продукта является обязательным.")]
        [StringLength(100, MinimumLength = 3, ErrorMessage ="Название продукта должно содержать от 3 до 100 символов.")]
        [ForbiddenWords("sample", "test", "fake", ErrorMessage ="Название содержит запрещённое слово.")]
        public string Name { get; set; } = string.Empty;

        [Required(ErrorMessage = "Цена является обязательной.")]
        [Range(0.01, 10000, ErrorMessage ="Цена должна быть в диапазоне от 0.01 до 10 000.")]
        public decimal Price { get; set; }

        [StringLength(500, ErrorMessage = "Описание не можеть превышать 500 символов.")]
        public string? Descripton { get; set; } = string.Empty;

        [Required(ErrorMessage = "SKU является обязательным.")]
        [RegularExpression(@"^[A-Z]{2,3}-[0-9]{4}", ErrorMessage ="SKU должен быть в формате 'ABC-1234'.")]
        public string Sku { get; set; } = string.Empty;
    }
}
