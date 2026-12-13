using System.Net;

public class Circle
{
    private int radius;
    public int Radius
    {
        get { return radius; }
        set
        {
            if (value <= 0)
            {
               System.Console.WriteLine($"{value} меньше 0 ");
               radius = value;
            }
        }
    }

    public double Area => Math.PI * Radius * Radius;  
}

internal class Program
{
    static void Main()
    {
        Circle ord = new Circle();
        System.Console.WriteLine($"Статус заказа: {ord.Status}");
        System.Console.WriteLine($"Вызов метода");
        ord.MarkAsShipped();
        System.Console.WriteLine($"Статус заказа: {ord.Status}");
    }
}

