class ThreadOperation extends Thread {
    int[][] A;
    int[][] B;
    int[][] C;
    int quadrant;
    String id;
    long startTime;
    long endTime;
    
    // Take in reference to matrix C.
    // Update Matrix C with summation of quadrant from matrix A and matrix B. 
    public ThreadOperation(
        int[][] A, int[][] B, int[][] C, int quad, String id
    ) {
        this.A = A;
        this.B = B;
        this.C = C;
        this.quadrant = quad;
        this.id = id;
    }

    // Print the nanosecond timing for the threads run() operations.    
    public void execTime() {
        System.out.printf(
            "%s executed in %d ns\n"
            ,this.id
            ,(this.endTime - this.startTime)
        );
    }

    public void run() {
        // Set start time for execution timing analysis.
        this.startTime = System.nanoTime();
        
        // Capture length and midpoint for matrix columns and rows.
        // Assume uniform matrix size.
        int rowsEnd = this.A.length;
        int colsEnd = this.A[1].length;
        int rows = rowsEnd/2;
        int cols = colsEnd/2;

        // Use this.quadrant for switch case to detemine which rows and columns to 
        // capture.
        // Perform matrix summation across corresponding rows and columns for 
        // matrices A and B.
        switch (this.quadrant) {
            // Quadrant I 
            case 0 -> {
                for (int i = 0; i < rows; ++i) {
                    for (int j = 0; j < cols; ++j) {
                        this.C[i][j] = this.A[i][j] + this.B[i][j];
                    }
                }
            }
            // Quadrant II
            case 1 -> {
                cols = (colsEnd)/2;
                for (int i = 0; i < rows; ++i) {
                    for (int j = cols; j < colsEnd; ++j) {
                        this.C[i][j] = this.A[i][j] + this.B[i][j];
                    }
                }
            }
            // Quadrant III
            case 2 -> {
                rows = (rowsEnd)/2;
                for (int i = rows; i < rowsEnd; ++i) {
                    for (int j = 0; j < cols; ++j) {
                        this.C[i][j] = this.A[i][j] + this.B[i][j];
                    }
                }
            }
            // Quadrant IV
            case 3 -> {
                rows = (rowsEnd)/2;
                cols = (colsEnd)/2;
                for (int i = rows; i < rowsEnd; ++i) {
                    for (int j = cols; j < colsEnd; ++j) {
                        this.C[i][j] = this.A[i][j] + this.B[i][j];
                    }
                }
            }
            // Default does nothing.
            default -> {
            }
        }
        // Capture execution end time.
        this.endTime = System.nanoTime();
    }

    // Getter method for Matrix C.
    public int[][] returnSum() {
        return this.C;
    }
}
