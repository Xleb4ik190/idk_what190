using LibraryApiG.Models;
using LibraryApiG.Repositories;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Authorization;

namespace LibraryApiG.Controllers;

[ApiController]
[Route("api/[controller]")]
public class BooksController : ControllerBase
{
    private readonly IBookRepository _repository;

    public BooksController(IBookRepository repository)
    {
        _repository = repository;
    }

    [HttpGet]
    public async Task<ActionResult<List<Book>>> GetAll()
    {
        return Ok(await _repository.GetAllAsync());
    }

    [HttpGet("{id:int}")]
    public async Task<ActionResult<Book>> GetById(int id)
    {
        var book = await _repository.GetByIdAsync(id);
        return book == null ? NotFound() : Ok(book);
    }
    [Authorize]
    [HttpPost]
    public async Task<ActionResult<Book>> Create([FromBody] Book book)
    {
        var created = await _repository.AddAsync(book);
        return CreatedAtAction(nameof(GetById), new { id = created.Id }, created);
    }
}