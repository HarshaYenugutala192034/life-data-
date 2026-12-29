package model;

import util.DynamicArray;
import util.JsonWriter;

public class ConstraintProblem {
    public final String[] variables;
    public final DynamicArray<int[]> clauses;

    public ConstraintProblem(String[] variables, DynamicArray<int[]> clauses) {
        this.variables = variables;
        this.clauses = clauses;
    }

    public int[][] clausesToArray() {
        int[][] arr = new int[clauses.size()][];
        for (int i = 0; i < clauses.size(); i++) {
            arr[i] = clauses.get(i);
        }
        return arr;
    }

    public String toJson() {
        return "{\"variables\":" + JsonWriter.stringArray(variables)
                + ",\"clauses\":" + JsonWriter.intMatrix(clausesToArray()) + "}";
    }
}
