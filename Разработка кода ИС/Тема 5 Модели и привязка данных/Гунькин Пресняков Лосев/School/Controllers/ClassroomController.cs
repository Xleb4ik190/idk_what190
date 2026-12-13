using Microsoft.AspNetCore.Mvc;
using School.Models;
using System.Collections.Generic;
using System.Linq;
using System.Reflection.Metadata.Ecma335;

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


    public class ClassroomFilter
    {
    public string? Name { get; set; }
    public int? Max_Number_of_students { get; set; }
    public int? Min_Number_of_students { get; set; }
    }
    [HttpGet]
    public ActionResult<IEnumerable<Classrooms>> GetAll(
    [FromHeader(Name = "X-Client-Version")]
    string? clientVersion
    )
    {
        return Ok(_classrooms);
    }
    [HttpGet("{classroomId:int}")]
    public ActionResult<Classrooms> GetById(
        [FromRoute(Name = "classroomId")] int id)
    {
        var classroom = _classrooms.FirstOrDefault(b => b.Id == id);
        if (classroom == null) return NotFound();
        return Ok(classroom);
    }
    [HttpGet("search")]
    public ActionResult<IEnumerable<Classrooms>> Search
    (
        [FromQuery] string? name,
        [FromQuery] int? number_of_students)
    {
        var result = _classrooms.AsEnumerable();

        if (!string.IsNullOrEmpty(name))
            result = result.Where(p => p.Name.Contains(name, System.StringComparison.OrdinalIgnoreCase));

        if (number_of_students.HasValue)
            result = result.Where(p => p.Number_of_students == number_of_students.Value);

        return Ok(result);
    }
    [HttpGet("filter")]
    public ActionResult<IEnumerable<Classrooms>> Filter(
    [FromQuery] ClassroomFilter filter)
    {
    var result = _classrooms.AsEnumerable();

    if (filter.Name != null)
        result = result.Where(p => p.Name == filter.Name);
    if (filter.Max_Number_of_students != null)
        result = result.Where(p => p.Number_of_students == filter.Max_Number_of_students);
    if (filter.Min_Number_of_students != null)
        result = result.Where(p => p.Number_of_students == filter.Min_Number_of_students);
    return Ok(result);
    }


    [HttpPost]
    public ActionResult<Classrooms> Create(Classrooms classroom)
    {
        classroom.Id =  _classrooms.Max(p => p.Id) + 1 ;
        _classrooms.Add(classroom);

        return CreatedAtAction(
            nameof(GetById),
            new { classroomId = classroom.Id },
            classroom
        );
    }

    [HttpPut("{id:int}")]
    public IActionResult Update(int id, Classrooms updated)
    {
        var classroom = _classrooms.FirstOrDefault(p => p.Id == id);
        if (classroom == null) return NotFound();

        classroom.Name = updated.Name;
        classroom.Number_of_students = updated.Number_of_students;

        return NoContent();
    }

    [HttpDelete("{id:int}")]
    public IActionResult Delete(int id)
    {
        var classroom = _classrooms.FirstOrDefault(p => p.Id == id);

        if (classroom == null)
            return NotFound();

        _classrooms.Remove(classroom);
        return NoContent();
    }
}