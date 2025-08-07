import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

public class ReadWriteData extends JFrame 
{
	// Instantiate JText objects for GUI elements.
	// Elements responsibel for ingesting user input and displaying calculations.
	private JTextField enterField;  
	private JTextArea displayArea; 

	// Instantiate file handling
	private File file;
	private Scanner inputFile;

	// Instantiate matrix and associate matrix data.
	private int rowLength;
	private int colLength;
	private int[][] matrixA;
	private int[][] matrixB;
	private Client matrixClient;

	// set up GUI
	public ReadWriteData()
	{
		super("Open File and Output Data Example");

		// create enterField and register its listener
		enterField = new JTextField("Enter file name here");
		add(enterField, BorderLayout.NORTH);
	  
		displayArea = new JTextArea();
		add(new JScrollPane(displayArea), BorderLayout.CENTER);	  
	
		enterField.addActionListener(
			new ActionListener() {
				// get the file name specified by user
				// bind "on enter" listener to getFile function.
				public void actionPerformed(ActionEvent event) {
					getFile(event.getActionCommand());
				}
			}
		); 

		setSize(400, 300); // set size of window
		setVisible(true);  // show window
	}

	private int[][] buildMatrix(
		int rowLength, 
		int colLength, 
		Scanner file_reader
	) {
		// Build matrix using Scanner reference and popping integers from the top.
		// Assign Scanner integer to cartesean (i,j) in matrix.
		int[][] matrix = new int[rowLength][colLength];
	
		for (int i = 0; i <= rowLength - 1; ++i) {
			for (int j = 0; j <= colLength - 1; ++j){
				matrix[i][j] = file_reader.nextInt();
			}
		}
		return matrix;
	}

	// Load matrix file, build the matrices and print to the GUI.
	// Initialize client and send matrix data.
	// Left Client connection hard coupled for the time being to deal
	// with and issue arising from separate class objects executing code 
	// parallel to GUI, thereby skipping important exeuction.
	// #TODO: better understand the parallel states and handle Client
	// as a separate object.
	private void getFile(String file_name)
	{
		file = new File(file_name);
		try {
			inputFile = new Scanner(file);
			rowLength = inputFile.nextInt();
			colLength = inputFile.nextInt();

			matrixA = buildMatrix(rowLength, colLength, inputFile);
			matrixB = buildMatrix(rowLength, colLength, inputFile);

			displayArea.append("Matrices sent to server: \n");
			print2dArray(matrixA);
			print2dArray(matrixB);

			matrixClient = new Client(matrixA, matrixB);
			matrixClient.runClient();
			int[][] matrixC = matrixClient.getSummation();

			displayArea.append("\n Matrix summation:\n");
			print2dArray(matrixC);
		} catch (FileNotFoundException e) {
			System.out.printf("%nError on file: %s (either enpty or wrong file format)%n%n", file); 
			e.printStackTrace();
			System.exit(1);
		}
	}

	public void print2dArray(int[][] matrix) {
		// Capture matrix row and column length.
		int rLength = matrix.length - 1;
		int cLength = matrix[1].length - 1;
		
		
		// Loop over each cell in the matrix using (row, col) as cartesean 
		// coordinates.
		for (int i = 0; i <= rLength; ++i) {
			for (int j = 0; j <= cLength; ++j){

				// Check cell value and process conditional formatting then print 
				// cell value.
				if (j == cLength) {
					if (matrix[i][j] < 10)
						displayArea.append(" " + matrix[i][j] + "\n");
					else {
						displayArea.append("" + matrix[i][j] + "\n");
					}
				} else {
					if (matrix[i][j] < 10) {
						displayArea.append(" " + matrix[i][j]);
					} else {
						displayArea.append("" + matrix[i][j]);
					}

				}
			}
		}
		displayArea.append("\n");
	}

} 
