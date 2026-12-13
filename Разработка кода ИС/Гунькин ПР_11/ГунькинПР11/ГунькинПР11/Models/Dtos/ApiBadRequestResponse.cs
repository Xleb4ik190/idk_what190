namespace ГунькинПР11.Models.Dtos
{   
    public class ValidationError
    {
        public string Field { get; set; } = string.Empty;
        public string Message { get; set; } = string.Empty;
    }
    public class ApiBadRequestResponse
    {
        public string Type { get; set; } = "ValidationError";
        public string MEssage { get; set; } = "";
        public IEnumerable<ValidationError> Errors { get; set; } = new List<ValidationError>(); 
    }
}
