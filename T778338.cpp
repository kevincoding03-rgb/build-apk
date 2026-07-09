#include <iostream>
using namespace std;

int gcd(int x, int y)
{
    if (y == 0)
    {
        return x;
    }
    return gcd(y, x % y);
}

int main()
{
    int a, b, l;
    cin >> a >> b >> l;
    // 初始化为一个保证满足 A'/B' >= A/B 的解: l/1 = l >= A/B（题目保证 A/B <= L）
    int ansX = l, ansY = 1;
    for (int x = 1; x <= l; x++)
    {
        for (int y = 1; y <= l; y++)
        {
            if (gcd(x, y) == 1)
            {
                // 满足 x/y >= a/b
                if (x * b >= a * y)
                {
                    // 寻找更小的 x/y（即 A'/B' - A/B 更小），用交叉乘法比较分数大小
                    if (x * ansY < ansX * y)
                    {
                        ansX = x;
                        ansY = y;
                    }
                }
            }
        }
    }
    cout << ansX << " " << ansY << endl;
    return 0;
}
