/**
 * T2 - ConcurrentModificationException Diagnosis
 */
public class Task2Analysis {

    /*
     * Q1: CAUSE
     * ConcurrentModificationException occurs when an ArrayList is
     * modified (add/remove) while being iterated. The iterator's
     * internal modCount check detects the change and throws the exception.
     *
     * Q2: PATTERN AT LINE 142
     * filterTransactions() was likely iterating the list and calling
     * list.remove() directly inside the loop:
     *
     *   for (Transaction t : transactions) {
     *       if (someCondition(t)) {
     *           transactions.remove(t); // BUG: modifying during iteration
     *       }
     *   }
     *
     * Q3: MINIMAL FIX
     *   transactions.removeIf(t -> someCondition(t));
     */
}