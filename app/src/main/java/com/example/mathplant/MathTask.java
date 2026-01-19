package com.example.mathplant;

public class MathTask {
    private int level;
    private String description;
    private String expression;
    private String hint;
    private String solution;
    private double answer;
    private String answerType;

    public MathTask() {}

    public MathTask(int level, String expression, String hint, String solution, double answer) {
        this.level = level;
        this.expression = expression;
        this.hint = hint;
        this.solution = solution;
        this.answer = answer;
        this.answerType = determineAnswerType(answer);
    }

    private String determineAnswerType(double answer) {
        if (Math.abs(answer - Math.round(answer)) < 0.001) {
            return "integer";
        } else if (isCommonFraction(answer)) {
            return "fraction";
        } else {
            return "decimal";
        }
    }

    private boolean isCommonFraction(double value) {
        double[] commonFractions = {0.5, 0.25, 0.75, 0.333, 0.667};
        for (double fraction : commonFractions) {
            if (Math.abs(value - fraction) < 0.001) {
                return true;
            }
        }
        return false;
    }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getExpression() { return expression; }
    public void setExpression(String expression) { this.expression = expression; }

    public String getHint() { return hint; }
    public void setHint(String hint) { this.hint = hint; }

    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }

    public double getAnswer() { return answer; }
    public void setAnswer(double answer) {
        this.answer = answer;
        this.answerType = determineAnswerType(answer);
    }

    public String getAnswerType() { return answerType; }
}