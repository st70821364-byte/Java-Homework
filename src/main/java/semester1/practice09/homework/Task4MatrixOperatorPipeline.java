package semester1.practice09.homework;

final class EncapsulatedMatrix {
    private final int rows;
    private final int cols;
    private final double[][] grid;

    public EncapsulatedMatrix(double[][] source) {
        if (source == null || source.length == 0 ||
                source[0] == null || source[0].length == 0) {
            throw new IllegalArgumentException("Порожня матриця");
        }

        rows = source.length;
        cols = source[0].length;
        grid = new double[rows][cols];

        for (int i = 0; i < rows; i++) {
            if (source[i] == null || source[i].length != cols) {
                throw new IllegalArgumentException("Некоректна матриця");
            }
            grid[i] = source[i].clone();
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public double[][] getGridCopy() {
        double[][] copy = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            copy[i] = grid[i].clone();
        }
        return copy;
    }

    public double getElement(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            throw new IndexOutOfBoundsException();
        }
        return grid[r][c];
    }

    public boolean isSquare() {
        return rows == cols;
    }

    public double getTrace() {
        if (!isSquare()) {
            throw new IllegalStateException("Матриця не квадратна");
        }
        double sum = 0;
        for (int i = 0; i < rows; i++) {
            sum += grid[i][i];
        }
        return sum;
    }

    public double getFrobeniusNorm() {
        double sum = 0;
        for (double[] row : grid) {
            for (double value : row) {
                sum += value * value;
            }
        }
        return Math.sqrt(sum);
    }

    public double getDeterminant() {
        if (!isSquare()) {
            throw new IllegalStateException("Матриця не квадратна");
        }
        if (rows == 2) {
            return grid[0][0] * grid[1][1]
                    - grid[0][1] * grid[1][0];
        }
        if (rows == 3) {
            return grid[0][0] * (grid[1][1] * grid[2][2]
                    - grid[1][2] * grid[2][1])
                    - grid[0][1] * (grid[1][0] * grid[2][2]
                    - grid[1][2] * grid[2][0])
                    + grid[0][2] * (grid[1][0] * grid[2][1]
                    - grid[1][1] * grid[2][0]);
        }
        throw new IllegalStateException("Підтримуються матриці 2x2 та 3x3");
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(
                "Матриця (%dx%d | Норма Фробеніуса: %.2f",
                rows, cols, getFrobeniusNorm()));

        if (isSquare()) {
            sb.append(String.format(" | Слід: %.2f", getTrace()));
            if (rows == 2 || rows == 3) {
                sb.append(String.format(" | det: %.2f", getDeterminant()));
            }
        }

        sb.append(")\n");

        for (double[] row : grid) {
            sb.append("[ ");
            for (double value : row) {
                sb.append(String.format("%8.2f ", value));
            }
            sb.append("]\n");
        }
        return sb.toString();
    }
}

abstract class AbstractMatrixOperator {
    private final String operatorName;

    public AbstractMatrixOperator(String operatorName) {
        this.operatorName = operatorName;
    }

    public String getOperatorName() {
        return operatorName;
    }

    public abstract boolean isApplicable(EncapsulatedMatrix input);

    public abstract EncapsulatedMatrix apply(EncapsulatedMatrix input);

    public final EncapsulatedMatrix executeSafely(EncapsulatedMatrix input) {
        if (input != null && isApplicable(input)) {
            return apply(input);
        }
        System.out.println("Оператор несумісний: " + operatorName);
        return input;
    }
}

class ScaleMatrixOperator extends AbstractMatrixOperator {
    private final double scaleFactor;

    public ScaleMatrixOperator(double scaleFactor) {
        super("Scale(x" + scaleFactor + ")");
        this.scaleFactor = scaleFactor;
    }

    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null;
    }

    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] result = input.getGridCopy();

        for (int i = 0; i < input.getRows(); i++) {
            for (int j = 0; j < input.getCols(); j++) {
                result[i][j] *= scaleFactor;
            }
        }
        return new EncapsulatedMatrix(result);
    }
}

class TransposeMatrixOperator extends AbstractMatrixOperator {
    public TransposeMatrixOperator() {
        super("Transpose");
    }

    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null;
    }

    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] result =
                new double[input.getCols()][input.getRows()];

        for (int i = 0; i < input.getRows(); i++) {
            for (int j = 0; j < input.getCols(); j++) {
                result[j][i] = input.getElement(i, j);
            }
        }
        return new EncapsulatedMatrix(result);
    }
}

class DiagonalShiftOperator extends AbstractMatrixOperator {
    private final double lambda;

    public DiagonalShiftOperator(double lambda) {
        super("DiagonalShift(" + lambda + ")");
        this.lambda = lambda;
    }

    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null && input.isSquare();
    }

    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] result = input.getGridCopy();

        for (int i = 0; i < input.getRows(); i++) {
            result[i][i] += lambda;
        }
        return new EncapsulatedMatrix(result);
    }
}

class MultiplyByMatrixOperator extends AbstractMatrixOperator {
    private final EncapsulatedMatrix rightMatrix;

    public MultiplyByMatrixOperator(EncapsulatedMatrix rightMatrix) {
        super("MultiplyByMatrix");
        this.rightMatrix = rightMatrix;
    }

    public boolean isApplicable(EncapsulatedMatrix input) {
        return input != null && rightMatrix != null
                && input.getCols() == rightMatrix.getRows();
    }

    public EncapsulatedMatrix apply(EncapsulatedMatrix input) {
        double[][] result =
                new double[input.getRows()][rightMatrix.getCols()];

        for (int i = 0; i < input.getRows(); i++) {
            for (int j = 0; j < rightMatrix.getCols(); j++) {
                for (int k = 0; k < input.getCols(); k++) {
                    result[i][j] += input.getElement(i, k)
                            * rightMatrix.getElement(k, j);
                }
            }
        }
        return new EncapsulatedMatrix(result);
    }
}

class MatrixPipeline {
    private final String pipelineName;
    private final AbstractMatrixOperator[] stages;
    private int stageCount;

    public MatrixPipeline(String pipelineName, int capacity) {
        this.pipelineName = pipelineName;
        stages = new AbstractMatrixOperator[capacity];
    }

    public void addStage(AbstractMatrixOperator op) {
        if (op != null && stageCount < stages.length) {
            stages[stageCount++] = op;
        }
    }

    public EncapsulatedMatrix runPipeline(EncapsulatedMatrix initial) {
        System.out.println("Конвеєр: " + pipelineName);
        EncapsulatedMatrix current = initial;

        for (int i = 0; i < stageCount; i++) {
            System.out.println("\nЕтап " + (i + 1) + ": "
                    + stages[i].getOperatorName());
            current = stages[i].executeSafely(current);
            System.out.println(current);
        }
        return current;
    }
}

public class Task4MatrixOperatorPipeline {
    public static void main(String[] args) {
        System.out.println("=== КОНВЕЄР МАТРИЧНИХ ОПЕРАТОРІВ ===");

        double[][] source = {{1, 2}, {3, 4}};
        EncapsulatedMatrix matrix = new EncapsulatedMatrix(source);

        source[0][0] = 999;
        double[][] copy = matrix.getGridCopy();
        copy[0][0] = 777;

        System.out.println("Перевірка захисного копіювання:");
        System.out.println("Початковий елемент: " + matrix.getElement(0, 0));

        System.out.println("\nВхідна матриця:");
        System.out.println(matrix);

        MatrixPipeline pipeline = new MatrixPipeline("Pipeline 1", 4);

        pipeline.addStage(new ScaleMatrixOperator(2));
        pipeline.addStage(new TransposeMatrixOperator());
        pipeline.addStage(new DiagonalShiftOperator(3));
        pipeline.addStage(new MultiplyByMatrixOperator(
                new EncapsulatedMatrix(new double[][]{{2, 0}, {0, 2}})));

        EncapsulatedMatrix result = pipeline.runPipeline(matrix);

        System.out.println("Кінцевий результат:");
        System.out.println(result);

        System.out.println("Початкова матриця залишилась без змін:");
        System.out.println(matrix);
    }
}
