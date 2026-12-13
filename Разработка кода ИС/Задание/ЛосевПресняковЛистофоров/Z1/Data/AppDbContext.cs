using Microsoft.EntityFrameworkCore;
using TodoApi.Models;

namespace TodoApi.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

    public DbSet<TaskItem> Tasks => Set<TaskItem>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<TaskItem>().HasData(
            new TaskItem
            {
                Id = 1,
                Title = "Подготовить отчёт",
                Description = "Собрать данные за квартал",
                Priority = "high",
                Done = false,
                CreatedAt = DateTime.Parse("2024-05-01T10:00:00Z").ToUniversalTime()
            }
        );
    }
}