using System.Text.Json.Serialization;

namespace TodoApi.Models;

public class TaskItem
{
    public int Id { get; set; }
    
    public string Title { get; set; } = string.Empty;
    
    public string Description { get; set; } = string.Empty;
    
    public string Priority { get; set; } = "medium";
    
    public bool Done { get; set; }
    
    public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
}