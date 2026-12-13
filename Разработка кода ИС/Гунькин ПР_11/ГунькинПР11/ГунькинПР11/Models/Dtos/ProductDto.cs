namespace ГунькинПР11.Models.Dtos
{
    public class ProductDto
    {
        public int Id { get; set; }
        public string Name { get; set; } = string.Empty;
        public decimal Price { get; set; }
        public string? Descripton { get; set; } = string.Empty;
        public string Sku { get; set; } = string.Empty;
        public DateTime CreatedAt { get; set; } 
    
    }
}
