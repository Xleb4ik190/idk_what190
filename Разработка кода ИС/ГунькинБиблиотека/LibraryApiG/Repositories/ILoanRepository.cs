using LibraryApiG.Models;

namespace LibraryApiG.Repositories;

public interface ILoanRepository
{
    Task<Loan> AddAsync(Loan loan); 
}