import javax.swing.Timer;

/** Countdown timer built on javax.swing.Timer; ticks once per second on the Swing thread. */
public class TimerManager {

    /** Callback interface for timer events. */
    public interface TimerListener {
        void onSecond(int secondsLeft);
        void onTimeUp();
    }

    private final Timer timer;
    private final TimerListener listener;
    private int remaining;
    private boolean finished = false;

    public TimerManager(int seconds, TimerListener listener) {
        this.remaining = seconds;
        this.listener = listener;
        this.timer = new Timer(1000, e -> tick());
    }

    private void tick() {
        remaining--;
        listener.onSecond(remaining);
        if (remaining <= 0) {
            timer.stop();
            if (!finished) {          // guarantees time-up fires only once
                finished = true;
                listener.onTimeUp();
            }
        }
    }

    public void start() { timer.start(); }
    public void stop() { timer.stop(); }
    public int getRemaining() { return remaining; }
}
