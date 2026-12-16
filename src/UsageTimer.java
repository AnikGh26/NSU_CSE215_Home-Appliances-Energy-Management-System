import java.util.Timer;
import java.util.TimerTask;

public class UsageTimer {
    private long totalSeconds;
    private boolean running;
    private Timer timer;

    public UsageTimer() {
        this(0);
    }

    public UsageTimer(long savedSeconds) {
        this.totalSeconds = savedSeconds;
        this.running = false;
    }

    public void start() {
        if (!running) {
            running = true;
            timer = new Timer(true);
            TimerTask task = new TimerTask() {
                @Override
                public void run() {
                    totalSeconds++;
                }
            };
            timer.scheduleAtFixedRate(task, 1000, 1000);
        }
    }

    public void stop() {
        if (running && timer != null) {
            timer.cancel();
            running = false;
        }
    }

    public void addSimulatedHours(double hours) {
        totalSeconds += (long) (hours * 3600.0);
    }

    public void setTotalSeconds(long seconds) {
        this.totalSeconds = seconds;
    }

    public void reset() {
        totalSeconds = 0;
    }

    public long getTotalSeconds() {
        return totalSeconds;
    }

    public double getHours() {
        return totalSeconds / 3600.0;
    }

    public boolean isRunning() {
        return running;
    }

    public String getFormattedTime() {
        long hrs = totalSeconds / 3600;
        long mins = (totalSeconds % 3600) / 60;
        long secs = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hrs, mins, secs);
    }
}