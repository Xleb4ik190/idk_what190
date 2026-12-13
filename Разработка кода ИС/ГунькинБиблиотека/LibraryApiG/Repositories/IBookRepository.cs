using LibraryApiG.Models;

namespace LibraryApiG.Repositories;

public interface IBookRepository
{
    Task<List<Book>> GetAllAsync();     
    Task<Book?> GetByIdAsync(int id);     
    Task<Book> AddAsync(Book book); 
    Task UpdateAsync(Book book);
}