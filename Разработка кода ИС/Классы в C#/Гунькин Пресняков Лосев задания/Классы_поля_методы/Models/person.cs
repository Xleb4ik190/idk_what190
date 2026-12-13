using System;
using System.Runtime.InteropServices;

namespace person.Models
{
    public class Person
    {        
        public string FirstName = string.Empty;
        public string LastName = string.Empty;

        public string GetFullName()
        {
            return $"{LastName} {FirstName}";
        }
        
    }
}