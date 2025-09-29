import sun.net.ConnectionResetException;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.ArrayList;

/**
 * A MP3 Server for sending mp3 files over a socket connection.
 */
public class MP3Server {

    private ServerSocket serverSocket;  //Server socket of server


    //Constructs new MP3 server at the given port
    public MP3Server(int port) throws IllegalArgumentException, IOException {
        if (port < 0) {
            throw new IllegalArgumentException("port argument is negative");
        } else {
            this.serverSocket = new ServerSocket(port);
        } //end if
    } //MP3 server

    public void serveClients() {
        Socket clientSocket;
        ClientHandler clientHandler;

        //Continually accepts new clients
        while (true)  {
            try {
                clientSocket = this.serverSocket.accept();
            } catch (IOException e) {
                System.out.println("<An unexpected exception occurred>");

                System.out.printf("<Exception message: %s>\n", e.getMessage());

                System.out.println("<Stopping the server>");

                try {
                    this.serverSocket.close();
                }   catch (IOException i) {
                    i.printStackTrace();
                }//end try catch

                return;
            }//end try catch

            System.out.println("Connected to a client");

            clientHandler = new ClientHandler(clientSocket);

            Thread t1 = new Thread(clientHandler);
            t1.start();
            /*while (t1.isAlive()) {
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    System.out.println("Thread Interrupted");
                }
            }*/
        }//end while

    } //end serveClients

    public static void main(String[] args) {
        //TODO: Implement server
        MP3Server server;


        //Starts new server and catches exceptions
        try {
            server = new MP3Server(50000);
        } catch (IOException e) {
            System.out.println("<An unexpected exception occurred>");

            System.out.printf("<Exception message: %s>\n", e.getMessage());

            System.out.println("<Stopping the server>");

            return;
        }//end try catch

        System.out.println("Server Started");

        server.serveClients();

    }//main

}


/**
 * Class - ClientHandler
 *
 * This class implements Runnable, and will contain the logic for handling responses and requests to
 * and from a given client. The threads you create in MP3Server will be constructed using instances
 * of this class.
 */
final class ClientHandler implements Runnable {

    private ObjectInputStream inputStream;
    private ObjectOutputStream outputStream;

    public ClientHandler(Socket clientSocket) {
        //TODO: Implement constructor
        try {
            inputStream = new ObjectInputStream(clientSocket.getInputStream());
            outputStream = new ObjectOutputStream(clientSocket.getOutputStream());
        } catch (Exception e){
            System.out.println("Input output stream constructor error");
            e.printStackTrace();
        }//end try catch
        System.out.println("Streams created successfully");
    } //end constructor

    /**
     * This method is the start of execution for the thread. See the handout for more details on what
     * to do here.
     */
    public void run() {
        //TODO: Implement run method. Remember to listen for the client's input indefinitely
        //infinite loop to listen indefinitely
        while (true) {
            try {
                SongRequest request = new SongRequest(false);
                //gets song request
                try {
                    request = (SongRequest) inputStream.readObject();
                } catch (IOException e) {
                    System.out.println("Client disconnected");
                    /*e.printStackTrace();*/
                    break;
                } catch (ClassNotFoundException i) {
                    System.out.println("Object not found error");
                    /*i.printStackTrace();*/
                    break;
                }//end try catch

                System.out.println("Got song request");
                if (request.isDownloadRequest()) {//handles download requests
                    String song = request.getSongName();
                    String artist = request.getArtistName();
                    String filename = String.format("%s - %s.mp3", artist, song);//formats file name for search
                    System.out.println(filename);
                    //if file is not found
                    if (!fileInRecord(filename)) {
                        try {
                            outputStream.writeObject(new SongHeaderMessage(false, "",
                                    "", -1));
                            outputStream.flush();
                        } catch (IOException e) {
                            System.out.println("Error sends file not found");
                            break;
                        }//end try catch
                    }//end if file not found

                    if (fileInRecord(filename)) {
                        System.out.println("Starting file found");
                        byte[] data = readSongData("songDatabase\\" + filename);//create byte array with readSongData
                        System.out.println("read file");
                        try {
                            outputStream.writeObject(new SongHeaderMessage(true, song, artist, data.length));
                            outputStream.flush();
                        } catch (IOException e) {
                            System.out.println("Error sending header file for download request");
                            break;
                        }//end try catch
                        System.out.println("Attempting to send file");
                        sendByteArray(data);//sends byte arrays with sendByteArray
                    }//end if file is found

                }//end outer if isDownload request

                if (!request.isDownloadRequest()) {//handles record request
                    try {
                        outputStream.writeObject(new SongHeaderMessage(false));
                        outputStream.flush();
                    } catch (IOException e) {
                        System.out.println("Error with sending false song header request for records");
                        break;
                    }
                    sendRecordData();//sends record data line by line in strings, ends with null
                }//end outer record request

            } catch (Exception e){
                System.out.println("UKNOwn error or connection exit");
                /*e.printStackTrace();*/
                break;
                //end while
            }
            break;
        }
    }//end run()

    /**
     * Searches the record file for the given filename.
     *
     * @param fileName the fileName to search for in the record file
     * @return true if the fileName is present in the record file, false if the fileName is not
     */
    private static boolean fileInRecord(String fileName) {
        //TODO: Implement fileInRecord
        //try catch loop to read record.txt
        try(BufferedReader br = new BufferedReader(new FileReader("record.txt"))){
            String fname = "";
            //checks if filename is in record.txt and returns true if so
            while((fname = br.readLine()) != null){
                if (fname.equals(fileName)) {
                    br.close();
                    return true;
                }
            }
            return false;//return false if not
        } catch (IOException e){
            System.out.println("File not found");
        }//end try catch
        return false;//default or error return false
    }//end fileInRecord

    /**
     * Read the bytes of a file with the given name into a byte array.
     *
     * @param fileName the name of the file to read
     * @return the byte array containing all bytes of the file, or null if an error occurred
     */
    private static byte[] readSongData(String fileName) {
        //TODO: Implement readSongData
        //creates input stream to read from specific file
        System.out.println("Starting reading");
        System.out.println(fileName);
        File f = new File(fileName);
        int k = 0;
        int len = (int) f.length();
        System.out.println(len);
        try{
            FileInputStream fis = new FileInputStream(fileName);
            System.out.println("Opened file");
            int input;//for each byte
            byte[] data = new byte[len];//
            byte[] temp = new byte[2400];
            byte a = 1;
            ArrayList<byte[]> d = null;
            String bytesequence = "";//string to collect all bytes
            /*for (int i = 0; i < 2400; i++){
                temp[i] = (byte) fis.read();
                System.out.println(k++);
            }*/
            for (int i = 0; i < len; i ++){
                data[i] = (byte) fis.read();
                System.out.println(k++);
            }
           /* while (fis.read(data) !=1){
                System.out.println(k++);
            }*/
            System.out.println("Read file");
            byte[] result = bytesequence.getBytes();//turns bystesequence string into new byte array
            System.out.println("Returned file");
            fis.close();
            return data;//returns new byte array
        } catch (IOException e){
            System.out.println("Error when reading into byte array");
            /*e.printStackTrace();*/
        }//end try catch
        return null;//return if error
    }//end readSongData

    /**
     * Split the given byte array into smaller arrays of size 1000, and send the smaller arrays
     * to the client using SongDataMessages.
     *
     * @param songData the byte array to send to the client
     */
    private void sendByteArray(byte[] songData) {
        // TODO: Implement sendByteArray
        //split the bytearray
        System.out.println("Attempting to send byte array");
        int songbyte = 0;
        int len = songData.length; //length of byte array
        System.out.println(len);
        int increment = len / 1000; //number of length 1000 byte arrays
        System.out.println(increment);
        int left = len % (1000 * increment); //remaining size of byte array
        System.out.println(left);
        //nested for loop to fill and send byte array
        for(int i = 0; i < increment; i++ ){
            byte[] message = new byte[1000];
            for (int j = 0; j < 1000; j++){
                message[j] = songData[songbyte];
                songbyte++;
            }//end for j

            SongDataMessage send = new SongDataMessage(message);//new songdatamessage to be sent
            try{
                outputStream.writeObject(send);//Sends songdatamessage
                outputStream.flush();
                System.out.println("Sent full one");
            } catch (IOException e) {
                System.out.printf("sending error: failed to send array %d", i);
                /*e.printStackTrace();*/
            }//end try catch

        }//end for i
        //if to handle remainder if there is any
        if (left != 0) {
            byte[] rem = new byte[left];
            for(int i = 0; i < left; i++){
                rem[i] = songData[songbyte];
                songbyte++;
            }//end for i
            SongDataMessage send = new SongDataMessage(rem);
            try {
                outputStream.writeObject(send);//sends last SongDataMessage
                outputStream.flush();
                System.out.println("Sent partial");
            } catch (IOException e) {
                System.out.println("Sending error remnant");
                /*e.printStackTrace();*/
            }//end try catch

        }//end if

    }//end sendByteArray

    /**
     * Read ''record.txt'' line by line again, this time formatting each line in a readable
     * format, and sending it to the client. Send a ''null'' value to the client when done, to
     * signal to the client that you've finished sending the record data.
     */
    private void sendRecordData() {
        // TODO: Implement sendRecordData
        try(BufferedReader br = new BufferedReader(new FileReader("record.txt"))){
            String line = "";
            String message = "";
            String song = "";
            String artist = "";
            int sp;
            //reads files in record and formats them
            while((line = br.readLine()) != null){
                sp = line.indexOf("-");
                artist = line.substring(0,sp - 1);
                song = line.substring(sp + 2, line.length() - 4);
                message = String.format("\"%s\" by: %s", song, artist);
                outputStream.writeObject(message);//sends string of 1 line of record in proper format
                outputStream.flush();
            }
            br.close();
            outputStream.writeObject(null);
            outputStream.flush();
        } catch (IOException e){
            System.out.println("File not found");
        }//end try catch

    }//end sendRecordData

}//end clientHandler
