using Microsoft.AspNetCore.Mvc;
using School.Models;  
using System.Collections.Generic;
using System.Linq;

namespace School.Controllers; 

[ApiController]
[Route("api/[controller]")]
public class TeacherController : ControllerBase
{
    public static readonly List<Teachers> _teachers = new()  
    {
        new Teachers { Id = 1, First_Name = "Иван", Second_Name = "Петров", Patronymic = "Сергеевич", Classroom = "10А", Age = 16, Object = "Математика", Salary = 50000 },
        new Teachers { Id = 2, First_Name = "Анна", Second_Name = "Смирнова", Patronymic = "Алексеевна", Classroom = "10Б", Age = 16, Object = "Русский язык", Salary = 45000 },
        new Teachers { Id = 3, First_Name = "Максим", Second_Name = "Кузнецов", Patronymic = "Дмитриевич", Classroom = "9Б", Age = 15, Object = "Физика", Salary = 55000 },
        new Teachers { Id = 4, First_Name = "Екатерина", Second_Name = "Иванова", Patronymic = "Алексеевна", Classroom = "8А", Age = 14, Object = "Химия", Salary = 48000 },
        new Teachers { Id = 5, First_Name = "Алина", Second_Name = "Петрова", Patronymic = "Дмитриевна", Classroom = "8Б", Age = 15, Object = "Литература", Salary = 42000 },
        new Teachers { Id = 6, First_Name = "Сергей", Second_Name = "Морозов", Patronymic = "Андреевич", Classroom = "9А", Age = 15, Object = "История", Salary = 52000 },
        new Teachers { Id = 7, First_Name = "Ольга", Second_Name = "Новикова", Patronymic = "Егоровна", Classroom = "9Б", Age = 16, Object = "Биология", Salary = 47000 }
    };

    [HttpGet]
    public ActionResult<IEnumerable<Teachers>> GetAll()
    {
        return Ok(_teachers);
    }

    [HttpGet("{id}")]
    public ActionResult<Teachers> GetById(int id)
    {
        var teacher = _teachers.FirstOrDefault(b => b.Id == id);
        if (teacher == null)
        {
            return NotFound($"Учитель с id = {id} не найден");
        }
        return Ok(teacher);
    }

    [HttpGet("byname/{name}")]
    public ActionResult<Teachers> GetByName(string name)
    {
        var teacher = _teachers.FirstOrDefault(z => z.First_Name == name);
        if (teacher == null)
        {
            return NotFound($"Учитель с именем '{name}' не найден");
        }
        return Ok(teacher);
    }

    [HttpGet("byclassroom/{classroom}")]
    public ActionResult<IEnumerable<Teachers>> GetByClassroom(string classroom)
    {
        var teachers = _teachers.Where(z => z.Classroom == classroom).ToList();
        if (teachers.Count == 0)
        {
            return NotFound($"Учителя в классе '{classroom}' не найдены");
        }
        return Ok(teachers);
    }

    [HttpGet("byobject/{object}")]
    public ActionResult<IEnumerable<Teachers>> GetByObject(string objectName) 
    {
        var teachers = _teachers.Where(z => z.Object == objectName).ToList();
        if (teachers.Count == 0)
        {
            return NotFound($"Учителя по предмету '{objectName}' не найдены");
        }
        return Ok(teachers);
    }

    [HttpGet("bysalary/{minSalary}")]
    public ActionResult<IEnumerable<Teachers>> GetBySalary(int minSalary)
    {
        var teachers = _teachers.Where(z => z.Salary >= minSalary).ToList();
        if (teachers.Count == 0)
        {
            return NotFound($"Учителя с зарплатой >= {minSalary} не найдены");
        }
        return Ok(teachers);
    }
}