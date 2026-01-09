public class SampleCode {

    public int simpleAdd(int a, int b) {
        return a + b;
    }

    public int linearAdd(int a, int b) {
        int x = a + b;
        int y = a - b;
        return x + y;
    }

    public int conditionalAdd(int a, int b) {
        if (a > 10) {
            return a + b;
        }
        return 0;
    }

    public int fallthroughConditionalAdd(int x) {
        if (x > 0) {
            x = x + 1;
        }
        return x;
    }

    public int multipleConditionalAdd(int x) {
        if (x > 0) {
            x = x + 1;
        }
        if (x > 10) {
            x = x - 1;
        }
        return x;
    }

    public int elseConditionalAdd(int x) {
        if (x > 0) {
            x = x + 1;
        } else {
            x = x - 1;
        }
        return x;
    }

    public int elseIfConditionalAdd(int x) {
        if (x > 1) {
            x = x + 1;
        } else if (x < 1) {
            x = x - 1;
        } else {
            x = x * 10;
        }
        return x;
    }

    public int nestedConditionalAdd(int x) {
        if (x > 0) {
            if (x < 10) {
                x = x - 3;
            }
            x = x + 1;
        }
        return x;
    }

    public int nestedElseIfConditionalAdd(int x) {
        if (x > 0) {
            if (x > 100) {
                x = x - 3;
            } else if (x < 30) {
                x = x * 7;
            }
            x = x + 1;
        }
        return x;
    }

    public int simpleSwitch(int a, int b, int c) {
        switch (a) {
            case 1:
                return b;
            case 2:
                return c;
            case 3:
                return b + c;
            default:
                return a;
        }
    }

    public int switchWithBreak(int a, int b, int c) {
        int i = 0;
        switch (a) {
            case 1:
                i = 1;
                break;
            case 2:
                i = 2;
                break;
            default:
                return b + c;
        }
        return i;
    }

    public int switchWithNesting(int a, int b, int c) {
        switch (a) {
            case 1:
                return c;
            case 2:
                switch (c) {
                    case 1:
                        b = 1;
                        break;
                    case 2:
                        b = 2;
                        break;
                    default:
                        b = 3;
                }
                return b;
            default:
                return a;
        }
    }

    public int switchWithFallThrough(int a, int b, int c) {
        switch (a) {
            case 1:
            case 2:
                return c;
            case 3:
                return b + c;
            default:
                return a;
        }
    }

    public int switchWithBlock(int a, int b, int c) {
        switch (a) {
            case 1 -> {
                return b;
            }
            case 2 -> {
                c++;
                return c;
            }
            case 3 -> {
                return b + c;
            }
            default -> {
                return a;
            }
        }
    }

    public int switchWithComplexBreaks(int a, int b, int c) {
        int i = 0;
        switch (a) {
            case 1:
                i = 1;
            case 2:
                i = 2;
                break;
            default:
                i = b + c;
        }
        return i;
    }

    public int switchFallThroughToDefault(int a, int b, int c) {
        int i = 0;
        switch (a) {
            case 1:
                i = 1;
            case 2:
                i = 2;
            default:
                i = b + c;
        }
        return i;
    }

    public int simpleFor(int a, int b) {
        for (int i = 0; i < 10; i++) {
            a++;
            b++;
        }
        return a + b;
    }

    public int multipleFor(int a, int b) {
        for (; a < 10; a++) {
            b--;
        }
        for (int j = 0; j < 10; j++) {
            b++;
        }
        return a + b;
    }

    public int forWithBreak(int a, int b) {
        for (a = 0; a < 10; a++) {
            b++;
            break;
        }
        return a + b;
    }

    public int forWithContinue(int a, int b) {
        for (int i = 0; i < 10; i++) {
            if (i % 2 == 0) {
                a++;
                continue;
            }
            b++;
        }
        return a + b;
    }

    public int nestedFors(int a, int b) {
        for (int i = 0; i < 10; i++) {
            for (int j = i; j < 10; j++) {
                a++;
            }
        }
        return a + b;
    }

    public int forWithSingleStatement(int a, int b) {
        for (int i = 0; i < 10; i++) a++;
        return a + b;
    }

    public void forWithNoCondition(int a, int b) {
        for (int i = 0; ; i++) {
            a++;
            b++;
        }
    }

    public int simpleWhile(int a, int b) {
        while (a < 10) {
            a++;
            b = b * 2;
        }
        return a + b;
    }

    public int multipleWhile(int a, int b) {
        while (a < 10) {
            a++;
            b = b * 2;
        }
        while (b > 0) {
            a--;
            b = b - 5;
        }
        return a + b;
    }

    public int whileWithBreak(int a, int b) {
        while (a < 10) {
            a++;
            break;
        }
        return a + b;
    }

    public int whileWithContinue(int a, int b) {
        while (a < 10) {
            if (a % 2 == 0) {
                a++;
                continue;
            }
            b++;
        }
        return a + b;
    }

    public int nestedWhiles(int a, int b) {
        while (a < 10) {
            while (b > 10) {
                a++;
                b--;
            }
        }
        return a + b;
    }

    public int whileWithSingleStatement(int a, int b) {
        while (a < 10) a++;
        return a + b;
    }

    public int combinedIfSwitchOuter(int a) {
        if (a > 10) {
            a = a + 10;
        }
        switch (a) {
            case 10 -> {
                return 0;
            }
            default -> {
                return 1;
            }
        }
    }

    public int combinedIfSwitchNested(int a) {
        if (a > 10) {
            switch (a) {
                case 11:
                    a = a + 11;
                case 12:
                    a = 12;
                    break;
            }
            int k = 0;
        }
        return a;
    }

    public int combinedSwitchIfNested(int a, int b) {
        switch (a) {
            case 10 -> {
                if (b > 10) {
                    return a + b;
                } else if (b < 0) {
                    return a - b;
                }
            }
            case 1 -> {
                if (b == 0) {
                    return a;
                } else {
                    return -2;
                }
            }
            default -> {
                if (a + b > 0) {
                    return 42;
                }
                return 0;
            }
        }
        return -1;
    }

    public int forWithMultipleStatements(int a, int b) {
        int k = 0;
        for (int i = 0; i < b; i++, k++) {
            a = k;
        }
        if (a > 0) {
            return 1;
        }
        return a + b;
    }

    public void blank() {
    }
}
