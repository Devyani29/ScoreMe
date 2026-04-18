# T1 - Bug Analysis: getOverdueLoans()

## Bug 1 — NullPointerException on result.add()
**Line:** `List<LoanAccount> result = null;`
**Problem:** result was initialized to null. Calling result.add()
immediately throws NPE.
**Fix:** Initialize as `new ArrayList<>()`

## Bug 2 — Null accounts list not guarded
**Problem:** If a null list is passed in, the for-each loop
throws NPE.
**Fix:** Added null check before the loop, return empty list.

## Bug 3 — dueDate null not handled
**Line:** `account.getDueDate().before(new Date())`
**Problem:** Comments state dueDate MAY be null for restructured
accounts. Calling .before() on null throws NPE.
**Fix:** Added null check: `account.getDueDate() != null &&`

## Bug 4 — Wrong balance comparison excludes zero
**Line:** `account.getOutstandingBalance() > 0`
**Problem:** Accounts with exactly zero outstanding balance are
incorrectly excluded from overdue list.
**Fix:** Changed to `>= 0`

# T2 - Diagnose: ConcurrentModificationException

## Q1: What is the exact cause?
ConcurrentModificationException is thrown when a collection
(ArrayList) is modified while it is being iterated using a
for-each loop or iterator. Java's ArrayList iterator checks
a modCount (modification count) internally — if the list is
modified (add/remove) during iteration, the count changes and
the iterator throws this exception immediately.

## Q2: What code pattern at line 142 triggered this?
The filterTransactions() method was most likely doing something
like this:

    for (Transaction t : transactions) {
        if (someCondition(t)) {
            transactions.remove(t);  // ← modifying list while iterating!
        }
    }

Removing (or adding) directly to the same list being iterated
is the classic trigger for this exception. It happens
intermittently at peak load because multiple threads may also
be accessing the same list simultaneously.

## Q3: Minimal fix (one or two lines)

Use removeIf() 

    transactions.removeIf(t -> someCondition(t));

If multi-threaded, use CopyOnWriteArrayList:

    List<Transaction> transactions = new CopyOnWriteArrayList<>();

# T3 - Thread-safety in BankStatementBatchProcessor

## Bug
`processedCount` was a plain `int`. With 10 threads running,
two threads can read the same value at the same time, both
add 1, and write back the same number — so increments get lost.

## Fix
Changed `int` to `AtomicInteger`. It guarantees that
incrementAndGet() is one unbreakable operation — no thread
can interfere in the middle of it.

## What I changed
- `private int processedCount` → `private AtomicInteger processedCount`
- `processedCount++` → `processedCount.incrementAndGet()`
- `return processedCount` → `return processedCount.get()`


# T4 - Connection Leak in ReportDAO

## Bug
conn, ps, and rs were opened but never closed.
If an exception occurred, or even in normal flow,
all 3 resources leaked. After ~6 hours under load,
the connection pool had no connections left → app hangs.
The original `return entries` at the end returned
before ever closing anything. There was no finally
block either, so resources were never released.

## Fix
Wrapped conn and ps in try-with-resources block.
Wrapped rs in a nested try-with-resources.
Java automatically closes them in correct order:
ResultSet → PreparedStatement → Connection.
This happens even if an exception is thrown midway.
