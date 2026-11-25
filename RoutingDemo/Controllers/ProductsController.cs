using System.Reflection.Metadata.Ecma335;
using Microsoft.AspNetCore.Http.HttpResults;
using Microsoft.AspNetCore.Mvc;
using RoutingDemo.Models;

namespace RoutingDemo.Controllers;

[ApiController]
[Route("api/[controller]")]
public class ProductsController : ControllerBase
{
    private static readonly List<Product> _products = new()
    {
        new Product {Id = 1, Name = "Клавиатура", Category = "Электроника", Price = 1999},
        new Product {Id = 2, Name = "Яблоко", Category = "Продукты", Price = 89},
        new Product {Id = 3, Name = "Мышь", Category = "Электроника", Price = 799}
    };

    [HttpGet]
    public ActionResult<IEnumerable<Product>> GetAll(
        [FromHeader (Name = "X-Client-Version")]
        string? clientVersion)
    {
        return Ok(_products);
    }
    

    [HttpGet("{productId:int}")]
    public ActionResult<Product> GetById([FromRoute(Name="productId")]int id)
    {
        var product = _products.FirstOrDefault(p=>p.Id == id);
        if (product == null) return NotFound();
        return Ok(product);
    }
    [HttpGet("search")]
    public ActionResult<IEnumerable<Product>> Search(
        [FromQuery] string? category,
        [FromQuery] decimal? minPrice)
    {
        var result = _products.AsEnumerable();

        if (category != null)
        result = result.Where(p=> p.Category == category);
        if (minPrice != null)
        result = result.Where(p=> p.Price == minPrice);
        return Ok(result);
    }

    [HttpGet("filter")]
    public ActionResult<IEnumerable<Product>> Filter(
        [FromQuery] ProductFilter filter)
    {
        var result = _products.AsEnumerable();

        if (filter.Category != null)
        result = result.Where(p=> p.Category == filter.Category);
        if (filter.MinPrice != null)
        result = result.Where(p=> p.Price >= filter.MinPrice);
        if (filter.MaxPrice != null)
        result = result.Where(p=> p.Price <= filter.MaxPrice);
        return Ok(result);
    }

    [HttpPost("create")]
    public ActionResult<Product> Create([FromBody]Product product)
    {   
        if (_products.Any(p=> p.Name == product.Name))
        {
            ModelState.AddModelError(
                nameof(product.Name),
                "Товар с таким именем уже существует.");
            return ValidationProblem(ModelState);
        }

        product.Id = _products.Max(p => p.Id) + 1;
        _products.Add(product);
        return CreatedAtAction(nameof(GetById),
            new { productId = product.Id}, product);
    }

    [HttpPut("put")]
    public IActionResult Update(int id, Product updated)
    {
        var product = _products.FirstOrDefault(p => p.Id == id);
        if (product == null) return NotFound();

        product.Name = updated.Name;
        product.Category = updated.Category;
        product.Price = updated.Price;

        return NoContent();
    }
    [HttpDelete("delete")]
    public IActionResult Delete(int id)
    {
        var product = _products.FirstOrDefault(p => p.Id == id);
        if (product == null) return NotFound();

        _products.Remove(product);

        return NoContent();
    }
}