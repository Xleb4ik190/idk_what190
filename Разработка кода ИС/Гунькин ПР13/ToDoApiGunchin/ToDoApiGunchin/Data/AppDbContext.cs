using Microsoft.EntityFrameworkCore;
using ToDoApiGunchin.Models;

namespace ToDoApiGunchin.Data
{
    public class AppDbContext : DbContext
    {
        public AppDbContext(DbContextOptions<AppDbContext> options)
            : base(options)
        {
        }

        public DbSet<ToDoItem> ToDoItems { get; set; }
    }
}