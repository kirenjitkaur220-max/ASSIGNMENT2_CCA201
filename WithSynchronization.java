// University Printing System - With Synchronization (Mutex Lock)
// A lock protects the printer and the shared counter.

import java.util.concurrent.locks.ReentrantLock;

public class WithSynchronization {

    //TotalJobsPrinted track the number of jobs that have been printed (SHARED variable).
    static int totalJobsPrinted = 0;

    //The number of threads (users) is 5.
    static final int USERS = 5;

    //The number of jobs for each thread (user) is 2.
    static final int JOBS_PER_USER = 2;

    //The number of pages for each job is 2.
    static final int PAGES_PER_JOB = 2;

    /*The MUTEX LOCK analogy: The printer room has only one key. Whoever holds the key
                              can use the printer. Everyone else must wait outside.
      "static final" means all users share the same single block. */
    static final ReentrantLock printerLock = new ReentrantLock();

    /* Class: UserThread that inherits the Java's built-in Thread class.*/
    static class UserThread extends Thread{

        /*The variable userID stores the user ID of the particular thread.
        Example: User1, User2, User3, User4, User5 */
        private final String userID;

        //Constructor
        UserThread(String userID){
            this.userID = userID;
        }

        //@Override is used overriding a method that is inherited from the parent class which is Thread.
        @Override
        public void run(){
            for(int i=1; i<=JOBS_PER_USER; i++)
            {
                //Calls the printingJob method where it accepts 2 parameters: userID and i (job number).
                printingJob(userID, i);
            }
        }
    }

    //printingJob(): Simulates printing of a job executed by the run() method
    static void printingJob(String userID, int jobNumber){

        /* Lock() makes this thread wait here if another user is
        already printing. Only one thread can pass this line at a time.*/
        printerLock.lock();

        try{
            /* ==Only one thread can be here at a time== */

            //Display the user ID and the current job number
            System.out.println(userID + " - Job " + jobNumber + " started");

            /* Because we hold the lock, all pages of this job print together.
               No other user's pages can be mixed in between (fixes interleaved output).*/
            for(int i=0; i<PAGES_PER_JOB; i++)
            {
                System.out.println(userID + " - Job " + jobNumber + " - Page" + (i+1));
                Thread.sleep(50);
            }

            /*Read, delay and write on the shared counter.
              This was the lost update problem before. Now it is safe, because no other thread
              can read or change totalJobsPrinted while we are inside the lock.*/

            //Store the totalJobsPrinted into a temporary variable called temp.
            int temp = totalJobsPrinted;
            Thread.sleep(50);
            totalJobsPrinted = temp + 1;

            System.out.println(userID + " finished Job " + jobNumber);
        }
        catch(InterruptedException e){
            //restore the status of the interruption
            Thread.currentThread().interrupt();
            System.out.println("Interruption occurred!\n");
        }
        finally{
            /* "finally" always runs, even if an error happens,
              so the lock is never stuck forever (this prevents deadlock).*/
            printerLock.unlock();
        }
    }
    public static void main(String[] args) throws InterruptedException{

        //Start executing the main thread.
        System.out.println("=== UNIVERSITY PRINTING SYSTEM WITH SYNCHRONIZATION (MUTEX LOCK) ===");

        //Creates an array called users with 5 positions.
        UserThread[] users = new UserThread[USERS];

        //Loop through every user to create the UserThread objects.
        for(int i=0; i<USERS; i++)
        {
            users[i] = new UserThread("User" + (i+1));

            //start(): start a new thread which executes the run() method.
            users[i].start();
        }

        //join(): Used for the main thread to wait for the 5 threads to finish executing.
        for(int i=0; i<USERS; i++)
        {
            users[i].join();
        }

        /* Create a variable called expected.
           Calculate the expected number of the jobs that need to be printed.*/
        int expected = USERS * JOBS_PER_USER;
        System.out.println("The expected number of jobs printed are " + expected);

        //Display the actual number of jobs printed stored in totalJobsPrinted variable.
        System.out.println("The expected number of jobs printed are " + totalJobsPrinted);

        /* If the actual number matches the expected number, the lock worked:
           no updates were lost and no pages were mixed up.*/
        if(expected == totalJobsPrinted)
        {
            System.out.println("No race condition. All updates are correct!");
        }
        else
        {
            System.out.println("Race condition and lost updates occurred!");
        }
    }
}
