using LibraryApiG.Exceptions;
using Microsoft.AspNetCore.Diagnostics;
using Microsoft.AspNetCore.Mvc;

namespace LibraryApiG.Middleware;

public class GlobalExceptionHandler : IExceptionHandler
{
    private readonly ILogger<GlobalExceptionHandler> _logger;
    public GlobalExceptionHandler(ILogger<GlobalExceptionHandler> logger)
    => _logger = logger;

    public async ValueTask<bool> TryHandleAsync(
    HttpContext httpContext, Exception exception, CancellationToken ct)
    {
        var statusCode = exception is AppException appEx
            ? appEx.StatusCode
            :StatusCodes.Status500InternalServerError;

        if (exception is AppException)
        {
            _logger.LogWarning(
                "Обработано ожидаемое исключение {ExceptionType}: {Message}",
                exception.GetType().Name, exception.Message
            );
        }
        else 
        {
            _logger.LogWarning(exception,
                "Необработанное исключение {ExceptionType}",
                exception.GetType().Name);
        }
         
        
        httpContext.Response.StatusCode = statusCode;

        await httpContext.Response.WriteAsJsonAsync(new ProblemDetails
        {
            Status = statusCode,
            Title = statusCode == 500
                ? "Внутренняя ошибка сервера"
                : exception.Message,
        }, ct);
        return true;
    }
}