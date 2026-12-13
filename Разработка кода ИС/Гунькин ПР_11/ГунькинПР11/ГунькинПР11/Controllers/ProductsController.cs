using Microsoft.AspNetCore.Mvc;
using ГунькинПР11.Models.Dtos;
using ГунькинПР11.Service;

namespace ГунькинПР11.Controllers
{
    [ApiController]
    [Route("api/[controller]")]
    public class ProductsController : ControllerBase
    {
        private readonly IProductService _productService;
        private readonly ILogger<ProductsController> _logger;

        public ProductsController(IProductService productService, ILogger<ProductsController> logger)
        {
            _productService = productService;
            _logger = logger;
        }
        [HttpPost]
        public async Task<ActionResult<ProductDto>> CreateProductAsync(CreateProductRequest request)
        {
            _logger.LogInformation("Попытка создания продукта: {ProductName}", request.Name);

            if (!ModelState.IsValid)
            {
                var errors = ModelState
                       .Where(ms => ms.Value != null && ms.Value.Errors.Any())
                       .SelectMany(ms => ms.Value!.Errors.Select(e => new ValidationError
                       {
                           Field = ms.Key,
                           Message = e.ErrorMessage
                       }));

                return BadRequest(new ApiBadRequestResponse { Errors = errors});
            }
            var result = await _productService.CreateProductAsync(request);
            if (result.IsSucces)
            {
                return CreatedAtAction(nameof(GetProduct), new { id = result.Data!.Id }, result.Data);

            }
            return BadRequest(result.ErrorMessage);
        }
        [HttpGet("{id}")]
        public async Task<ActionResult<ProductDto>> GetProduct(int id)
        {
            var result = await _productService.GetProductAsync(id);
            if (result.IsSucces)
            {
                return result.Data!;

            }
            return NotFound(result.ErrorMessage);
        }
    }
}
