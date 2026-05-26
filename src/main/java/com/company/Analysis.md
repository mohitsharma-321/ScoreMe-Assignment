# ANALYSIS.md- Task 2: ConcurrentModificationException

---

## Q1- What is the exact cause of ConcurrentModificationException in Java?

Java's collection iterators are fail-fast. Internally every mutable collection like Arraylist which maintains a field called modCount that is incremented on every structural modification like add,remove clear.

The exception is thrown whenever the backing collection is structurally modified after the iterator was created either by Same thread modification or Cross thread modification.

---

## Q2- What code pattern at line 142 most likely triggered this error?

The most common pattern is removing from a list while iterating it with a for-each:

 The call to transactions.remove(tx) increments modCount but does not update the iterator "expectedModCount". On the next iterator.next() the mismatch is detected and the exception is thrown.

---

## Q3- Minimal code change (one or two lines) that resolves this safely

### Using removeIf()

transactions.removeIf(tx -> shouldFilter(tx));


removeIf() uses a single internal iterator pass and updates modCount consistently, no ConcurrentModificationException is possible.

---
