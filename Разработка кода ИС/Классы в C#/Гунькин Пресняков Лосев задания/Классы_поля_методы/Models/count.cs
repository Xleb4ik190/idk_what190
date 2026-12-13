using System;
using System.Runtime.InteropServices;

namespace count.Models
{
    public class Counter
    {
        public int Count = 0;

        public void Increment()
        {            
            Count ++;
        }
        public int GetCount()
        {
            return Count;
        }
    }
}