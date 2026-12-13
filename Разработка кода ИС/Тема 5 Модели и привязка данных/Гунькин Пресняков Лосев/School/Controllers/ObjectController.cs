using Microsoft.AspNetCore.Mvc;
using School.Models;  
using System.Collections.Generic;
using System.Linq;

namespace School.Controllers;  

[ApiController]
[Route("api/[controller]")]
public class ObjectController : ControllerBase
{
  
    public static readonly List<Objects> _objects = new()
    {
        new Objects { Id = 1, Name = "Математика", Description = "Точная наука о числах, структурах, пространстве и изменениях. Развивает логическое и абстрактное мышление." },
        new Objects { Id = 2, Name = "Русский язык", Description = "Изучение системы родного языка: грамматики, орфографии, пунктуации и стилистики. Основа грамотной устной и письменной речи." },
        new Objects { Id = 3, Name = "Литература", Description = "Чтение и анализ художественных произведений. Развивает образное мышление, эмоциональный интеллект и расширяет кругозор." },
        new Objects { Id = 4, Name = "Английский язык", Description = "Изучение международного языка общения: лексики, грамматики, произношения и навыков диалога. Открывает доступ к мировой культуре и информации." },
        new Objects { Id = 5, Name = "Физика", Description = "Наука о фундаментальных законах природы: движении, энергии, электричестве и свете. Объясняет устройство мира через эксперименты и формулы." },
        new Objects { Id = 6, Name = "Химия", Description = "Изучение веществ, их состава, строения и превращений. Помогает понять процессы, происходящие вокруг нас, и лежит в основе многих технологий." },
        new Objects { Id = 7, Name = "Физкультура", Description = "Дисциплина, направленная на укрепление здоровья, развитие физических качеств и формирование культуры здорового образа жизни через двигательную активность и спорт." },
        new Objects { Id = 8, Name = "Труд", Description = "Практические занятия по основам ручного труда, работе с материалами и инструментами. Развивает усидчивость, мелкую моторику и прикладные навыки." },
        new Objects { Id = 9, Name = "Информатика", Description = "Наука о методах обработки, хранения и передачи информации с помощью компьютеров. Формирует алгоритмическое мышление и цифровую грамотность." }
    };

    [HttpGet]
    public ActionResult<IEnumerable<Objects>> GetAll()
    {
        return Ok(_objects);
    }

    [HttpGet("{id}")]
    public ActionResult<Objects> GetById(int id)
    {
        var objects = _objects.FirstOrDefault(b => b.Id == id);
        if (objects == null)
        {
            return NotFound($"Предмет с id = {id} не найден");
        }
        return Ok(objects);
    }

    [HttpGet("byname/{name}")] 
    public ActionResult<Objects> GetByName(string name)
    {
        var objects = _objects.FirstOrDefault(z => z.Name == name);
        if (objects == null)
        {
            return NotFound($"Предмет с именем '{name}' не найден");
        }
        return Ok(objects);
    }
}