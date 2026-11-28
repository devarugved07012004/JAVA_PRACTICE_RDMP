# Java Collections Framework - Interview Master Notes

## How to Use This Document
- 15 min: Read headings only.
- 30 min: Read summaries + examples.
- 60 min: Read interview Q&A section.

---

# Day 1 - Collections Hierarchy

## Theory
Collections Framework provides standard data structures.

```text
Collection
├─ List
├─ Set
└─ Queue

Map (separate hierarchy)
```

## Example
```java
List<String> names = new ArrayList<>();
Set<String> cities = new HashSet<>();
Map<String,Integer> marks = new HashMap<>();
```

## Interview Question
Q: Is Map part of Collection hierarchy?
A: No. Map is a separate hierarchy.

---

# Day 2 - Generics

## Theory
Generics provide compile-time type safety.

```java
List<String> names = new ArrayList<>();
```

## Bad Example
```java
List list = new ArrayList();
```

## Interview Question
Q: Why use Generics?
A: Type safety, no casting, compile-time validation.

---

# Day 3 - Iteration

## Ways to Iterate
```java
for(String s : list)
```

```java
Iterator<String> it = list.iterator();
```

## Interview Question
Q: When use Iterator?
A: Safe removal while traversing.

---

# Day 4 - LinkedList & Deque

## Theory
LinkedList stores nodes.

```text
prev <- node -> next
```

## Deque Operations
```java
addFirst()
addLast()
pollFirst()
pollLast()
```

## Interview Question
Q: Default List implementation?
A: ArrayList.

---

# Day 5 - Choosing Collection

| Requirement | Collection |
|------------|------------|
| Random Access | ArrayList |
| Front/Back Queue | ArrayDeque |
| Uniqueness | HashSet |
| Fast Lookup | HashMap |

---

# Day 6 - ConcurrentModificationException

## Wrong
```java
for(String s : list){
 list.remove(s);
}
```

## Correct
```java
Iterator<String> it = list.iterator();
while(it.hasNext()){
 if(condition) it.remove();
}
```

Q: Why CME occurs?
A: Collection modified during iteration outside iterator.

---

# Day 7 - Unique Words

## Pattern
```java
Set<String> unique = new LinkedHashSet<>();
```

Reason: Removes duplicates while preserving insertion order.

---

# Day 8 - HashSet

## Theory
Uniqueness depends on:
```java
equals()
hashCode()
```

## Interview Question
Q: Why override both?
A: Hash-based collections use both.

---

# Day 9 - TreeSet & Comparable

## Comparable
```java
class Student implements Comparable<Student>
```

```java
public int compareTo(Student other)
```

Return:
- Negative = before
- Zero = equal
- Positive = after

Q: TreeSet ordering source?
A: Comparable or Comparator.

---

# Day 10 - Comparator

```java
Comparator.comparing(Employee::getSalary)
          .thenComparing(Employee::getName);
```

Q: Comparable vs Comparator?
A:
- Comparable = natural ordering.
- Comparator = external ordering.

---

# Day 11 - HashMap

## Core Methods
```java
put()
get()
containsKey()
entrySet()
getOrDefault()
```

Example:
```java
map.put("Ravi",80);
```

---

# Day 12 - Frequency and Grouping

## Frequency
```java
Map<String,Integer>
```

## Grouping
```java
Map<String,List<Student>>
```

Q: Difference?
A:
- Frequency = count.
- Grouping = collect objects.

---

# Day 13 - TreeMap

Sorted by key.

Methods:
```java
firstKey()
lastKey()
higherKey()
lowerKey()
```

Complexity:
```text
O(log n)
```

---

# Day 14 - LinkedHashMap

Maintains insertion order.

Comparison:
- HashMap -> no guarantee.
- LinkedHashMap -> insertion order.
- TreeMap -> sorted.

---

# Day 15 - Queue

FIFO

```java
Queue<String> q = new ArrayDeque<>();
```

Methods:
```java
offer()
peek()
poll()
```

Example: Ticket Counter.

---

# Day 16 - Stack

LIFO

```java
Deque<String> stack = new ArrayDeque<>();
```

Methods:
```java
push()
pop()
peek()
```

Examples:
- Browser Back
- Undo Feature
- Parentheses Validation

---

# Day 17 - PriorityQueue

Priority instead of arrival order.

Internal structure:
```text
Heap
```

Important:
Iteration is not sorted.
Poll order is sorted by priority.

---

# Day 18 - HashMap Internals

## Flow
```text
Key
 -> hashCode()
 -> Bucket
 -> equals()
 -> Match
```

## Collision
Different keys same bucket.

Resolution:
- Separate Chaining
- Treeification (Java 8+)

---

# Day 19 - ArrayList Internals

## Internally
Array.

When full:
1. Bigger array.
2. Copy elements.
3. Continue.

## Terms
Size = elements.
Capacity = array length.

---

# Day 20 - Immutable Collections

```java
List.of()
Set.of()
Map.of()
```

Modification:
```text
UnsupportedOperationException
```

Difference:
- Immutable = nobody modifies.
- Unmodifiable = view only.

---

# Day 21 - Wildcards

## Unbounded
```java
List<?>
```
Unknown type.

## Upper Bounded
```java
List<? extends Number>
```
Read as Number.

## Lower Bounded
```java
List<? super Integer>
```
Can add Integer.

## PECS
Producer Extends
Consumer Super

---

# Hashing Deep Dive

Hashing converts object into integer hash.

Purpose:
- Fast lookup
- Fast indexing

Good hash function:
- Deterministic
- Fast
- Even distribution

---

# Collision Resolution Techniques

## Separate Chaining
(Java HashMap)

```text
Bucket
 |
 Ravi
 |
 John
```

## Open Addressing
- Linear Probing
- Quadratic Probing
- Double Hashing

---

# Heap Basics

Min Heap:
```text
Parent <= Child
```

PriorityQueue default:
```text
Min Heap
```

---

# Complexity Cheat Sheet

| Structure | Search | Insert |
|-----------|---------|---------|
| ArrayList | O(n) | O(1) amortized |
| LinkedList | O(n) | O(1) ends |
| HashMap | O(1) avg | O(1) avg |
| HashSet | O(1) avg | O(1) avg |
| TreeMap | O(log n) | O(log n) |
| TreeSet | O(log n) | O(log n) |
| PriorityQueue | O(n) contains | O(log n) offer |

---

# Collection Selection Decision Table

Need ordering? -> List
Need uniqueness? -> Set
Need key/value lookup? -> Map
Need FIFO? -> Queue
Need LIFO? -> Stack/Deque
Need priority? -> PriorityQueue
Need sorting? -> TreeSet/TreeMap
Need insertion order? -> LinkedHashMap

---

# Most Asked Interview Questions with Answers

Q: Why is HashMap fast?
A: Uses hashCode to jump to bucket and equals to find object.

Q: Why override hashCode?
A: HashMap and HashSet rely on it.

Q: HashMap vs TreeMap?
A: HashMap O(1), TreeMap O(log n) with sorted keys.

Q: HashSet vs TreeSet?
A: HashSet unique only, TreeSet unique + sorted.

Q: Queue vs Stack?
A: FIFO vs LIFO.

Q: Why PriorityQueue iteration not sorted?
A: Heap guarantees top priority only.

Q: ArrayList vs LinkedList?
A: ArrayList preferred for most cases.

Q: Comparable vs Comparator?
A: Natural order vs multiple orders.

Q: What is collision?
A: Multiple keys mapping to same bucket.

Q: What is PECS?
A: Producer Extends Consumer Super.

---

# Project Patterns Revision

## Contact Book
```java
List<Contact>
Map<String,Contact>
Set<String>
```

## Task Board
```java
PriorityQueue<Task>
```

## Frequency Counter
```java
Map<String,Integer>
```

## Grouping
```java
Map<String,List<Student>>
```

---

# Final Interview Checklist

- Can explain HashMap internals.
- Can explain hashing.
- Can explain collision handling.
- Can compare major collections.
- Can use Comparator and Comparable.
- Can explain PriorityQueue and Heap.
- Can explain PECS.
- Can choose correct collection for a requirement.
