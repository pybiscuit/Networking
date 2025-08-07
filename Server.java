import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server {
	// Create i/o stream objects to transfer data between server and client.
	private ObjectOutputStream output;
	private ObjectInputStream input;

	// Initialize the socket, connection and message object.
	private ServerSocket server;
	private Socket connection;
	private Object message;

	// Set port and queue limit.
	private final int portNumber = 12345;
	private final int backlogLimit = 100;

	// Intialize a matrix list to be used to capture int[][] from io streams
	// and pass through to ThreadOperations.
	private ArrayList<int[][]> matrices;

	// set up server to receive connections and process connections.
	@SuppressWarnings("CallToPrintStackTrace")
	public void runServer() {
		try {
			// Create new serversocket with port and log limit.
			// On IO exception, prints stacktrace.
			server = new ServerSocket(portNumber, backlogLimit);

			// Continuously run connection steps until connection is terminated.
			// Wait for a client to connect, capture i/o streams, and process
			// matrix data.
			while (true) {
				try {
					waitForConnection();
					getStreams();
					processConnection();
				} catch (EOFException e) {
					System.out.println("\nServer terminated connection");
				} finally {
					closeConnection();
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// wait for connection to arrive, then display connection info
	private void waitForConnection() throws IOException {
		System.out.println("Waiting for connection\n");

		connection = server.accept();
		String connectedTo = connection.getInetAddress().getHostName();
		System.out.println("New connection received from: " + connectedTo);
	}

	// get streams to send and receive data
	private void getStreams() throws IOException {
		output = new ObjectOutputStream(connection.getOutputStream());
		output.flush();

		input = new ObjectInputStream(connection.getInputStream());
	}

	// process connection with client
	private void processConnection() throws IOException {
		matrices = new ArrayList<int[][]>();

		do {
			try {
				// process message sent from client.
				message = input.readObject();
				
				try {
					// check if message is a String, if not acknowledge client.
					if (message instanceof String) {
						// check for client termination, else tell the client 
						// the message was recieved.
						if (message.equals("TERMINATE")) {
							// tell the client termination received.
							sendData(
								message + " received. Processing matrix sum."
							);
							
							// print the recieved matrices to the server 
							// terminal.
							for (int i = 0; i < matrices.size(); ++i) {
								this.print2dArray((int[][])matrices.get(i));
							}

							// process the matrix summation and print the matrix
							// to the server terminal.
							try {
								int[][] matrixC = processMatrix();
								this.print2dArray(matrixC);
								sendMatrix(matrixC);
							} catch (Exception e) {
								// catch all exception in case of error and tell
								// the client the summation failed.
								sendData(
									"Failed to generate matrix sum."
								);
							}
						} else {
							// if message was not a termination, confirm to the 
							// client the message was received.
							sendData(message + " received.");
						}
					} else if (message instanceof int[][] matrix) { 
						// if the client message is an int[][], add the matrix
						// to the matrices ArrayList.
						matrices.add(matrix);
						sendData("Matrix received.");
					} else {
						// unexpected Object type received. tell the client.
						sendData("Unexpected object");
					}
				} catch(java.lang.NumberFormatException e) {
					String s = (String)message;
					sendData(s);
				}
			} catch (ClassNotFoundException e) {
				System.out.println("\nUnknown object type received");
			}
		// do while break condition: wait for client to send termination request
		} while (!message.equals("TERMINATE"));
		// clear matrices for multiple connections.
		matrices.clear();
	}

	// close streams and socket
	private void closeConnection() {
		System.out.println("\nTerminating connection\n");
		try {
			output.close(); // close output stream
			input.close(); // close input stream
			connection.close(); // close socket
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// send message to client
	private void sendData(String message) {
		try {
			output.writeObject(message);
			output.flush();
		} catch (IOException e) {
			System.out.println("\nError writing object " + message);
		}
	}

	// transmits matrix data structure to client.
	private void sendMatrix(int[][] message) {
		try {
			output.writeObject(message);
			output.flush();
		} catch (IOException e) {
			System.out.println("\nError writing Matrix");
		}
	}

	// handle all processing related to thread management and matrix summation.
	private int[][] processMatrix() {
		// create a new matrix to hold the summation.
		int[][] matrixC = new int[
			matrices.get(0).length][matrices.get(0)[0].length
		];
		// create an ArrayList of ThreadOp objects to handle matrix summation.
		ArrayList<ThreadOperation> threads = new ArrayList<>();

		// loop and create 4 ThreadOperations cooresponding to the 4 quadrants.
		for (int i = 0; i < 4; ++i) {
			threads.add(new ThreadOperation(
					matrices.get(0), 
					matrices.get(1), 
					matrixC, 
					i, 
					"Thread " + (i+1)
				)
			);
		}

		// start threads, summing each quadrant of the matrix.
		for ( int i = 0; i < threads.size(); ++i ) {
			threads.get(i).start();
		}

		// Loop through the threads array and call join on each  ThreadOperation 
		// to wait for each thread to finish and collect matrix sums.
		try {
			for ( int i = 0; i < threads.size(); ++i ) {
				threads.get(i).join();
			}
			// confrim thread collection to serve cli.
			System.out.print("Threads collected successfully.\n");
		} catch (InterruptedException e) {
			System.out.println("Interrupted");
		}
		return matrixC;
	}

	// provide printing capabilities for server cli.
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
						System.out.printf(" %d\n", matrix[i][j]);
					else {
						System.out.printf("%d\n", matrix[i][j]);
					}
				} else {
					if (matrix[i][j] < 10) {
						System.out.printf(" %d ", matrix[i][j]);
					} else {
						System.out.printf("%d ", matrix[i][j]);
					}
				}
			}
		}
		// provide bottom padding for matrix print.
		System.out.println();
	}
}