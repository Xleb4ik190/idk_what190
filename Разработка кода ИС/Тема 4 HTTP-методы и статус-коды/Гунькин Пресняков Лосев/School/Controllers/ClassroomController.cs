using Microsoft.AspNetCore.Mvc;
using School.Models;  
using System.Collections.Generic;
using System.Linq;
using System.Net.Http.Headers;

namespace School.Controllers; 
[ApiController]
[Route("api/[controller]")]
public class ClassroomController : ControllerBase
{
    public static readonly List<Classrooms> _classrooms = new()
    {
        new Classrooms { Id = 1, Name = "10A", Number_of_students = 18 },
        new Classrooms { Id = 2, Name = "10Б", Number_of_students = 20 },
        new Classrooms { Id = 3, Name = "9А", Number_of_students = 24 },
        new Classrooms { Id = 4, Name = "9Б", Number_of_students = 25 },
        new Classrooms { Id = 5, Name = "8А", Number_of_students = 26 },
        new Classrooms { Id = 6, Name = "8Б", Number_of_students = 29 }
    };

    [HttpGet]
    public ActionResult<IEnumerable<Classrooms>> GetAll()
    {
        return Ok(_classrooms);
    }

    [HttpGet("{id}")]
    public ActionResult<Classrooms> GetById(int id)
    {
        var classroom = _classrooms.FirstOrDefault(b => b.Id == id);
        if (classroom == null)
        {
            return NotFound($"Класс с id = {id} не найден");
        }
        return Ok(classroom);
    }

    [HttpGet("byname/{name}")]
    public ActionResult<Classrooms> GetByName(string name)
    {
        var classroom = _classrooms.FirstOrDefault(z => z.Name == name);
        if (classroom == null)
        {
            return NotFound($"Класс с именем '{name}' не найден");
        }
        return Ok(classroom);
    }
    [HttpPost("add")]
    public ActionResult<Classrooms> Create(Classrooms classroom)
    {
     classroom.Id = _classrooms.Max(p=>p.Id) + 1;
     _classrooms.Add(classroom);
     return CreatedAtAction
     (
        nameof(GetById),
        new {id = classroom.Id},
        classroom
        );
     
    }
    [HttpPut("{id}")]
    public IActionResult Update(int id, Classrooms updated)
    {
        var classroom = _classrooms.FirstOrDefault(p=>p.Id == id);
        if (classroom == null) return NotFound();

        classroom.Id = updated.Id;
        classroom.Name = updated.Name;
        classroom.Number_of_students = updated.Number_of_students;

        return NoContent();
    }
}