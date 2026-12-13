using Microsoft.EntityFrameworkCore;
using StudentApi.Models;

namespace StudentApi.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

    public DbSet<Student> Students => Set<Student>();
    public DbSet<Grade> Grades => Set<Grade>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<Student>().HasData(
            new Student
            {
                Id = 1,
                FullName = "Иванов Иван Иванович",
                Group = "ИС-21",
                Email = "ivanov@example.com"
            }
        );

        modelBuilder.Entity<Grade>().HasData(
            new Grade
            {
                Id = 1,
                Subject = "Математика",
                Value = 5,
                StudentId = 1
            }
        );
    }
}