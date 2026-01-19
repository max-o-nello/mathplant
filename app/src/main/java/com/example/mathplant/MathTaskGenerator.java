package com.example.mathplant;

import java.util.Random;

public class MathTaskGenerator implements TaskGenerator {
    private Random random = new Random();

    @Override
    public MathTask generateTask(int level) {
        switch (level) {
            case 1: return generateLevel1Task();
            case 2: return generateLevel2Task();
            case 3: return generateLevel3Task();
            default: return generateLevel1Task();
        }
    }

    private MathTask generateLevel1Task() {
        MathTask task = new MathTask();
        task.setLevel(1);
        task.setDescription("Упростите выражение и найдите его значение");

        int a = random.nextInt(50) + 20;
        int b = random.nextInt(30) + 10;
        int c = random.nextInt(20) + 5;

        if (random.nextBoolean()) {
            task.setExpression(String.format("(%d + %d) - (%d - %d) + %d", a, b, b, c, c));
            task.setAnswer((double)(a + c));
            task.setHint("Сгруппируйте (a+b) и (-b+c) - они упрощаются до a+c");
            task.setSolution(String.format(
                    "1) Раскрываем скобки: (%d + %d) - (%d - %d) + %d\n" +
                            "2) Получаем: %d + %d - %d + %d + %d\n" +
                            "3) Группируем: (%d) + (%d - %d) + (%d + %d)\n" +
                            "4) Упрощаем: %d + 0 + %d\n" +
                            "5) Ответ: %d",
                    a, b, b, c, c,
                    a, b, b, c, c,
                    a, b, b, c, c,
                    a, c, a + c
            ));
        } else {
            task.setExpression(String.format("(%d + %d + %d) - (%d - %d) - %d", a, b, c, a, c, b));
            task.setAnswer((double)(2 * c));
            task.setHint("Раскройте все скобки и сложите все a, b, c отдельно");
            task.setSolution(String.format(
                    "1) Раскрываем скобки: (%d + %d + %d) - (%d - %d) - %d\n" +
                            "2) Получаем: %d + %d + %d - %d + %d - %d\n" +
                            "3) Группируем: (%d - %d) + (%d - %d) + (%d + %d)\n" +
                            "4) Упрощаем: 0 + 0 + %d\n" +
                            "5) Ответ: %d",
                    a, b, c, a, c, b,
                    a, b, c, a, c, b,
                    a, a, b, b, c, c,
                    2 * c, 2 * c
            ));
        }
        return task;
    }

    private MathTask generateLevel2Task() {
        MathTask task = new MathTask();
        task.setLevel(2);
        task.setDescription("Упростите выражение и вычислите его значение");

        int type = random.nextInt(6);
        switch (type) {
            case 0:
                int base = random.nextInt(5) + 2;
                int exp1 = random.nextInt(3) + 2;
                int exp2 = random.nextInt(3) + 2;
                task.setExpression(String.format("(%d^%d × %d^%d) / %d^%d",
                        base, exp1, base, exp2, base, exp1+exp2-1));
                task.setAnswer((double)base);
                task.setHint("a^m × a^n = a^(m+n), a^p / a^q = a^(p-q)");
                task.setSolution(String.format(
                        "1) Умножаем степени: %d^%d × %d^%d = %d^(%d+%d) = %d^%d\n" +
                                "2) Делим: %d^%d / %d^%d = %d^(%d-%d) = %d^1\n" +
                                "3) Ответ: %d",
                        base, exp1, base, exp2, base, exp1, exp2, base, exp1+exp2,
                        base, exp1+exp2, base, exp1+exp2-1, base, exp1+exp2, exp1+exp2-1, base,
                        base
                ));
                break;

            case 1:
                int x = random.nextInt(10) + 2;
                int y = random.nextInt(10) + 2;
                task.setExpression(String.format("(%d² - %d²) / (%d - %d)", x, y, x, y));
                task.setAnswer((double)(x + y));
                task.setHint("Вспомните формулу: a² - b² = (a-b)(a+b)");
                task.setSolution(String.format(
                        "1) Применяем формулу разности квадратов: %d² - %d² = (%d - %d)(%d + %d)\n" +
                                "2) Подставляем: (%d - %d)(%d + %d) / (%d - %d)\n" +
                                "3) Сокращаем (%d - %d)\n" +
                                "4) Остается: %d + %d\n" +
                                "5) Ответ: %d",
                        x, y, x, y, x, y,
                        x, y, x, y, x, y,
                        x, y, x, y, x + y
                ));
                break;

            case 2:
                int n = random.nextInt(10) + 5;
                int m = n * n;
                int simpleAnswer = n + n/2 - n/3;
                task.setExpression(String.format("√%d + √(%d/4) - √(%d/9)", m, m, m));
                task.setAnswer((double)simpleAnswer);
                task.setHint("√(a²) = a, √(a/b) = √a/√b");
                task.setSolution(String.format(
                        "1) √%d = √(%d²) = %d\n" +
                                "2) √(%d/4) = √%d / √4 = %d / 2 = %.1f\n" +
                                "3) √(%d/9) = √%d / √9 = %d / 3 = %.1f\n" +
                                "4) Выражение: %d + %.1f - %.1f\n" +
                                "5) Ответ: %d",
                        m, n, n,
                        m, m, n, n/2.0,
                        m, m, n, n/3.0,
                        n, n/2.0, n/3.0,
                        simpleAnswer
                ));
                break;

            case 3:
                int a = random.nextInt(5) + 2;
                int b = random.nextInt(5) + 2;
                task.setExpression(String.format("(%d³×%d²)/(%d²×%d) × (%d×%d³)/(%d²)",
                        a, b, a, b, a, b, b));
                task.setAnswer((double)(a * a * b * b));
                task.setHint("Сокращайте одинаковые множители в числителе и знаменателе");
                task.setSolution(String.format(
                        "1) Первая дробь: (%d³×%d²)/(%d²×%d) = %d^(3-2) × %d^(2-1) = %d¹ × %d¹\n" +
                                "2) Вторая дробь: (%d×%d³)/(%d²) = %d¹ × %d^(3-2) = %d × %d\n" +
                                "3) Перемножаем: (%d × %d) × (%d × %d)\n" +
                                "4) Ответ: %d",
                        a, b, a, b, a, b, a, b,
                        a, b, b, a, b, a, b,
                        a, b, a, b,
                        a * a * b * b
                ));
                break;

            case 4:
                int p = random.nextInt(5) + 2;
                int q = random.nextInt(3) + 2;
                int r = random.nextInt(3) + 2;
                task.setExpression(String.format("(%d^%d * %d^%d) / %d^%d",
                        p, q, p, r, p, q+r-2));
                task.setAnswer((double)(p * p));
                task.setHint("a^m * a^n = a^(m+n), a^p / a^q = a^(p-q)");
                task.setSolution(String.format(
                        "1) Умножаем: %d^%d * %d^%d = %d^(%d+%d) = %d^%d\n" +
                                "2) Делим: %d^%d / %d^%d = %d^(%d-%d) = %d^2\n" +
                                "3) %d^2 = %d\n" +
                                "4) Ответ: %d",
                        p, q, p, r, p, q, r, p, q+r,
                        p, q+r, p, q+r-2, p, q+r, q+r-2, p,
                        p, p*p,
                        p*p
                ));
                break;

            case 5:
                int num1 = random.nextInt(10) + 5;
                int num2 = random.nextInt(5) + 2;
                task.setExpression(String.format("(%d^2 - %d^2) / (%d - %d)",
                        num1+num2, num1, num1+num2, num1));
                task.setAnswer((double)(2*num1 + num2));
                task.setHint("Используйте формулу разности квадратов");
                task.setSolution(String.format(
                        "1) Формула: a² - b² = (a-b)(a+b)\n" +
                                "2) (%d^2 - %d^2) = (%d - %d)(%d + %d)\n" +
                                "3) Подставляем: (%d)(%d) / (%d)\n" +
                                "4) Сокращаем (%d)\n" +
                                "5) Ответ: %d",
                        num1+num2, num1, num1+num2, num1, num1+num2, num1,
                        num2, 2*num1+num2, num2,
                        num2,
                        2*num1+num2
                ));
                break;
        }
        return task;
    }

    private MathTask generateLevel3Task() {
        MathTask task = new MathTask();
        task.setLevel(3);
        task.setDescription("Упростите выражение и найдите его значение");

        int type = random.nextInt(6);
        switch (type) {
            case 0:
                double angle = 30 + random.nextInt(6) * 15;
                task.setExpression(String.format("sin²(%.0f°) + cos²(%.0f°)", angle, angle));
                task.setAnswer(1.0);
                task.setHint("Вспомните основное тригонометрическое тождество");
                task.setSolution(
                        "1) Основное тригонометрическое тождество: sin²α + cos²α = 1\n" +
                                "2) Для любого угла α это верно\n" +
                                "3) Ответ: 1"
                );
                break;

            case 1:
                String[] simpleTasks = {
                        "2 × sin(30°)",
                        "2 × cos(60°)",
                        "4 × sin²(30°)",
                        "4 × cos²(60°)",
                        "tg(45°) + ctg(45°)",
                        "sin(90°) - cos(0°)",
                        "sin(180°) + cos(90°)",
                        "tg(0°) × ctg(90°)"
                };
                double[] simpleAnswers = {
                        1.0,
                        1.0,
                        1.0,
                        1.0,
                        2.0,
                        0.0,
                        0.0,
                        0.0
                };
                String[] simpleSolutions = {
                        "2 × sin(30°) = 2 × 1/2 = 1",
                        "2 × cos(60°) = 2 × 1/2 = 1",
                        "4 × sin²(30°) = 4 × (1/2)² = 4 × 1/4 = 1",
                        "4 × cos²(60°) = 4 × (1/2)² = 4 × 1/4 = 1",
                        "tg(45°) + ctg(45°) = 1 + 1 = 2",
                        "sin(90°) - cos(0°) = 1 - 1 = 0",
                        "sin(180°) + cos(90°) = 0 + 0 = 0",
                        "tg(0°) × ctg(90°) = 0 × 0 = 0"
                };

                int idx1 = random.nextInt(simpleTasks.length);
                task.setExpression(simpleTasks[idx1]);
                task.setAnswer(simpleAnswers[idx1]);
                task.setHint("Вспомните табличные значения: sin(30°)=1/2, cos(60°)=1/2 и т.д.");
                task.setSolution(simpleSolutions[idx1]);
                break;

            case 2:
                String[] squareTasks = {
                        "sin²(45°) + cos²(45°)",
                        "1 - sin²(30°)",
                        "1 - cos²(60°)",
                        "2 × sin²(45°)",
                        "2 × cos²(45°)",
                        "sin²(60°) + cos²(30°)",
                        "1 - 2 × sin²(30°)",
                        "2 × cos²(30°) - 1"
                };
                double[] squareAnswers = {
                        1.0,
                        0.75,
                        0.75,
                        1.0,
                        1.0,
                        1.5,
                        0.5,
                        0.5
                };
                String[] squareSolutions = {
                        "sin²(45°) + cos²(45°) = 1 (по основному тождеству)",
                        "1 - sin²(30°) = 1 - (1/2)² = 1 - 1/4 = 3/4 = 0.75",
                        "1 - cos²(60°) = 1 - (1/2)² = 1 - 1/4 = 3/4 = 0.75",
                        "2 × sin²(45°) = 2 × (√2/2)² = 2 × 1/2 = 1",
                        "2 × cos²(45°) = 2 × (√2/2)² = 2 × 1/2 = 1",
                        "sin²(60°) + cos²(30°) = (√3/2)² + (√3/2)² = 3/4 + 3/4 = 6/4 = 1.5",
                        "1 - 2 × sin²(30°) = 1 - 2 × (1/2)² = 1 - 2 × 1/4 = 1 - 0.5 = 0.5",
                        "2 × cos²(30°) - 1 = 2 × (√3/2)² - 1 = 2 × 3/4 - 1 = 1.5 - 1 = 0.5"
                };

                int idx2 = random.nextInt(squareTasks.length);
                task.setExpression(squareTasks[idx2]);
                task.setAnswer(squareAnswers[idx2]);
                task.setHint("Используйте тригонометрические тождества и табличные значения");
                task.setSolution(squareSolutions[idx2]);
                break;

            case 3:
                String[] cancelTasks = {
                        "tg(45°) × (sin(30°) + cos(60°))",
                        "sin(90°) - cos(0°)",
                        "sin(180°) + cos(90°)",
                        "tg(0°) × ctg(90°)",
                        "4 × sin(30°) × cos(60°)",
                        "2 × (sin²(45°) + cos²(45°))",
                        "sin(30°) × cos(60°) × 4",
                        "sin(0°) + cos(90°)"
                };
                double[] cancelAnswers = {
                        1.0,
                        0.0,
                        0.0,
                        0.0,
                        1.0,
                        2.0,
                        1.0,
                        0.0
                };
                String[] cancelSolutions = {
                        "tg(45°) × (sin(30°) + cos(60°)) = 1 × (1/2 + 1/2) = 1 × 1 = 1",
                        "sin(90°) - cos(0°) = 1 - 1 = 0",
                        "sin(180°) + cos(90°) = 0 + 0 = 0",
                        "tg(0°) × ctg(90°) = 0 × 0 = 0",
                        "4 × sin(30°) × cos(60°) = 4 × 1/2 × 1/2 = 4 × 1/4 = 1",
                        "2 × (sin²(45°) + cos²(45°)) = 2 × 1 = 2",
                        "sin(30°) × cos(60°) × 4 = (1/2) × (1/2) × 4 = 1/4 × 4 = 1",
                        "sin(0°) + cos(90°) = 0 + 0 = 0"
                };

                int idx3 = random.nextInt(cancelTasks.length);
                task.setExpression(cancelTasks[idx3]);
                task.setAnswer(cancelAnswers[idx3]);
                task.setHint("Используйте табличные значения тригонометрических функций");
                task.setSolution(cancelSolutions[idx3]);
                break;

            case 4:
                String[] doubleAngleTasks = {
                        "2 × sin(30°) × cos(30°)",
                        "cos²(30°) - sin²(30°)",
                        "2 × cos²(45°) - 1",
                        "1 - 2 × sin²(45°)",
                        "sin(60°) × cos(30°) + cos(60°) × sin(30°)",
                        "cos(60°) × cos(30°) - sin(60°) × sin(30°)",
                        "sin(45°) × cos(45°) × 2",
                        "2 × tg(45°) / (1 + tg²(45°))"
                };
                double[] doubleAngleAnswers = {
                        0.8660,
                        0.5,
                        0.0,
                        0.0,
                        1.0,
                        0.0,
                        1.0,
                        1.0
                };
                String[] doubleAngleSolutions = {
                        "2 × sin(30°) × cos(30°) = sin(60°) = √3/2 ≈ 0.8660",
                        "cos²(30°) - sin²(30°) = cos(60°) = 1/2 = 0.5",
                        "2 × cos²(45°) - 1 = cos(90°) = 0",
                        "1 - 2 × sin²(45°) = cos(90°) = 0",
                        "sin(60°) × cos(30°) + cos(60°) × sin(30°) = sin(90°) = 1",
                        "cos(60°) × cos(30°) - sin(60°) × sin(30°) = cos(90°) = 0",
                        "sin(45°) × cos(45°) × 2 = (√2/2) × (√2/2) × 2 = 1/2 × 2 = 1",
                        "2 × tg(45°) / (1 + tg²(45°)) = 2 × 1 / (1 + 1) = 2 / 2 = 1"
                };

                int idx4 = random.nextInt(doubleAngleTasks.length);
                task.setExpression(doubleAngleTasks[idx4]);
                task.setAnswer(doubleAngleAnswers[idx4]);
                task.setHint("Вспомните формулы двойного угла");
                task.setSolution(doubleAngleSolutions[idx4]);
                break;

            case 5:
                String[] simpleCombinations = {
                        "sin²(0°) + cos²(0°)",
                        "tg(45°) × ctg(45°)",
                        "sin(90°) + cos(90°)",
                        "tg(0°) + ctg(90°)",
                        "2 × sin(30°) + 2 × cos(60°)",
                        "4 × sin²(30°) + 4 × cos²(60°)",
                        "sin(180°) - cos(180°)",
                        "tg(45°) - ctg(45°)"
                };
                double[] simpleCombinationAnswers = {
                        1.0,
                        1.0,
                        1.0,
                        0.0,
                        2.0,
                        2.0,
                        1.0,
                        0.0
                };
                String[] simpleCombinationSolutions = {
                        "sin²(0°) + cos²(0°) = 0 + 1 = 1",
                        "tg(45°) × ctg(45°) = 1 × 1 = 1",
                        "sin(90°) + cos(90°) = 1 + 0 = 1",
                        "tg(0°) + ctg(90°) = 0 + 0 = 0",
                        "2 × sin(30°) + 2 × cos(60°) = 2×0.5 + 2×0.5 = 1 + 1 = 2",
                        "4 × sin²(30°) + 4 × cos²(60°) = 4×0.25 + 4×0.25 = 1 + 1 = 2",
                        "sin(180°) - cos(180°) = 0 - (-1) = 1",
                        "tg(45°) - ctg(45°) = 1 - 1 = 0"
                };

                int idx5 = random.nextInt(simpleCombinations.length);
                task.setExpression(simpleCombinations[idx5]);
                task.setAnswer(simpleCombinationAnswers[idx5]);
                task.setHint("Используйте табличные значения тригонометрических функций");
                task.setSolution(simpleCombinationSolutions[idx5]);
                break;
        }
        return task;
    }
}