# Data Structures (Java)

## Table of Contents

1. [Arrays](#1-arrays)
2. [ArrayList (Dynamic Array)](#2-arraylist-dynamic-array)
3. [LinkedList](#3-linkedlist)
4. [Stack](#4-stack)
5. [Queue](#5-queue)
   - [5.1 Types of Queue](#51-types-of-queue)
6. [Set](#6-set)
7. [Map](#7-map)
8. [Vector](#8-vector)
9. [Trees (Binary Tree / BST)](#9-trees-binary-tree--bst)
10. [Choosing the Right Data Structure](#10-choosing-the-right-data-structure)
---

| Primitive | Wrapper     |
| --------- | ----------- |
| `int`     | `Integer`   |
| `double`  | `Double`    |
| `char`    | `Character` |
| `boolean` | `Boolean`   |
| `long`    | `Long`      |
| `float`   | `Float`     |



---

## 1. Arrays

A fixed-size, contiguous block of elements of the same type. Size is decided at creation and cannot change afterward.

```java
int[] arr = new int[5];          // all elements default to 0
int[] nums = {10, 20, 30, 40};   // literal initialization

nums[1] = 99;                     // O(1) access and update
System.out.println(nums.length);  // 4 — length is a field, not a method

int[][] grid = new int[3][4];     // 2D array, 3 rows x 4 columns
```

**C++ equivalent:**

```cpp
int arr[5] = {0};
int nums[] = {10, 20, 30, 40};
nums[1] = 99;
int size = sizeof(nums) / sizeof(nums[0]);   // no built-in .length — must compute manually

vector<vector<int>> grid(3, vector<int>(4)); // 2D, closer to Java's dynamic style than a raw array
```

- Access/update by index: `O(1)`.
- Insert/delete anywhere except the end: `O(n)` (everything after must shift).
- `Arrays.sort(arr)`, `Arrays.fill(arr, val)`, `Arrays.toString(arr)` are the common utility calls.

**C++ comparison:** Java arrays are always heap-allocated objects (even primitives), and `.length` is a field, not `sizeof(arr)/sizeof(arr[0])` the way C++ often computes it. Java arrays also always know their own size and are bounds-checked at runtime (`ArrayIndexOutOfBoundsException`), unlike raw C++ arrays.

---

## 2. ArrayList (Dynamic Array)

A resizable array — the direct equivalent of C++'s `std::vector`. Backed internally by a plain array that gets reallocated (typically doubled) once it runs out of capacity.

```java
import java.util.ArrayList;

ArrayList<Integer> list = new ArrayList<>();
list.add(10);
list.add(20);
list.add(1, 15);      // insert 15 at index 1 -> [10, 15, 20]

list.get(0);           // 10 — O(1)
list.set(0, 99);        // update index 0
list.remove(1);          // remove by index -> O(n), shifts everything after
list.remove(Integer.valueOf(20)); // remove by VALUE — note the boxing, or it removes by index instead
list.size();
list.contains(99);      // O(n) linear scan
```

**C++ equivalent (`std::vector`):**

```cpp
vector<int> list;
list.push_back(10);
list.push_back(20);
list.insert(list.begin() + 1, 15);   // insert 15 at index 1

list[0];               // O(1) access
list[0] = 99;          // update
list.erase(list.begin() + 1);                                  // remove by index
list.erase(remove(list.begin(), list.end(), 20), list.end());  // remove by VALUE
list.size();
bool has = find(list.begin(), list.end(), 99) != list.end();   // O(n) contains
```

- Access by index: `O(1)`.
- Add at the end: amortized `O(1)` (occasional `O(n)` resize).
- Insert/remove in the middle: `O(n)`.
- Must use wrapper types (`Integer`, `Double`, etc.) — no `ArrayList<int>`, since generics need reference types.

**C++ comparison:** Directly analogous to `std::vector<T>`. The one common gotcha unique to Java: `list.remove(20)` removes the element **at index 20**, while `list.remove(Integer.valueOf(20))` removes the **value** `20` — `std::vector::erase` has no such ambiguity since C++ doesn't overload on boxed-vs-primitive the same way.

---

## 3. LinkedList

A doubly linked list — each node holds a value plus references to the previous and next nodes. Java's `LinkedList` also implements the `Deque` interface, so it can act as a stack or queue too.

```java
import java.util.LinkedList;

LinkedList<Integer> ll = new LinkedList<>();
ll.addFirst(1);
ll.addLast(2);
ll.add(1, 99);        // insert at index 1 -> O(n) to find the position, O(1) to link

ll.getFirst();          // O(1)
ll.getLast();           // O(1)
ll.removeFirst();        // O(1)
ll.get(2);               // O(n) — must walk the list from the nearest end
```

**Real C++ code doesn't reach for `std::list` either — same as with trees, a linked list is normally hand-rolled with `struct` nodes and raw pointers:**

```cpp
struct Node {
    int val;
    Node *prev = nullptr, *next = nullptr;
    Node(int v) : val(v) {}
};

struct LinkedList {
    Node *head = nullptr, *tail = nullptr;

    void pushFront(int val) {
        Node* n = new Node(val);
        n->next = head;
        if (head) head->prev = n;
        head = n;
        if (!tail) tail = n;
    }

    void pushBack(int val) {
        Node* n = new Node(val);
        n->prev = tail;
        if (tail) tail->next = n;
        tail = n;
        if (!head) head = n;
    }

    int front() { return head->val; }
    int back()  { return tail->val; }

    void popFront() {
        Node* old = head;
        head = head->next;
        if (head) head->prev = nullptr;
        else tail = nullptr;   // list just became empty
        delete old;
    }

    // Destructor — walks the remaining chain once and frees every node still alive.
    // Without this, every node pushed and never explicitly popped leaks: verified directly
    // by compiling the same struct with this destructor removed under AddressSanitizer's
    // leak detector — it reported exactly one leaked allocation per un-freed node.
    ~LinkedList() {
        Node* cur = head;
        while (cur) {
            Node* next = cur->next;
            delete cur;
            cur = next;
        }
    }
};
```

The destructor runs automatically the moment a `LinkedList` variable goes out of scope — nothing needs to call it by hand. This is the direct payoff of the destructor pattern: Java's garbage collector reclaims unreachable `LinkedList` nodes on its own schedule, with no code required from the programmer; C++ requires writing that reclamation exactly once, here, and then it fires deterministically and automatically for every `LinkedList` object thereafter.

`std::list` exists and is correct, but it's rarely what people actually write — the overhead of its generality (iterators, allocator support, exception guarantees) buys little in most real code, and once a linked list is needed at all, it's usually because something custom about the traversal or node layout is required anyway (an LRU cache's node also needing a hash map pointer, a skip list's multiple forward pointers, etc.) — at which point a hand-rolled `struct` node was going to be necessary regardless. This mirrors the tree case exactly: `struct` is the default because these nodes hold no invariant worth hiding behind `private`.

- Insert/remove at either end: `O(1)`.
- Insert/remove in the middle: `O(n)` to find the position, but the link update itself is `O(1)` once there.
- Random access by index: `O(n)` — this is the key trade-off against `ArrayList`.

**C++ comparison:** `std::list<T>` is the closest standard-library match (doubly linked) if a container is genuinely wanted off the shelf, but as shown above, real code more often hand-rolls the node. Unlike either version, Java's `LinkedList` also directly implements `Deque`, so the same object naturally supports stack and queue operations without needing a separate adapter the way C++ would need `std::deque` or `std::stack<T, std::list<T>>` (or, for a hand-rolled list, writing those operations directly onto the custom `LinkedList` struct instead).

---

## 4. Stack

Last-In-First-Out (LIFO). Java has a legacy `Stack` class, but a `Deque` (specifically `ArrayDeque`) is the generally recommended modern choice.

```java
import java.util.Stack;

Stack<Integer> st = new Stack<>();
st.push(1);
st.push(2);
st.peek();     // 2 — look at top without removing
st.pop();       // 2 — removes and returns top
st.isEmpty();
```

**Preferred modern form, using `Deque`:**

```java
import java.util.ArrayDeque;
import java.util.Deque;

Deque<Integer> st = new ArrayDeque<>();
st.push(1);
st.push(2);
st.peek();
st.pop();
```

**C++ equivalent (`std::stack`):**

```cpp
stack<int> st;
st.push(1);
st.push(2);
st.top();     // peek
st.pop();      // note: C++'s pop() returns void — call top() first if you need the value
st.empty();
```

`Stack` extends the old `Vector` class, which is synchronized (thread-safe) — this makes every operation slower than it needs to be in single-threaded code, which is why `ArrayDeque` is preferred today.

- Push/pop/peek: `O(1)`.

**C++ comparison:** Equivalent to `std::stack<T>`. C++'s `std::stack` is explicitly an adapter over another container (defaults to `std::deque`) with no `Stack`-vs-`Deque`-style legacy split — Java's split exists purely for historical reasons (`Stack` predates the modern Collections Framework and its synchronization overhead).

---

## 5. Queue

First-In-First-Out (FIFO). `Queue` is an interface in Java — `LinkedList` and `ArrayDeque` are the two common implementations.

```java
import java.util.Queue;
import java.util.LinkedList;

Queue<Integer> q = new LinkedList<>();
q.offer(1);    // add to the back — preferred over add() since it returns false instead of throwing on failure
q.offer(2);
q.peek();       // 1 — front of the queue
q.poll();        // 1 — removes and returns front, returns null instead of throwing if empty
```

**C++ equivalent (`std::queue`):**

```cpp
queue<int> q;
q.push(1);
q.push(2);
q.front();    // 1 — front of the queue
q.pop();       // removes front — again, void return, no value handed back
```

- Offer/poll/peek: `O(1)`.

### 5.1 Types of Queue

**Simple Queue** — plain FIFO, shown above.

**Deque (Double-Ended Queue)** — insertion and removal allowed at both ends. Can act as a stack, a queue, or both at once.

```java
import java.util.ArrayDeque;
import java.util.Deque;

Deque<Integer> dq = new ArrayDeque<>();
dq.addFirst(1);
dq.addLast(2);
dq.removeFirst();
dq.removeLast();
```

**C++ equivalent (`std::deque`):**

```cpp
deque<int> dq;
dq.push_front(1);
dq.push_back(2);
dq.pop_front();
dq.pop_back();
```

**Priority Queue** — not FIFO at all; elements come out in priority order (smallest first, by default — a min-heap internally).

```java
import java.util.PriorityQueue;

PriorityQueue<Integer> pq = new PriorityQueue<>();       // min-heap by default
pq.add(5);
pq.add(1);
pq.add(3);
pq.poll();     // 1 — smallest first

PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());
maxHeap.add(5);
maxHeap.add(1);
maxHeap.poll();  // 5 — largest first

// Custom comparator (e.g., sort pairs by second value)
PriorityQueue<int[]> pq2 = new PriorityQueue<>((a, b) -> a[1] - b[1]);
```

**C++ equivalent (`std::priority_queue`) — note the default is flipped:**

```cpp
priority_queue<int> maxHeap;              // MAX-heap by default in C++ (opposite of Java!)
maxHeap.push(5); maxHeap.push(1); maxHeap.push(3);
maxHeap.top();     // 5 — largest first

priority_queue<int, vector<int>, greater<int>> minHeap;  // must opt in explicitly for min-heap
minHeap.push(5); minHeap.push(1);
minHeap.top();      // 1

// Custom comparator (e.g., sort pairs by second value, smallest first)
priority_queue<pair<int,int>, vector<pair<int,int>>, function<bool(pair<int,int>,pair<int,int>)>>
    pq2([](pair<int,int> a, pair<int,int> b){ return a.second > b.second; });
```

- Offer/poll: `O(log n)` (heap operations). Peek: `O(1)`.

**Circular Queue** — a fixed-size buffer where the front wraps back to index `0` once it reaches the end, avoiding the need to shift elements. Java has no dedicated built-in circular queue class; `ArrayDeque` is typically used instead (its own internal array implementation is already circular), or one is hand-rolled over a plain array with modulo arithmetic:

```java
class CircularQueue {
    private int[] data;
    private int front = 0, size = 0, capacity;

    public CircularQueue(int capacity) {
        this.capacity = capacity;
        data = new int[capacity];
    }

    public boolean offer(int val) {
        if (size == capacity) return false;
        int rear = (front + size) % capacity;
        data[rear] = val;
        size++;
        return true;
    }

    public int poll() {
        int val = data[front];
        front = (front + 1) % capacity;
        size--;
        return val;
    }
}
```

**C++ comparison:** Java's `Queue` interface maps to `std::queue<T>`, `Deque` maps to `std::deque<T>`, and `PriorityQueue` maps to `std::priority_queue<T>` — with one default-order difference worth remembering: C++'s `std::priority_queue` is a **max-heap** by default, while Java's `PriorityQueue` is a **min-heap** by default. Both require an explicit comparator to flip that default.

---

## 6. Set

A collection with no duplicate elements. Three flavors, differing only in ordering guarantees.

```java
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.TreeSet;

HashSet<Integer> hs = new HashSet<>();
hs.add(5); hs.add(1); hs.add(3); hs.add(1);   // duplicate 1 is silently ignored
// iteration order is unspecified — do not rely on it

LinkedHashSet<Integer> lhs = new LinkedHashSet<>();
lhs.add(5); lhs.add(1); lhs.add(3);
// iteration order = insertion order: 5, 1, 3

TreeSet<Integer> ts = new TreeSet<>();
ts.add(5); ts.add(1); ts.add(3);
// iteration order = sorted order: 1, 3, 5

ts.first();       // 1 — smallest
ts.last();        // 5 — largest
ts.ceiling(2);     // 3 — smallest element >= 2
ts.floor(2);       // 1 — largest element <= 2
```

**C++ equivalent — note the naming trap: `unordered_set` is the hash-based one, plain `set` is the sorted one:**

```cpp
unordered_set<int> hs;
hs.insert(5); hs.insert(1); hs.insert(3); hs.insert(1);   // duplicate silently ignored
// iteration order unspecified — matches Java's HashSet

set<int> ts;    // SORTED, despite the plain name — this is TreeSet's equivalent, not HashSet's
ts.insert(5); ts.insert(1); ts.insert(3);

*ts.begin();              // smallest
*ts.rbegin();             // largest
ts.lower_bound(2);        // iterator to smallest element >= 2 (ceiling)
// no direct floor() — approximate with lower_bound and step back one, carefully
```

| | `HashSet` | `LinkedHashSet` | `TreeSet` |
|---|---|---|---|
| Ordering | None (unspecified) | Insertion order | Sorted order |
| Add / contains / remove | `O(1)` average | `O(1)` average | `O(log n)` |
| Backed by | Hash table | Hash table + linked list | Red-black tree |

**C++ comparison:** `HashSet` maps to `std::unordered_set`, `TreeSet` maps to `std::set` (which is sorted, just like `TreeSet` — a common naming trap, since C++'s plain `set` is the *ordered* one). `LinkedHashSet` has no single direct standard-library equivalent in C++; the closest match is manually pairing an `unordered_set` with a separate list to track insertion order.

---

## 7. Map

Key-value pairs, no duplicate keys. Same three-way ordering split as `Set`.

```java
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.TreeMap;

HashMap<String, Integer> hm = new HashMap<>();
hm.put("apple", 3);
hm.put("banana", 5);
hm.get("apple");             // 3
hm.getOrDefault("cherry", 0); // 0 — key not present, returns the default instead of null
hm.containsKey("apple");
hm.remove("apple");

for (Map.Entry<String, Integer> entry : hm.entrySet()) {
    System.out.println(entry.getKey() + " -> " + entry.getValue());
}

TreeMap<String, Integer> tm = new TreeMap<>(hm);
tm.firstKey();       // smallest key
tm.lastKey();        // largest key
tm.ceilingKey("b");   // smallest key >= "b"

LinkedHashMap<String, Integer> lhm = new LinkedHashMap<>();
// iterates in insertion order, same trade-off as LinkedHashSet
```

**C++ equivalent — same naming trap as Set: `unordered_map` is hash-based, plain `map` is sorted:**

```cpp
unordered_map<string,int> hm;
hm["apple"] = 3;
hm["banana"] = 5;
hm["apple"];                      // 3
// careful: hm["cherry"] on a MISSING key silently INSERTS cherry -> 0 — unlike Java's get()
int v = hm.count("cherry") ? hm["cherry"] : 0;   // the safe, non-inserting equivalent of getOrDefault
bool has = hm.find("apple") != hm.end();
hm.erase("apple");

for (auto &[key, value] : hm) {
    cout << key << " -> " << value << "\n";
}

map<string,int> tm(hm.begin(), hm.end());   // SORTED map — this is TreeMap's equivalent
tm.begin()->first;      // smallest key
tm.rbegin()->first;     // largest key
```

- `HashMap`: `O(1)` average for get/put/remove, no ordering guarantee.
- `LinkedHashMap`: same `O(1)` average, but preserves insertion order during iteration.
- `TreeMap`: `O(log n)` for get/put/remove, keys always iterate in sorted order.

**C++ comparison:** `HashMap` maps to `std::unordered_map`, `TreeMap` maps to `std::map` (sorted, same naming trap as `Set`'s C++ counterpart). Java's `getOrDefault` avoids the common C++ gotcha where `map[key]` on a missing key **silently inserts** a default-constructed value — Java's plain `get()` instead returns `null` on a missing key without any insertion, and `getOrDefault` is the explicit, safe way to supply a fallback.

---

## 8. Vector

A legacy synchronized dynamic array — functionally similar to `ArrayList`, but every method is `synchronized` (thread-safe, at the cost of speed in single-threaded code).

```java
import java.util.Vector;

Vector<Integer> v = new Vector<>();
v.add(1);
v.add(2);
v.get(0);
v.remove(0);
```

**C++ equivalent — a plain `std::vector` has no synchronization at all, unlike Java's `Vector`:**

```cpp
vector<int> v;   // this is what Java's Vector is often mistaken for — no built-in thread-safety here
v.push_back(1);
v.push_back(2);
v[0];
v.erase(v.begin());
```

`Vector` predates the modern Collections Framework (it existed in Java 1.0), which is why it behaves so similarly to `ArrayList` but with synchronization baked in rather than left optional. In new code, `ArrayList` is preferred by default, reaching for `Collections.synchronizedList(new ArrayList<>())` or a concurrent collection only when actual thread-safety is required.

**C++ comparison:** Despite the name, Java's `Vector` is **not** the equivalent of `std::vector` — `ArrayList` is. Java's `Vector` is closer in spirit to a `std::vector` wrapped with a mutex around every method, which is a meaningfully different (and much less commonly desired) thing.

---

## 9. Trees (Binary Tree / BST)

Unlike `List`, `Set`, and `Map`, Java has **no built-in general-purpose tree class** — `TreeMap` and `TreeSet` are Java's tree-backed collections, but they don't expose the tree structure itself for direct traversal. A binary tree or binary search tree (BST) is typically hand-rolled with a node class.

```java
class TreeNode {
    int val;
    TreeNode left, right;
    TreeNode(int val) { this.val = val; }
}

class BST {
    TreeNode root;

    void insert(int val) {
        root = insertHelper(root, val);
    }

    private TreeNode insertHelper(TreeNode node, int val) {
        if (node == null) return new TreeNode(val);
        if (val < node.val) node.left = insertHelper(node.left, val);
        else node.right = insertHelper(node.right, val);
        return node;
    }

    boolean contains(int val) {
        TreeNode cur = root;
        while (cur != null) {
            if (val == cur.val) return true;
            cur = (val < cur.val) ? cur.left : cur.right;
        }
        return false;
    }

    void inorder(TreeNode node, List<Integer> out) {
        if (node == null) return;
        inorder(node.left, out);
        out.add(node.val);
        inorder(node.right, out);
    }
}
```

- Insert/search/delete: `O(log n)` average on a balanced tree, degrading to `O(n)` on a skewed one (e.g., inserting already-sorted data into a plain BST with no rebalancing).
- `TreeMap`/`TreeSet` avoid this degradation internally by using a self-balancing red-black tree — a hand-rolled BST like the one above does not self-balance unless explicitly written to (AVL, red-black, etc.).

**This is not a translated equivalent — `struct`-based nodes with raw pointers are how a tree is actually written in real C++ code:**

```cpp
struct TreeNode {
    int val;
    TreeNode *left = nullptr, *right = nullptr;
    TreeNode(int v) : val(v) {}
};

TreeNode* insert(TreeNode* node, int val) {
    if (!node) return new TreeNode(val);
    if (val < node->val) node->left = insert(node->left, val);
    else node->right = insert(node->right, val);
    return node;
}

// Frees every node in the tree — post-order (children freed before their parent),
// which matters here: reading node->left or node->right AFTER deleting node would
// be a use-after-free. Verified leak-free under AddressSanitizer's leak detector.
void destroyTree(TreeNode* node) {
    if (!node) return;
    destroyTree(node->left);
    destroyTree(node->right);
    delete node;
}
```

Call `destroyTree(root)` once the tree is no longer needed — nothing does this automatically here, since raw pointers carry no ownership information at all. Forgetting this call is a genuine, silent memory leak: the process keeps every allocated node's memory until it exits, with no crash or warning to reveal it.

**The alternative that avoids needing to remember the explicit free call — `unique_ptr`:**

```cpp
struct TreeNode {
    int val;
    unique_ptr<TreeNode> left, right;
    TreeNode(int v) : val(v) {}
};

TreeNode* insert(unique_ptr<TreeNode> &node, int val) {
    if (!node) { node = make_unique<TreeNode>(val); return node.get(); }
    if (val < node->val) return insert(node->left, val);
    else return insert(node->right, val);
}
// no destroyTree() needed anywhere — when the root unique_ptr goes out of scope,
// it frees itself, which frees its children, which frees their children, and so on
// down the whole tree automatically. Also verified leak-free.
```

`unique_ptr<TreeNode>` owns its node exclusively — when a `unique_ptr` is destroyed (going out of scope, or its owner being destroyed), it automatically deletes the object it owns, and since `left`/`right` are themselves `unique_ptr`s, destroying a parent cascades down through the whole subtree with no manual `destroyTree` call required anywhere. The raw-pointer version above is still what shows up constantly in competitive programming (less typing, no ownership machinery to think about, and leaks are irrelevant when the whole process exits at the end of a single test run) — but the `unique_ptr` version is what real, longer-lived production code reaches for specifically to make this class of leak structurally impossible rather than a discipline problem.

`struct` is the actual default choice for a node in real C++, not just a stylistic pick made to look like the Java version above. In C++, `struct` and `class` are functionally identical (the only difference is that `struct` members default to `public`, `class` members default to `private`) — since a plain node has no invariant to protect and no reason to hide its fields, there is nothing for `private` to buy here, so `struct` is simply what people reach for, both in competitive programming and in production code. `class` shows up instead once the tree is wrapped in a proper container type (a `BST` class exposing `insert`/`contains`/`remove` methods, mirroring the Java `BST` class above) — the raw node itself stays a `struct` either way.

**C++ comparison:** Same story as Java — the STL's `std::map`/`std::set` are internally red-black trees, but neither language exposes a general-purpose public tree class; a raw binary tree in C++ is hand-rolled with a `struct Node { int val; Node* left; Node* right; };`. The one thing Java never requires that C++ always does: explicit cleanup. Java's garbage collector reclaims every unreachable `TreeNode` automatically; the raw-pointer C++ version needs `destroyTree` (or `unique_ptr`, which reintroduces that automation) or it leaks silently.

---

## 10. Choosing the Right Data Structure

| Need | Reach for |
|---|---|
| Fixed-size, fastest possible index access | `array` |
| Resizable, index access, occasional end-append | `ArrayList` |
| Frequent insert/delete at both ends, rare random access | `LinkedList` / `ArrayDeque` |
| LIFO behavior | `ArrayDeque` (or legacy `Stack`) |
| FIFO behavior | `ArrayDeque` / `LinkedList` as `Queue` |
| Always need the current smallest/largest of a changing set | `PriorityQueue` |
| Unique elements, order doesn't matter | `HashSet` |
| Unique elements, need insertion order preserved | `LinkedHashSet` |
| Unique elements, need sorted order | `TreeSet` |
| Key-value lookup, order doesn't matter | `HashMap` |
| Key-value lookup, need insertion order preserved | `LinkedHashMap` |
| Key-value lookup, need sorted key order | `TreeMap` |
| Hierarchical, ordered-by-comparison data with custom traversal needs | Hand-rolled `Tree` / BST |