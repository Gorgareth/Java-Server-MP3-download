import java.io.*;
import java.net.Socket;
import java.util.Scanner;


/**
 * An MP3 Client to request .mp3 files from a server and receive them over the socket connection.
 */
public class MP3Client {

    public static void main(String[] args) {
        //TODO: Implement main

        /*Socket serverConnection = null;
        Scanner s = new Scanner(System.in);*/
        String selection = "";
       /* ObjectOutputStream outServer;

        boolean downloadRequest = false;
        String songName = "";
        String artistName = "";
        SongRequest request = null;
        Thread t1 = null;*/

do{
    Socket serverConnection = null;
    Scanner s = new Scanner(System.in);
    selection = "";
    ObjectOutputStream outServer;

    boolean downloadRequest = false;
    String songName = "";
    String artistName = "";
    SongRequest request = null;
    Thread t1 = null;
        try {
            //create a socket
            serverConnection = new Socket("localhost", 50000);

            //get a reference to the socket's output stream as a objectoutputstream
            outServer = new ObjectOutputStream(serverConnection.getOutputStream());
        } catch (IOException e) {
            System.out.println("<An unexpected exception occurred>");
            System.out.printf("<Exception message: %s\n", e.getMessage());

            if (serverConnection != null) {
                try {
                    serverConnection.close();
                } catch (IOException i) {
                    i.printStackTrace();
                } // end try catch
            } // end if

            return;
        } // end try catch


        System.out.println("<Connected to the server>");


            //ask user what they want to do
            int proper;//int for repeating selection requests
            do {
                proper = 0;
                System.out.println("Do you want to see the list of available songs or request to download a song? \n\n" +
                        "Type 'list' to view a list of songs.\n" +
                        "Type 'download' to download a song.\n" +
                        "Type 'exit' to end session.");

                selection = s.nextLine().toLowerCase();

                switch (selection) {
                    case "list":
                        //if want to see the record, construct and send the server a SongRequest
                        //with downloadRequest set to false

                    /*downloadRequest = false;
                    request = SongRequest(downloadRequest);*/
                        try {
                            outServer.writeObject(new SongRequest(false));
                            outServer.flush();
                        } catch (IOException e) {
                            System.out.println("error with sending song request false to server");
                            e.printStackTrace();
                        }//end try catch

                        t1 = new Thread(new ResponseListener(serverConnection));
                        t1.start();
                        while (t1.isAlive()) {
                            try {
                                Thread.sleep(1);
                            } catch (InterruptedException e) {
                                System.out.println("Thread Interrupted");
                            }
                        }

                        //after sending response, create a thread with ResponseListener,
                        //wait for finish?
                       /* t1 = new Thread(ResponseListener(serverConnection));
                        t1.start();*/

                        //then close socket and continue with client
                        try{
                            serverConnection.close();
                        } catch (IOException e) {
                            System.out.println("Error with closing server connection");
                        }
                        break;//end list case

                    case "download":
                        //if wants to download a song,
                        //prompt for song and artist name,
                        //take input,
                        //construct SongRequest w/proper info
                        //downloadRequest set to true

                        /*downloadRequest = true;*/
                        System.out.print("Please enter the name of the song: ");
                        songName = s.nextLine();
                        System.out.print("Please enter the artist's name: ");
                        artistName = s.nextLine();
                        request = new SongRequest(true, songName, artistName);
                        try {
                            outServer.writeObject(request);
                        } catch (IOException e){
                            System.out.println("Error sending download request to server");
                            e.printStackTrace();
                        }
                        //after sending response, create a thread with ResponseListener,
                        //wait for finish?
                        t1 = new Thread(new ResponseListener(serverConnection));
                        t1.start();
                        while (t1.isAlive()) {
                            try {
                                Thread.sleep(1000);
                            } catch (InterruptedException e) {
                                System.out.println("Thread Interrupted");
                            }
                        }
                        //then close socket and continue with client
                        try{
                            serverConnection.close();
                        } catch (IOException e) {
                            System.out.println("Error with closing server connection");
                        }
                        break;//end case download
                    case "exit":
                        break;//end exit case
                    default:
                        proper = 1;

                        System.out.println("\nPlease try again");

                        break;//end default case
                }//end switch case
            } while (proper == 1);//end while for repeated selection
            //repeat until "exit"

            //repeat until "exit"
        } while (selection.compareTo("exit") != 0);
    }//end psvm
}//end mp3 client


/**
 * This class implements Runnable, and will contain the logic for listening for
 * server responses. The threads you create in MP3Server will be constructed using
 * instances of this class.
 */

//takes in a socket and builds the objectinputstream with it
final class ResponseListener implements Runnable {

    private ObjectInputStream ois;

    public ResponseListener(Socket clientSocket) {

        //creates new objectinputstream from supplied socket
        try {
            ois = new ObjectInputStream(clientSocket.getInputStream());
        } catch (IOException e) {
            System.out.println("Error creating new response listener");
            e.printStackTrace();
        }
        System.out.println("Creatied input stream");
        //TODO: Implement constructor
    }

    /**
     * Listens for a response from the server.
     * <p>
     * Continuously tries to read a SongHeaderMessage. Gets the artist name, song name, and file size from that header,
     * and if the file size is not -1, that means the file exists. If the file does exist, the method then subsequently
     * waits for a series of SongDataMessages, takes the byte data from those data messages and writes it into a
     * properly named file.
     */
    public void run() {
        //TODO: Implement run
        boolean songHeader = false;
        String songName = "";
        String artistName = "";
        SongHeaderMessage SHM = null;
        String fileName = "";
        SongDataMessage SDM = null;
        Object object = null;
        boolean run = true;


        String record = "";
        songName = "";
        artistName = "";
        fileName = "";
        byte[] data = null;
        byte[] intermediate = null;
        int songbyte = 0;//increments bytes of song
        int len = 0;


        //continuously tries to read SongHeaderMessage
        do {
            //check if Message is SongHeaderMessage
            try {
                object = ois.readObject();
                if(null != object & (object instanceof SongHeaderMessage)){
                    SHM = (SongHeaderMessage) object;
                    System.out.println("Object is song header");
                } else {
                    SHM = null;
                }//end if else
            } catch (IOException e){
                System.out.println("Error, IO exception when receiving from server");
                e.printStackTrace();
            }
            catch (ClassNotFoundException e){
                System.out.println("Error, class not found exception when receiving from server");
                e.printStackTrace();
            }//end try catch

            if (SHM != null) {

                if(SHM.getFileSize() == -1){
                    System.out.println("File not found");
                    break;
                }
                songName = SHM.getSongName();
                artistName = SHM.getArtistName();
                fileName = String.format("savedSongs\\%s - %s.mp3", artistName, songName);
                data = new byte[SHM.getFileSize()];//creates byte array to receive bytes from server

                songHeader = SHM.isSongHeader(); //if true, indicates download request

                if (songHeader) { //true is download request
                    len = SHM.getFileSize();
                    //if download receive all bytes from oos and
                    // write to file in savedSongs directory with the name
                    // "<Artist>-<Song name>.mp3

                    for (int i = 0; i < (len / 1000) + 1; i++){

                        try {
                            SDM = (SongDataMessage) ois.readObject();





                        } catch (IOException e){
                            System.out.println("Error, IO exception when receiving from server");
                            e.printStackTrace();
                        }
                        catch (ClassNotFoundException e){
                            System.out.println("Error, class not found exception when receiving from server");
                            e.printStackTrace();
                        }//end try catch

                        intermediate = SDM.getData();

                        for (byte x : intermediate) {
                            data[songbyte] = x;
                            songbyte++;
                        }
                        System.out.println("Got one");

                    }//end while for getting bytes

                    writeByteArrayToFile(data, fileName);

                    run = false;

                } else { //otherwise simply print all the strings you are receiving

                    try {
                        record = (String) ois.readObject();
                    } catch (IOException e){
                        System.out.println("Error, IO exception when receiving from server");
                        e.printStackTrace();
                    }
                    catch (ClassNotFoundException e){
                        System.out.println("Error, class not found exception when receiving from server");
                        e.printStackTrace();
                    }//end try catch

                    do {

                        System.out.println(record);

                        try {
                            record = (String) ois.readObject();
                        } catch (IOException e) {
                            System.out.println("Error, IO exception when receiving from server");
                            e.printStackTrace();
                        } catch (ClassNotFoundException e) {
                            System.out.println("Error, class not found exception when receiving from server");
                            e.printStackTrace();
                        }//end try catch

                    } while (record != null);

                    run = false;
                } //end if-else





                //once received message, e
                // it loop with a break; or return; statement
            }
            //check if not null
        } while (run);

    }

    /**
     * Writes the given array of bytes to a file whose name is given by the fileName argument.
     *
     * @param songBytes the byte array to be written
     * @param fileName  the name of the file to which the bytes will be written
     */
    private void writeByteArrayToFile(byte[] songBytes, String fileName) {
        //TODO: Implement writeByteArrayToFile
        try{
            FileOutputStream fos = new FileOutputStream(fileName);
            fos.write(songBytes);
            fos.close();
        } catch (IOException e) {
            System.out.println("error writing to new file");
            e.printStackTrace();
        }//end try catch

    }//end writeByteArrayToFile
}//end responselistener
