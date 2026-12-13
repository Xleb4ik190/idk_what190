using Microsoft.AspNetCore.Mvc;
using School.Models;  
using System.Collections.Generic;
using System.Linq;

namespace School.Controllers;  

[ApiController]
[Route("api/[controller]")]
public class StudentsController : ControllerBase
{
    public static readonly List<Student> _students = new()  
    {
        new Student { Id = 1, First_Name = "Иван", Second_Name = "Петров", Patronymic = "Сергеевич", Classroom = "10А", Age = 16 },
        new Student { Id = 2, First_Name = "Анна", Second_Name = "Смирнова", Patronymic = "Алексеевна", Classroom = "10Б", Age = 16 },
        new Student { Id = 3, First_Name = "Максим", Second_Name = "Кузнецов", Patronymic = "Дмитриевич", Classroom = "9Б", Age = 15 },
        new Student { Id = 4, First_Name = "Максим", Second_Name = "Иванов", Patronymic = "Алексеевич", Classroom = "8А", Age = 14 },
        new Student { Id = 5, First_Name = "Алина", Second_Name = "Петрова", Patronymic = "Дмитриевна", Classroom = "8Б", Age = 15 },
        new Student { Id = 6, First_Name = "Екатерина", Second_Name = "Смирнова", Patronymic = "Андреевна", Classroom = "9А", Age = 15 },
        new Student { Id = 7, First_Name = "Артём", Second_Name = "Кузнецов", Patronymic = "Сергеевич", Classroom = "9Б", Age = 16 },
        new Student { Id = 8, First_Name = "Никита", Second_Name = "Васильев", Patronymic = "Михайлович", Classroom = "9А", Age = 16 },
        new Student { Id = 9, First_Name = "Дмитрий", Second_Name = "Морозов", Patronymic = "Алексеевич", Classroom = "10Б", Age = 17 },
        new Student { Id = 10, First_Name = "Ольга", Second_Name = "Новикова", Patronymic = "Егоровна", Classroom = "10А", Age = 16 }
    };

    [HttpGet]
    public ActionResult<IEnumerable<Student>> GetAll()
    {
        return Ok(_students);
    }

    [HttpGet("{id}")]  
    public ActionResult<Student> GetById(int id)
    {
        var student = _students.FirstOrDefault(b => b.Id == id);
        if (student == null)
        {
            return NotFound($"Студент с id = {id} не найден");
        }
        return Ok(student);
    }

    [HttpGet("byname/{name}")]  
    public ActionResult<Student> GetByName(string name)
    {
        var student = _students.FirstOrDefault(z => z.First_Name == name);
        if (student == null)
        {
            return NotFound($"Студент с именем '{name}' не найден");
        }
        return Ok(student);
    }

    [HttpGet("byclassroom/{classroom}")]  
    public ActionResult<IEnumerable<Student>> GetByClassroom(string classroom)  
    {
        var students = _students.Where(z => z.Classroom == classroom).ToList();  
        if (students.Count == 0)
        {
            return NotFound($"Студенты в классе '{classroom}' не найдены");
        }
        return Ok(students);
    }

    [HttpGet("byage/{age}")]  
    public ActionResult<IEnumerable<Student>> GetByAge(int age)  
    {
        var students = _students.Where(b => b.Age == age).ToList();  
        if (students.Count == 0)
        {
            return NotFound($"Студенты с возрастом {age} не найдены");
        }
        return Ok(students);
    }
}