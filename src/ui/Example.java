package ui;

/**
 * An example class where we will add methods from which we want to find paths
 * The methods below have been taken from our user study examples
 */
public class Example {
    public int simpleAdd(int a, int b) {
        return a + b;
    }


    public int conditionalAdd(int a, int b) {
        if (a > 10) {
            return a + b;
        }
        return 0;
    }

    public int getX(int x) {
        if (x > 0) {
            x = x + 1;
        }
        return x;
    }

    public int forEachAdd(int a, int b, int[] arr) {
        int res = 0;
        for (int n : arr) {
            res += a + b + n;
        }
        return res;
    }
    public int switchExample(int n, int m) {
       int total = 100;
        switch (m) {
            case 1 -> total += n;
            case -1 -> total -= n;
            default -> total = 0;
        }
        return total;
    }


    public int conditionalLoopAdd(int a, int b, int[] arr) {
        int res = 0;
        for (int n : arr) {
            if (n % 2 == 0) {
                res += a + b;
            }
        }
        return res;
    }

//TODO: add more examples
}
