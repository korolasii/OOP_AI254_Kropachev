import exceptions.IllegalInputTimeSpanException;
import exceptions.IllegalScaleFactorException;
import exceptions.NegativeTimeSpanException;
import exceptions.TimeSpanOverflowException;

/**
 * Інтервал часу в годинах та хвилинах.
 * <p>
 * Якщо метод викидає виключення, стан об'єкта не змінюється.
 */
public class TimeSpan {

    private static final int MINUTES_IN_HOUR = 60;

    // Інтервал зберігається у хвилинах, значення завжди >= 0
    private int totalMinutes;

    public TimeSpan() {
        this(0);
    }

    public TimeSpan(int minutes) {
        this.totalMinutes = toMinutes(minutes);
    }

    public TimeSpan(int hours, int minutes) {
        this.totalMinutes = toMinutes(hours, minutes);
    }

    public TimeSpan(TimeSpan span) {
        this.totalMinutes = toMinutes(span);
    }

    public int getHours() {
        return totalMinutes / MINUTES_IN_HOUR;
    }

    public int getMinutes() {
        return totalMinutes % MINUTES_IN_HOUR;
    }

    public double getTotalHours() {
        return (double) totalMinutes / MINUTES_IN_HOUR;
    }

    public int getTotalMinutes() {
        return totalMinutes;
    }

    public void add(int minutes) {
        increase(toMinutes(minutes));
    }

    public void add(int hours, int minutes) {
        increase(toMinutes(hours, minutes));
    }

    public void add(TimeSpan span) {
        increase(toMinutes(span));
    }

    public void subtract(int minutes) {
        decrease(toMinutes(minutes));
    }

    public void subtract(int hours, int minutes) {
        decrease(toMinutes(hours, minutes));
    }

    public void subtract(TimeSpan span) {
        decrease(toMinutes(span));
    }

    public void scale(int factor) {
        if (factor <= 0) {
            throw new IllegalScaleFactorException(
                    "Scale factor must be greater than 0, but was " + factor);
        }
        totalMinutes = toIntMinutes((long) totalMinutes * factor);
    }

    @Override
    public String toString() {
        return getHours() + "h " + getMinutes() + "m";
    }

    private void increase(int minutes) {
        totalMinutes = toIntMinutes((long) totalMinutes + minutes);
    }

    private void decrease(int minutes) {
        if (minutes > totalMinutes) {
            throw new NegativeTimeSpanException(
                    "Time span cannot be negative: " + totalMinutes + " min - " + minutes + " min");
        }
        totalMinutes -= minutes;
    }

    private static int toMinutes(int minutes) {
        if (minutes < 0) {
            throw new IllegalInputTimeSpanException(
                    "Minutes cannot be negative, but were " + minutes);
        }
        return minutes;
    }

    private static int toMinutes(int hours, int minutes) {
        if (hours < 0) {
            throw new IllegalInputTimeSpanException(
                    "Hours cannot be negative, but were " + hours);
        }
        if (minutes < 0 || minutes >= MINUTES_IN_HOUR) {
            throw new IllegalInputTimeSpanException(
                    "Minutes must be between 0 and 59, but were " + minutes);
        }
        return toIntMinutes((long) hours * MINUTES_IN_HOUR + minutes);
    }

    private static int toMinutes(TimeSpan span) {
        if (span == null) {
            throw new IllegalInputTimeSpanException("Time span cannot be null");
        }
        return span.totalMinutes;
    }

    private static int toIntMinutes(long minutes) {
        if (minutes > Integer.MAX_VALUE) {
            throw new TimeSpanOverflowException("Time span is too large: " + minutes + " min");
        }
        return (int) minutes;
    }
}
