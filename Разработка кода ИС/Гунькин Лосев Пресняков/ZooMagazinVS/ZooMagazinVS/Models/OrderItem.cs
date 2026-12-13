using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace ZooMagazinVS.Models
{
    public class OrderItem
    {
        [Key]
        public int Id { get; set; }               

        public int OrderId { get; set; }             
        [ForeignKey(nameof(OrderId))]
                   

        public int ProductId { get; set; }            
        [ForeignKey(nameof(ProductId))]
        public Product? Product { get; set; }

        public string ProductName { get; set; } = string.Empty;
        public decimal Price { get; set; }
        public int Quantity { get; set; }
    }
}