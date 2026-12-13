using LibraryApiG.Models;

namespace LibraryApiG.Services;

public interface IBookService
{
    Task<Loan> BorrowBookAsync(int bookId, string borrowerName);
    
}
public class BorrowResult
{
    public bool Succes {get; set;}
    public string? ErrorMessage {get; set;}
    public Loan? Loan {get; set;}
}

