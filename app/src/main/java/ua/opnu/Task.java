package ua.opnu;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;

public class Task {
    public static void main(String[] args) {

    }

    public void removeShorterStrings(List<String> list) {
        // Після видалення на позиції i залишається довший рядок пари,
        // тому наступна пара починається з позиції i + 1
        for (int i = 0; i + 1 < list.size(); i++) {
            if (list.get(i).length() <= list.get(i + 1).length()) {
                list.remove(i);
            } else {
                list.remove(i + 1);
            }
        }
    }

    public void stutter(List<String> list) {
        for (int i = 0; i < list.size(); i += 2) {
            list.add(i, list.get(i));
        }
    }

    public void switchPairs(List<String> list) {
        for (int i = 0; i + 1 < list.size(); i += 2) {
            Collections.swap(list, i, i + 1);
        }
    }

    public void removeDuplicates(List<String> list) {
        // Рухаємось з кінця, щоб видалення не зсувало ще не перевірені елементи
        for (int i = list.size() - 1; i > 0; i--) {
            if (list.get(i).equals(list.get(i - 1))) {
                list.remove(i);
            }
        }
    }

    public void markLength4(List<String> list) {
        // Рухаємось з кінця, щоб не перевіряти щойно додані рядки "****"
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).length() == 4) {
                list.add(i, "****");
            }
        }
    }

    public boolean isPalindrome(Queue<Integer> queue) {
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        int size = queue.size();

        for (int i = 0; i < size; i++) {
            Integer value = queue.remove();
            stack.push(value);
            queue.add(value);
        }

        // Цикл не переривається достроково, щоб черга повернулась у початковий стан
        boolean palindrome = true;
        for (int i = 0; i < size; i++) {
            Integer value = queue.remove();
            if (!value.equals(stack.pop())) {
                palindrome = false;
            }
            queue.add(value);
        }
        return palindrome;
    }

    public void reorder(Queue<Integer> queue) {
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        int size = queue.size();

        // Від'ємні числа переносимо у стек: найменше з них опиниться на вершині
        for (int i = 0; i < size; i++) {
            int value = queue.remove();
            if (value < 0) {
                stack.push(value);
            } else {
                queue.add(value);
            }
        }

        int nonNegativeCount = queue.size();
        moveStackToQueue(stack, queue);
        rotate(queue, nonNegativeCount);
    }

    public void rearrange(Queue<Integer> queue) {
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        int size = queue.size();

        // У черзі залишаються парні числа, непарні переходять у стек
        for (int i = 0; i < size; i++) {
            int value = queue.remove();
            if (value % 2 == 0) {
                queue.add(value);
            } else {
                stack.push(value);
            }
        }

        // Стек змінює порядок непарних чисел на зворотній,
        // тому пропускаємо їх через стек ще раз
        int evenCount = queue.size();
        moveStackToQueue(stack, queue);
        rotate(queue, evenCount);
        for (int i = evenCount; i < size; i++) {
            stack.push(queue.remove());
        }
        moveStackToQueue(stack, queue);
    }

    public int maxLength(Set<String> set) {
        int max = 0;
        for (String value : set) {
            max = Math.max(max, value.length());
        }
        return max;
    }

    public void removeEvenLength(Set<String> set) {
        set.removeIf(value -> value.length() % 2 == 0);
    }

    public int numInCommon(List<Integer> list1, List<Integer> list2) {
        Set<Integer> common = new HashSet<>(list1);
        common.retainAll(new HashSet<>(list2));
        return common.size();
    }

    public boolean isUnique(Map<String, String> map) {
        Set<String> uniqueValues = new HashSet<>(map.values());
        return uniqueValues.size() == map.size();
    }

    public Map<String, Integer> intersect(Map<String, Integer> map1, Map<String, Integer> map2) {
        Map<String, Integer> result = new HashMap<>(map1);
        result.entrySet().retainAll(map2.entrySet());
        return result;
    }

    public Map<String, Integer> reverse(Map<Integer, String> map) {
        Map<String, Integer> result = new HashMap<>();
        for (Map.Entry<Integer, String> entry : map.entrySet()) {
            result.put(entry.getValue(), entry.getKey());
        }
        return result;
    }

    public int rarest(Map<String, Integer> map) {
        if (map.isEmpty()) {
            throw new IllegalArgumentException("Відображення не повинно бути пустим");
        }

        // TreeMap впорядковує значення за зростанням,
        // тому за однакової частоти буде обрано найменше
        Map<Integer, Integer> counts = new TreeMap<>();
        for (Integer value : map.values()) {
            counts.merge(value, 1, Integer::sum);
        }

        int rarest = 0;
        int minCount = Integer.MAX_VALUE;
        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            if (entry.getValue() < minCount) {
                minCount = entry.getValue();
                rarest = entry.getKey();
            }
        }
        return rarest;
    }

    public int maxOccurrences(List<Integer> list) {
        Map<Integer, Integer> counts = new HashMap<>();
        int max = 0;
        for (Integer value : list) {
            max = Math.max(max, counts.merge(value, 1, Integer::sum));
        }
        return max;
    }

    /** Переносить всі елементи стеку в кінець черги, починаючи з вершини. */
    private void moveStackToQueue(ArrayDeque<Integer> stack, Queue<Integer> queue) {
        while (!stack.isEmpty()) {
            queue.add(stack.pop());
        }
    }

    /** Переносить перші {@code count} елементів черги в її кінець. */
    private void rotate(Queue<Integer> queue, int count) {
        for (int i = 0; i < count; i++) {
            queue.add(queue.remove());
        }
    }

}
