using Microsoft.EntityFrameworkCore;
using BookingApi.Models;

namespace BookingApi.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

    public DbSet<Room> Rooms => Set<Room>();
    public DbSet<Booking> Bookings => Set<Booking>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.Entity<Room>().HasData(
            new Room { Id = 1, Name = "Переговорная А", Capacity = 4 },
            new Room { Id = 2, Name = "Переговорная Б", Capacity = 8 },
            new Room { Id = 3, Name = "Конференц-зал", Capacity = 20 }
        );

        modelBuilder.Entity<Booking>().HasData(
            new Booking
            {
                Id = 1,
                RoomId = 3,
                Employee = "Петрова Анна",
                StartTime = DateTime.Parse("2024-06-10T14:00:00Z").ToUniversalTime(),
                EndTime = DateTime.Parse("2024-06-10T15:00:00Z").ToUniversalTime(),
                Status = "confirmed"
            }
        );
    }
}       