using LibraryApiG.Models;
using Microsoft.EntityFrameworkCore;

namespace LibraryApiG.Data;

public class LibraryDbContext : DbContext
{
    public LibraryDbContext(DbContextOptions<LibraryDbContext> options) 
    : base(options) { }
    public DbSet<Book> Books=> Set<Book>();
    public DbSet<Loan> Loans => Set<Loan>();
}