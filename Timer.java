public class Timer {
    private long startTimeMillis;
    private long initialTimeMillis;

    public Timer(long initialTimeMillis) {
        // Calculate the initial time in milliseconds from the given hours, minutes, and seconds
        this.initialTimeMillis = initialTimeMillis;
        // Record the start time in milliseconds since the epoch
        this.startTimeMillis = System.currentTimeMillis() - initialTimeMillis;
    }

    public void printElapsedTime() {
        // Calculate elapsed time in milliseconds since the timer started
        long elapsedMillis = (System.currentTimeMillis() - startTimeMillis) - initialTimeMillis;
        // Convert milliseconds to hours, minutes, seconds, and milliseconds
        long hours = (elapsedMillis / 3600000) % 24;
        long minutes = (elapsedMillis / 60000) % 60;
        long seconds = (elapsedMillis / 1000) % 60;
        long millis = elapsedMillis % 1000;

        // Print the elapsed time in HH:mm:ss.S format
        System.out.printf("Total Completion Elapsed Time: %02d:%02d:%02d.%d\n", hours, minutes, seconds, millis);
    }

    public long getElapsedTime() {
        return System.currentTimeMillis() - startTimeMillis;
    }

    public String getTimeString() {
        long elapsedMillis = System.currentTimeMillis() - startTimeMillis;
        // Convert milliseconds to hours, minutes, seconds, and milliseconds
        long hours = (elapsedMillis / 3600000) % 24;
        long minutes = (elapsedMillis / 60000) % 60;
        long seconds = (elapsedMillis / 1000) % 60;
        long millis = elapsedMillis % 1000;

        return String.format("%02d:%02d:%02d.%d", hours, minutes, seconds, millis);
    }
}