ALGORITHM: University Printing System Using Mutex Locks

SHARED VARIABLES:
    totalJobsPrinted = 0          // Integer counter of completed jobs
    printerMutex = UNLOCKED       // Mutual exclusion lock for printer & counter

ALGORITHM UserThread(userID):
    FOR jobNumber = 1 TO 2:
        ACQUIRE(printerMutex)

        // --- Critical Section ---
        DISPLAY(userID, " - Job ", jobNumber, " started")

        FOR pageNumber = 1 TO 2:
            DISPLAY(userID, " - Job ", jobNumber, " - Page ", pageNumber)
        END FOR

        totalJobsPrinted = totalJobsPrinted + 1
        DISPLAY("Total jobs printed: ", totalJobsPrinted)
        DISPLAY(userID, " - Job ", jobNumber, " completed")
        // --- End Critical Section ---

        RELEASE(printerMutex)
    END FOR
END ALGORITHM

MAIN PROGRAM:
    // totalJobsPrinted and printerMutex are initialized in SHARED VARIABLES (0, UNLOCKED)

    FOR userID = 1 TO 5:
        CREATE UserThread(userID)
    END FOR

    WAIT FOR ALL THREADS TO COMPLETE

    DISPLAY("Final total jobs printed: ", totalJobsPrinted)   // Expected: 10
END PROGRAM
