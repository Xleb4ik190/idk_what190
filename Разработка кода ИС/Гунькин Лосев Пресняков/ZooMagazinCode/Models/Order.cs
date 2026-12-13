using System.ComponentModel.DataAnnotations;

namespace ZooMagazinCode.Models
{
    public class Order
    {
        public int Id { get; set; }

        [Required]
        public string CustomerName { get; set; } = string.Empty;

        [Required]
        public string Phone { get; set; } = string.Empty;

        public List<OrderItem> Items { get; set; } = new();

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;

        public decimal Total => Items.Sum(i => i.Price * i.Quantity);
    }
}