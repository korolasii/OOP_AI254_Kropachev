package ua.opnu;

import java.util.Arrays;
import java.util.function.Predicate;

/**
 * Завдання 4 та 5. Узагальнені методи для роботи з масивами.
 */
public final class ArrayUtils {

    private ArrayUtils() {
    }

    /**
     * Завдання 4. Відбирає елементи масиву, що задовольняють предикат.
     *
     * @param input вхідний масив
     * @param p     предикат
     * @param <T>   тип елементів масиву
     * @return новий масив з відібраними елементами
     */
    @SuppressWarnings("unchecked")
    public static <T> T[] filter(T[] input, Predicate<T> p) {
        T[] result = (T[]) new Object[input.length];

        int counter = 0;
        for (T item : input) {
            if (p.test(item)) {
                result[counter] = item;
                counter++;
            }
        }

        // result насправді має тип Object[], тому копіюємо його в масив того ж типу, що й input.
        // Інакше Integer[] r = filter(...) завершиться з ClassCastException.
        return Arrays.copyOfRange(result, 0, counter, (Class<? extends T[]>) input.getClass());
    }

    /**
     * Завдання 5. Перевіряє, чи входить елемент у масив.
     * Елементи {@code null} у масиві пропускаються, пошук {@code null} завжди повертає {@code false}.
     *
     * @param array   масив
     * @param element шуканий елемент
     * @param <T>     тип елементів масиву
     * @param <V>     тип шуканого елемента: {@code T} або його підклас
     * @return {@code true}, якщо елемент знайдено
     */
    public static <T extends Comparable<T>, V extends T> boolean contains(T[] array, V element) {
        if (element == null) {
            return false;
        }
        for (T item : array) {
            if (item != null && item.compareTo(element) == 0) {
                return true;
            }
        }
        return false;
    }
}
