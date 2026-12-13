using Microsoft.EntityFrameworkCore;
using ГунькинПР11.Data;
using ГунькинПР11.Models;
using ГунькинПР11.Models.Dtos;

namespace ГунькинПР11.Service
{
    public class ServiceResult<T>
    {
        public bool IsSucces {  get; }
        public T? Data { get; }
        public string ErrorMessage { get; }

        private ServiceResult(T data)
        {
            IsSucces = true;
            Data = data;    
        }
        private ServiceResult(string error)
        {
            IsSucces = false;
            ErrorMessage = error;
        }
        public static ServiceResult<T> Succes(T data) => new(data);
        public static ServiceResult<T> Failure(string error) => new(error);
    }
    public interface IProductService
    {
        Task<ServiceResult<ProductDto>> CreateProductAsync(CreateProductRequest request);
        Task<ServiceResult<ProductDto>> GetProductAsync(int id);
    }
    public class ProductService : IProductService
    {
        private readonly AppDbContext _context;
        private readonly ILogger<ProductService> _logger;
        public ProductService(AppDbContext context, ILogger<ProductService> logger)
        {
            _context = context;
            _logger = logger;
        }
        public async Task<ServiceResult<ProductDto>> CreateProductAsync(CreateProductRequest request)
        {
            try
            {
                var product = new Product
                {
                    Name = request.Name,
                    Price = request.Price,
                    Descripton = request.Descripton,
                    Sku = request.Sku.ToUpper(),
                    CreatedAt = DateTime.UtcNow,
                };
                _context.Product.Add(product);
                await _context.SaveChangesAsync();

                _logger.LogInformation("Продукт создан с ID; {ProductId}", product.Id);

                var productDto = MapToDto(product);
                return ServiceResult<ProductDto>.Succes(productDto);
            }
            catch (DbUpdateException ex)
            {
                _logger.LogError(ex, "Ошибка БД при создании продукта");
                return ServiceResult<ProductDto>.Failure("Ошибка при сохранении продукта");
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Неожиданная ошибка при создании продукта");
                return ServiceResult<ProductDto>.Failure("Произошла непредвиденная ошибка");
            }
        }
        public async Task<ServiceResult<ProductDto>> GetProductAsync(int id)
        {
            var product = await _context.Product.FindAsync(id);
            if (product == null)
                return ServiceResult<ProductDto>.Failure("Продукт не найден");

            return ServiceResult<ProductDto>.Succes(MapToDto(product));
        }
        private ProductDto MapToDto(Product product) => new()
        {
            Id = product.Id,
            Name = product.Name,
            Price = product.Price,
            Descripton = product.Descripton,
            Sku = product.Sku,
            CreatedAt = product.CreatedAt
        };
    }
}
