using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using StudentApi.Data;
using StudentApi.Dtos;
using StudentApi.Models;

namespace StudentApi.Controllers;

[ApiController]
[Route("api/[controller]")]
public class StudentsController : ControllerBase
{
    private readonly AppDbContext _context;

    public StudentsController(AppDbContext context)
    {
        _context = context;
    }

    [HttpGet]
    public async Task<IActionResult> GetStudents([FromQuery] int page = 1, [FromQuery] int pageSize = 10)
    {
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;

        var totalItems = await _context.Students.CountAsync();
        var totalPages = (int)Math.Ceiling(totalItems / (double)pageSize);

        var students = await _context.Students
            .Include(s => s.Grades)
            .OrderBy(s => s.Id)
            .Skip((page - 1) * pageSize)
            .Take(pageSize)
            .ToListAsync();

        return Ok(new
        {
            Data = students,
            Meta = new { Page = page, PageSize = pageSize, TotalItems = totalItems, TotalPages = totalPages }
        });
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> GetStudent(int id)
    {
        var student = await _context.Students
            .Include(s => s.Grades)
            .FirstOrDefaultAsync(s => s.Id == id);

        if (student == null) return NotFound(new { error = "Студент не найден" });
        return Ok(student);
    }

    [HttpPost]
    public async Task<IActionResult> CreateStudent([FromBody] StudentCreateDto dto)
    {
        if (string.IsNullOrWhiteSpace(dto.FullName))
            return BadRequest(new { error = "ФИО обязательно для заполнения" });

        var student = new Student
        {
            FullName = dto.FullName.Trim(),
            Group = dto.Group?.Trim() ?? string.Empty,
            Email = dto.Email?.Trim() ?? string.Empty,
            Grades = dto.Grades.Select(g => new Grade
            {
                Subject = g.Subject,
                Value = g.Value
            }).ToList()
        };

        _context.Students.Add(student);
        await _context.SaveChangesAsync();

        return CreatedAtAction(nameof(GetStudent), new { id = student.Id }, student);
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> UpdateStudent(int id, [FromBody] StudentCreateDto dto)
    {
        var student = await _context.Students.FindAsync(id);
        if (student == null) return NotFound(new { error = "Студент не найден" });

        if (string.IsNullOrWhiteSpace(dto.FullName))
            return BadRequest(new { error = "ФИО обязательно для заполнения" });

        student.FullName = dto.FullName.Trim();
        student.Group = dto.Group?.Trim() ?? string.Empty;
        student.Email = dto.Email?.Trim() ?? string.Empty;

        await _context.SaveChangesAsync();
        return Ok(student);
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> DeleteStudent(int id)
    {
        var student = await _context.Students.FindAsync(id);
        if (student == null) return NotFound(new { error = "Студент не найден" });

        _context.Students.Remove(student);
        await _context.SaveChangesAsync();

        return Ok(new { message = "Студент удален", student });
    }

    [HttpPost("{id}/grades")]
    public async Task<IActionResult> AddGrade(int id, [FromBody] GradeDto dto)
    {
        var student = await _context.Students.FindAsync(id);
        if (student == null) return NotFound(new { error = "Студент не найден" });

        if (string.IsNullOrWhiteSpace(dto.Subject))
            return BadRequest(new { error = "Название предмета обязательно" });
        
        if (dto.Value < 1 || dto.Value > 5)
            return BadRequest(new { error = "Оценка должна быть от 1 до 5" });

        var grade = new Grade
        {
            Subject = dto.Subject.Trim(),
            Value = dto.Value,
            StudentId = id
        };

        _context.Grades.Add(grade);
        await _context.SaveChangesAsync();

        return Ok(new { message = "Оценка добавлена", grade });
    }
}