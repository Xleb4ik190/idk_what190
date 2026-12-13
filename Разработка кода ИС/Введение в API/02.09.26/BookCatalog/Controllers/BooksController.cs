using Microsoft.AspNetCore.Mvc;
using BookCatalog.Models;

namespace BookCatalog.Controllers;

[ApiController]
[Route("api/[controller]")]
public class BooksController : ControllerBase
{
    private static readonly List<Book> _books = new()
    {
        new Book {Id = 1, Title = "Мастер и Маргарита", Author = "М. Булгаков", Year = 1967},
        new Book {Id = 2, Title = "Приступление и наказание", Author = "Ф. Достоевский", Year = 1866},
        new Book {Id = 3, Title = "1984", Author = "Дж. Орэлл", Year = 1949},
    };

    [HttpGet]
    public ActionResult<IEnumerable<Book>> GetAll()
    {
        return Ok(_books);
    }

    [HttpGet("{id}")]
    public ActionResult<Book> GetById(int id)
    {
        var book = _books.FirstOrDefault(b => b.Id == id);

        if (book == null)
        {
            return NotFound($"Книга с id = {id} не найдена");
        }

        return Ok(book);
    }
}