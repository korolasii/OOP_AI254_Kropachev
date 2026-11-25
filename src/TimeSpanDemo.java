import exceptions.IllegalInputTimeSpanException;
import exceptions.IllegalScaleFactorException;
import exceptions.NegativeTimeSpanException;
import exceptions.TimeSpanOverflowException;

/**
 * Демонстрація роботи класу TimeSpan та його виключень (завдання 1).
 */
public class TimeSpanDemo {

    public static void main(String[] args) {
        TimeSpan span = new TimeSpan(2, 15);
        System.out.println("Initial:          " + span);

        span.add(1, 50);
        System.out.println("add(1, 50):       " + span);

        span.subtract(new TimeSpan(65));
        System.out.println("subtract(65 min): " + span);

        span.scale(2);
        System.out.println("scale(2):         " + span);
        System.out.println("Total hours:      " + span.getTotalHours());
        System.out.println("Total minutes:    " + span.getTotalMinutes());

        System.out.println("\nErrors:");
        run("new TimeSpan(-5)", () -> new TimeSpan(-5));
        run("new TimeSpan(-1, 10)", () -> new TimeSpan(-1, 10));
        run("new TimeSpan(1, 60)", () -> new TimeSpan(1, 60));
        run("add(null)", () -> span.add(null));
        run("subtract(100, 0)", () -> span.subtract(100, 0));
        run("scale(0)", () -> span.scale(0));
        run("scale(-3)", () -> span.scale(-3));
        run("scale(Integer.MAX_VALUE)", () -> span.scale(Integer.MAX_VALUE));

        System.out.println("\nAfter errors:     " + span);
    }

    private static void run(String title, Runnable action) {
        try {
            action.run();
            System.out.println(" - " + title + ": OK");
        } catch (IllegalInputTimeSpanException e) {
            System.out.println(" - " + title + ": illegal input. " + e.getMessage());
        } catch (NegativeTimeSpanException e) {
            System.out.println(" - " + title + ": negative result. " + e.getMessage());
        } catch (IllegalScaleFactorException e) {
            System.out.println(" - " + title + ": illegal factor. " + e.getMessage());
        } catch (TimeSpanOverflowException e) {
            System.out.println(" - " + title + ": overflow. " + e.getMessage());
        }
    }
}
