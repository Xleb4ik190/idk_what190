using System.ComponentModel.DataAnnotations;

namespace ГунькинПР11.Validation
{
    public class ForbiddenWordsAttribute : ValidationAttribute
    {
        private readonly string[] _words;
        public ForbiddenWordsAttribute(params string[] words)
        {
            _words = words;
        }
        protected override ValidationResult? IsValid(object? value, ValidationContext validationContext)
        {
            if (value is string stringValue)
            {
                if (_words.Any(word => stringValue.Contains(word, StringComparison.OrdinalIgnoreCase))) 
                {
                    return new ValidationResult(ErrorMessage ?? $"Название содержит запрещённое слово.");
                }
            }
            return ValidationResult.Success;
        }
    }
}
