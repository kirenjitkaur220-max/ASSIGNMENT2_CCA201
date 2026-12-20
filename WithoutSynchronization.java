// University Printing System - Without Synchronization
// Demonstrates interleaved output and lost updates

public class WithoutSynchronization {

    //TotalJobsPrinted track the number of jobs that have been printed.
    static int totalJobsPrinted = 0;

    //The number of threads (users) is 5.
    static final int USERS = 5;

    //The number of jobs for each thread (user) is 2.
    static final int JOBS_PER_USER = 2;

    //The number of pages for each job is 2.
    static final int PAGES_PER_JOB = 2;

    //Create a new class called UserThread that inherits the Java's built-in Thread class.
    static class UserThread extends Thread {

        /*The variable userID stores the user ID of the particular thread.
        Example: User1, User2, User3, User4, User5*/
        private final String userID;

        //Constructor
        UserThread(String userID) {
            this.userID = userID;
        }

        //@Override is used overriding a method that is inherited from the parent class which is Thread.
        @Override
        public void run() {
            for(int i = 1; i <= JOBS_PER_USER; i++) {
                //Calls the printingJob method where it accepts 2 parameters: userID and i (job number).
                printingJob(userID, i);
            }
        }
    }

    //This method simulates printing of a job executed by the run() method
    static void printingJob(String userID, int jobNumber) {
        try {
            //Display the user ID and the current job number
            System.out.println(userID + " - Job " + jobNumber + " started");

            for(int i = 0; i < PAGES_PER_JOB; i++) {
                System.out.println(userID + " - Job " + jobNumber + " - Page " + (i+1));
                Thread.sleep(50);
            }

            /*Lost update: read, delay and write.
            Happens when multiple threads read and update the shared counter without synchronization. */

            //Store the totalJobsPrinted into a temporary variable called temp.
            int temp = totalJobsPrinted;
            Thread.sleep(50);
            totalJobsPrinted = temp + 1;

            System.out.println(userID + " finished Job " + jobNumber);

        } catch (InterruptedException e) {
            //restore the status of the interruption
            Thread.currentThread().interrupt();
            System.out.println("Interruption occurred!\n");
        }
    }

    public static void main(String[] args) throws InterruptedException{

        //Start executing the main thread.
        System.out.println("=== UNIVERSITY PRINTING SYSTEM WITHOUT SYNCHRONIZATION ===");

        //Creates an array called users with 5 positions.
        UserThread[] users = new UserThread[USERS];

        //Loop through every user to create the UserThread objects.
        for(int i = 0; i < USERS; i++) {
            users[i] = new UserThread("User" + (i + 1));

            //The start() methods start a new thread which executes the run() method.
            users[i].start();
        }

        //join() is used for the main thread to wait for the 5 threads to finish executing.
        for(int i = 0; i < USERS; i++) {
            users[i].join();
        }

        /*Create a variable called expected.
        Calculate the expected number of the jobs that need to be printed.*/
        int expected = USERS * JOBS_PER_USER;
        System.out.println("The expected number of jobs printed are " + expected);

        //Display the actual number of jobs printed stored in totalJobsPrinted variable.
        System.out.println("The actual number of jobs printed are " + totalJobsPrinted);

        /*If the actual number of printed jobs does not match with the expected number,
        it shows that some counter updates may have been lost.*/
        if(expected != totalJobsPrinted) {
            System.out.println("Race condition and lost updates occurred!");
        }
    }
}
