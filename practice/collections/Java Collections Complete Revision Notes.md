# Java Collections Framework - Complete Interview Revision Notes

## Purpose
30-45 minute revision guide covering Days 1-21.

# 1. Collections Hierarchy
```text
Collection
 ├─ List
 │   ├─ ArrayList
 │   └─ LinkedList
 ├─ Set
 │   ├─ HashSet
 │   ├─ LinkedHashSet
 │   └─ TreeSet
 └─ Queue
     ├─ ArrayDeque
     └─ PriorityQueue

Map (separate hierarchy)
 ├─ HashMap
 ├─ LinkedHashMap
 └─ TreeMap
```

## Rule
- List -> ordered, duplicates allowed
- Set -> unique values
- Queue -> processing order
- Map -> key/value lookup

# 2. Generics
```java
List<String> names = new ArrayList<>();
```
Benefits:
- Type safety
- Compile-time checks
- No casting

Avoid raw types:
```java
List list = new ArrayList();
```

# 3. ArrayList
Internal structure: Dynamic Array

Common methods:
```java
add()
get()
set()
remove()
contains()
size()
```

Complexity:
- get -> O(1)
- add(end) -> Amortized O(1)
- search -> O(n)
- remove middle -> O(n)

## Size vs Capacity
Size = actual elements
Capacity = backing array slots

# 4. LinkedList
Node-based structure.

```text
prev <- node -> next
```

Best use:
- Deque operations
- Front/back insertion and removal

Default List choice remains ArrayList.

# 5. Iterator
```java
Iterator<String> it = list.iterator();
```

Methods:
```java
hasNext()
next()
remove()
```

ConcurrentModificationException occurs when modifying collection during enhanced-for traversal.

# 6. HashSet
Features:
- Unique elements
- No index
- No sorting guarantee

Uses:
```java
hashCode()
equals()
```

# 7. equals and hashCode
hashCode() -> bucket location

equals() -> exact object match

Contract:
If equals() is true, hashCode() must be same.

# 8. TreeSet
Sorted set.

Uses:
- Comparable
or
- Comparator

Complexity:
O(log n)

# 9. Comparable
Natural ordering.

```java
class Student implements Comparable<Student>
```

```java
compareTo()
```

Return:
- negative -> before
- zero -> equal
- positive -> after

# 10. Comparator
External ordering.

```java
Comparator.comparing(Employee::getSalary)
          .thenComparing(Employee::getName)
```

Comparable = one default order
Comparator = multiple sort orders

# 11. HashMap
```java
Map<String,Integer>
```

Methods:
```java
put()
get()
containsKey()
getOrDefault()
entrySet()
```

Average Complexity:
O(1)

# 12. Frequency Maps
```java
Map<String,Integer>
```

Example:
```text
java=3
spring=2
```

# 13. Grouping
```java
Map<String,List<Student>>
```

Counting = How many?
Grouping = Which objects?

# 14. TreeMap
Keys automatically sorted.

Methods:
```java
firstKey()
lastKey()
higherKey()
lowerKey()
subMap()
```

Complexity:
O(log n)

# 15. LinkedHashMap
Maintains insertion order.

Comparison:
- HashMap -> no order guarantee
- LinkedHashMap -> insertion order
- TreeMap -> sorted order

# 16. Queue
FIFO = First In First Out

```java
Queue<String> q = new ArrayDeque<>();
```

Methods:
```java
offer()
peek()
poll()
```

# 17. Stack
LIFO = Last In First Out

```java
Deque<String> stack = new ArrayDeque<>();
```

Methods:
```java
push()
pop()
peek()
```

Applications:
- Browser Back
- Undo
- Balanced Parentheses

# 18. PriorityQueue
Processes by priority.

Internal Structure:
Heap

Important:
Iteration is not sorted.
Only peek() and poll() guarantee priority order.

# 19. HashMap Internals
Flow:
```text
Key
 -> hashCode()
 -> Bucket
 -> equals()
 -> Result
```

Collision:
Two keys map to same bucket.

Java uses:
- Separate Chaining
- Treeification (Java 8+)

# 20. Hashing
Hashing = converting object into integer hash.

Qualities:
- Deterministic
- Fast
- Good distribution

# 21. Collision Resolution
1. Separate Chaining (Java HashMap)
2. Open Addressing
   - Linear Probing
   - Quadratic Probing
   - Double Hashing

# 22. ArrayList Internals
When full:
1. Create bigger array
2. Copy elements
3. Continue insertion

Methods:
```java
ensureCapacity()
trimToSize()
```

# 23. Immutable Collections
```java
List.of()
Set.of()
Map.of()
```

Modification throws:
```text
UnsupportedOperationException
```

# 24. Wildcards
## Unbounded
```java
List<?> 
```
Read as Object.

## Upper Bounded
```java
List<? extends Number>
```
Read safely.
Cannot add.

## Lower Bounded
```java
List<? super Integer>
```
Can add Integer.

PECS:
Producer Extends
Consumer Super

# 25. Collections Utility Methods
```java
Collections.sort()
Collections.reverse()
Collections.shuffle()
Collections.binarySearch()
Collections.min()
Collections.max()
Collections.frequency()
```

# 26. Big-O Cheat Sheet
| Structure | Search | Insert |
|-----------|--------|--------|
| ArrayList | O(n) | O(1) amortized |
| LinkedList | O(n) | O(1) ends |
| HashMap | O(1) avg | O(1) avg |
| HashSet | O(1) avg | O(1) avg |
| TreeMap | O(log n) | O(log n) |
| TreeSet | O(log n) | O(log n) |
| PriorityQueue | O(n) contains | O(log n) offer |

# 27. Collection Selection Guide
Need random access -> ArrayList
Need uniqueness -> HashSet
Need uniqueness + sorting -> TreeSet
Need fast lookup -> HashMap
Need key sorting -> TreeMap
Need insertion order -> LinkedHashMap
Need FIFO -> Queue/ArrayDeque
Need LIFO -> Deque/ArrayDeque
Need priority processing -> PriorityQueue

# 28. Most Asked Interview Questions
1. HashMap vs TreeMap
2. Comparable vs Comparator
3. Why override equals and hashCode?
4. Why PriorityQueue iteration isn't sorted?
5. HashMap collision handling?
6. Queue vs Stack?
7. ArrayList vs LinkedList?
8. HashSet vs TreeSet?
9. PECS rule?
10. Why HashMap lookup is fast?

# 29. Project Patterns
Contact Book:
```java
List<Contact>
Map<String,Contact>
Set<String> tags
```

Task Board:
```java
PriorityQueue<Task>
```

Grouping:
```java
Map<String,List<Student>>
```

Frequency:
```java
Map<String,Integer>
```

# Final Rule
Choose collections based on requirements:
- Ordering?
- Sorting?
- Uniqueness?
- Fast Lookup?
- FIFO?
- LIFO?
- Priority?
