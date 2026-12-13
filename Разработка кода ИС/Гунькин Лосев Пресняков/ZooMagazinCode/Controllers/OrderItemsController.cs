using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using ZooMagazinCode.Data;
using ZooMagazinCode.Models;

namespace ZooMagazinCode.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class OrderItemsController : ControllerBase
    {
        private readonly AppDbContext _context;

        public OrderItemsController(AppDbContext context) => _context = context;

        [HttpGet]
        public async Task<ActionResult<IEnumerable<OrderItem>>> GetAll()
        {
            var items = await _context.OrderItems.ToListAsync();
            return Ok(items);
        }

        [HttpGet("{id}")]
        public async Task<ActionResult<OrderItem>> GetById(int id)
        {
            var item = await _context.OrderItems.FindAsync(id);
            if (item == null) return NotFound(new { message = "Позиция заказа не найдена" });
            return Ok(item);
        }

        [HttpGet("by-order/{orderId}")]
        public async Task<ActionResult<IEnumerable<OrderItem>>> GetByOrder(int orderId)
        {
            var orderExists = await _context.Orders.AnyAsync(o => o.Id == orderId);
            if (!orderExists) return NotFound(new { message = $"Заказ с ID {orderId} не найден" });

            var items = await _context.OrderItems
                .Where(i => i.OrderId == orderId)
                .ToListAsync();

            return Ok(items);
        }
    }
}