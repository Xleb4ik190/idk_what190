using System;
using person.Models;

class Program
{
    static void Main()
    {
        Person pers1 = new Person()
        {
            FirstName = "Глеб",
            LastName = "Гунькин"
        };
        Person pers2 = new Person()
        {
            FirstName = "Бутон",
            LastName = "Мальнев"
        };
        System.Console.WriteLine("Объединение");
        System.Console.WriteLine(pers1.GetFullName());
        System.Console.WriteLine(pers2.GetFullName());
    }
}