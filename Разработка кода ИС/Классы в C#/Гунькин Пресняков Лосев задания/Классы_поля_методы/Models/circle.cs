using System;
using System.Runtime.InteropServices;

namespace circle.Models
{
    public class Circle
    {
        public double Radius;

public double GetArea()
        {            
            return Math.PI * Radius * Radius;
        }
    }
}