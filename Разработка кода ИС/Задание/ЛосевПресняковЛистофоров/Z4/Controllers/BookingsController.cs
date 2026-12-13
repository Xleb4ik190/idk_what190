using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using BookingApi.Data;
using BookingApi.Dtos;
using BookingApi.Models;

namespace BookingApi.Controllers;

[ApiController]
public class BookingsController : ControllerBase
{
    private readonly AppDbContext _context;

    public BookingsController(AppDbContext context)
    {
        _context = context;
    }

    [HttpGet("api/rooms")]
    public async Task<IActionResult> GetRooms()
    {
        var rooms = await _context.Rooms.ToListAsync();
        return Ok(rooms);
    }

    [HttpGet("api/bookings")]
    public async Task<IActionResult> GetBookings([FromQuery] int page = 1, [FromQuery] int pageSize = 10)
    {
        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;

        var totalItems = await _context.Bookings.CountAsync();
        var totalPages = (int)Math.Ceiling(totalItems / (double)pageSize);

        var bookings = await _context.Bookings
            .OrderBy(b => b.StartTime)
            .Skip((page - 1) * pageSize)
            .Take(pageSize)
            .ToListAsync();

        return Ok(new
        {
            Data = bookings,
            Meta = new { Page = page, PageSize = pageSize, TotalItems = totalItems, TotalPages = totalPages }
        });
    }

    [HttpPost("api/bookings")]
    public async Task<IActionResult> CreateBooking([FromBody] BookingCreateDto dto)
    {
        if (dto.EndTime <= dto.StartTime)
            return BadRequest(new { error = "Время окончания должно быть позже времени начала" });

        var roomExists = await _context.Rooms.AnyAsync(r => r.Id == dto.RoomId);
        if (!roomExists)
            return BadRequest(new { error = "Указанная комната не существует" });

        var hasOverlap = await _context.Bookings.AnyAsync(b => 
            b.RoomId == dto.RoomId &&
            b.Status != "cancelled" &&
            dto.StartTime < b.EndTime && 
            dto.EndTime > b.StartTime);

        if (hasOverlap)
            return BadRequest(new { error = "Время пересекается с другим бронированием этой комнаты" });

        var booking = new Booking
        {
            RoomId = dto.RoomId,
            Employee = dto.Employee.Trim(),
            StartTime = dto.StartTime.ToUniversalTime(),
            EndTime = dto.EndTime.ToUniversalTime(),
            Status = dto.Status
        };

        _context.Bookings.Add(booking);
        await _context.SaveChangesAsync();

        return Created($"/api/bookings/{booking.Id}", booking);
    }

    [HttpPut("api/bookings/{id}")]
    public async Task<IActionResult> UpdateBooking(int id, [FromBody] BookingCreateDto dto)
    {
        var booking = await _context.Bookings.FindAsync(id);
        if (booking == null) return NotFound(new { error = "Бронирование не найдено" });

        if (dto.EndTime <= dto.StartTime)
            return BadRequest(new { error = "Время окончания должно быть позже времени начала" });

        var roomExists = await _context.Rooms.AnyAsync(r => r.Id == dto.RoomId);
        if (!roomExists)
            return BadRequest(new { error = "Указанная комната не существует" });

        var hasOverlap = await _context.Bookings.AnyAsync(b => 
            b.Id != id &&
            b.RoomId == dto.RoomId &&
            b.Status != "cancelled" &&
            dto.StartTime < b.EndTime && 
            dto.EndTime > b.StartTime);

        if (hasOverlap)
            return BadRequest(new { error = "Время пересекается с другим бронированием этой комнаты" });

        booking.RoomId = dto.RoomId;
        booking.Employee = dto.Employee.Trim();
        booking.StartTime = dto.StartTime.ToUniversalTime();
        booking.EndTime = dto.EndTime.ToUniversalTime();
        booking.Status = dto.Status;

        await _context.SaveChangesAsync();
        return Ok(booking);
    }

    [HttpDelete("api/bookings/{id}")]
    public async Task<IActionResult> CancelBooking(int id)
    {
        var booking = await _context.Bookings.FindAsync(id);
        if (booking == null) return NotFound(new { error = "Бронирование не найдено" });

        booking.Status = "cancelled";
        await _context.SaveChangesAsync();

        return Ok(new { message = "Бронирование отменено", booking });
    }
}