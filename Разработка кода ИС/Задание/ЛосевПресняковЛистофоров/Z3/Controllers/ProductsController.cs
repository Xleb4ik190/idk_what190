using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using ProductApi.Data;
using ProductApi.Dtos;
using ProductApi.Models;

namespace ProductApi.Controllers;

[ApiController]
[Route("api/[controller]")]
public class ProductsController : ControllerBase
{
    private readonly AppDbContext _context;

    public ProductsController(AppDbContext context)
    {
        _context = context;
    }

    [HttpGet]
    public async Task<IActionResult> GetProducts([FromQuery] int page = 1, [FromQuery] int pageSize = 10)
    {
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;

        var totalItems = await _context.Products.CountAsync();
        var totalPages = (int)Math.Ceiling(totalItems / (double)pageSize);

        var products = await _context.Products
            .OrderBy(p => p.Id)
            .Skip((page - 1) * pageSize)
            .Take(pageSize)
            .ToListAsync();

        return Ok(new
        {
            Data = products,
            Meta = new { Page = page, PageSize = pageSize, TotalItems = totalItems, TotalPages = totalPages }
        });
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetProduct(int id)
    {
        var product = await _context.Products.FindAsync(id);

        if (product == null) return NotFound(new { error = "Товар не найден" });
        return Ok(product);
    }

    [HttpPost]
    public async Task<IActionResult> CreateProduct([FromBody] ProductCreateDto dto)
    {
        if (string.IsNullOrWhiteSpace(dto.Name))
            return BadRequest(new { error = "Название товара обязательно" });
            
        if (string.IsNullOrWhiteSpace(dto.Sku))
            return BadRequest(new { error = "Артикул (SKU) обязателен" });

        if (dto.Price < 0)
            return BadRequest(new { error = "Цена не может быть отрицательной" });

        var existingSku = await _context.Products.AnyAsync(p => p.Sku == dto.Sku);
        if (existingSku)
            return BadRequest(new { error = "Товар с таким артикулом уже существует" });

        var product = new Product
        {
            Name = dto.Name.Trim(),
            Sku = dto.Sku.Trim(),
            Price = dto.Price,
            Quantity = dto.Quantity,
            Category = dto.Category?.Trim() ?? string.Empty
        };

        _context.Products.Add(product);
        await _context.SaveChangesAsync();

        return CreatedAtAction(nameof(GetProduct), new { id = product.Id }, product);
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> UpdateProduct(int id, [FromBody] ProductCreateDto dto)
    {
        var product = await _context.Products.FindAsync(id);
        if (product == null) return NotFound(new { error = "Товар не найден" });

        if (string.IsNullOrWhiteSpace(dto.Name) || string.IsNullOrWhiteSpace(dto.Sku))
            return BadRequest(new { error = "Название и артикул обязательны" });

        if (dto.Price < 0)
            return BadRequest(new { error = "Цена не может быть отрицательной" });

        product.Name = dto.Name.Trim();
        product.Sku = dto.Sku.Trim();
        product.Price = dto.Price;
        product.Category = dto.Category?.Trim() ?? string.Empty;

        await _context.SaveChangesAsync();
        return Ok(product);
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> DeleteProduct(int id)
    {
        var product = await _context.Products.FindAsync(id);
        if (product == null) return NotFound(new { error = "Товар не найден" });

        _context.Products.Remove(product);
        await _context.SaveChangesAsync();

        return Ok(new { message = "Товар удален", product });
    }

    [HttpPatch("{id}/stock")]
    public async Task<IActionResult> UpdateStock(int id, [FromBody] ProductStockUpdateDto dto)
    {
        var product = await _context.Products.FindAsync(id);
        if (product == null) return NotFound(new { error = "Товар не найден" });

        if (dto.Quantity < 0)
            return BadRequest(new { error = "Остаток не может быть отрицательным" });

        product.Quantity = dto.Quantity;
        await _context.SaveChangesAsync();

        return Ok(new { message = "Остаток обновлен", product });
    }
}