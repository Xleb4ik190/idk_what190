namespace BookingApi.Dtos;

public class BookingCreateDto
{
    public int RoomId { get; set; }
    public string Employee { get; set; } = string.Empty;
    public DateTime StartTime { get; set; }
    public DateTime EndTime { get; set; }
    public string Status { get; set; } = "confirmed";
}