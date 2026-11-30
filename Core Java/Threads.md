# Threads (Java)

## Table of Contents

1. [What are Threads?](#1-what-are-threads)
2. [Thread Priority and Sleep](#2-thread-priority-and-sleep)
3. [Race Condition](#3-race-condition)
4. [Multiple Threads](#4-multiple-threads)
5. [Runnable vs Thread](#5-runnable-vs-thread)
6. [Thread States](#6-thread-states)

---

## 1. What are Threads?

A **thread** is a lightweight unit of execution within a process — a single sequence of instructions that the CPU executes independently. A single Java program (process) can spawn multiple threads, each running concurrently, allowing multiple tasks to appear to execute simultaneously even on a single-core processor (via time-slicing: the OS rapidly switches which thread is executing).

Without threads, a Java program is single-threaded — one main thread executes the `main()` method line-by-line, and if any operation blocks (waiting for network I/O, file I/O, user input), the entire program stalls until that operation completes.

```java
// Single-threaded: blocks while reading from network
public static void main(String[] args) {
    fetchDataFromServer();    // blocks until response arrives
    updateUI();                // never starts until fetch completes
    playSound();               // never starts until UI update completes
}
```

```java
// Multi-threaded: tasks can overlap
public static void main(String[] args) {
    new Thread(() -> fetchDataFromServer()).start();   // thread 1
    new Thread(() -> updateUI()).start();              // thread 2
    new Thread(() -> playSound()).start();             // thread 3
    // all three can run "at the same time" (interleaved by OS scheduler)
}
```

**Key difference from processes:**

- A **process** is a heavy-weight isolation boundary — each has its own memory, file handles, etc.; switching between processes is slow.
- A **thread** is light-weight — multiple threads within the same process share the same memory space, making context switching between threads much faster.

This shared memory is both a feature (threads can communicate easily via shared variables) and a hazard (uncoordinated access to shared data causes corruption — see section 3, Race Condition).

---

## 2. Thread Priority and Sleep

Every thread has a **priority** (an integer from 1 to 10, default 5) that hints to the OS scheduler how much CPU time it should receive. Higher-priority threads *tend* to get more CPU time, but the exact scheduling behavior is OS-dependent and never guaranteed.

```java
Thread t = new Thread(() -> {
    for (int i = 0; i < 5; i++) {
        System.out.println(Thread.currentThread().getName() + ": " + i);
    }
});

t.setPriority(Thread.MAX_PRIORITY);    // 10 — high priority
t.start();
```

**Built-in priority constants:**

```java
Thread.MIN_PRIORITY      // 1
Thread.NORM_PRIORITY     // 5 (default)
Thread.MAX_PRIORITY      // 10
```

**Thread.sleep()** pauses the currently executing thread for a specified number of milliseconds, allowing other threads to run during that time (a form of voluntary CPU relinquishment).

```java
public static void main(String[] args) {
    System.out.println("Start");
    
    try {
        Thread.sleep(2000);    // pause for 2 seconds
    } catch (InterruptedException e) {
        System.out.println("Sleep interrupted");
    }
    
    System.out.println("End");   // prints 2 seconds later
}
```

`Thread.sleep()` throws **InterruptedException** (a checked exception) if another thread interrupts this thread while it's sleeping — this mechanism allows one thread to forcibly wake another from sleep (though interrupting a thread is not the same as stopping it; the interrupted thread still needs to decide whether to actually stop).

**A practical use of sleep — a periodic task:**

```java
Thread printer = new Thread(() -> {
    while (true) {
        System.out.println("Tick: " + System.currentTimeMillis());
        try {
            Thread.sleep(1000);   // wait 1 second between prints
        } catch (InterruptedException e) {
            break;   // if interrupted, exit the loop and stop the thread
        }
    }
});

printer.start();
// printer prints "Tick" once per second until interrupted
```

**Important caveat:** `Thread.sleep()` is *not* a reliable way to guarantee precise timing — the actual pause might be longer (OS scheduler might not resume the thread immediately after the sleep duration expires), and it definitely makes sense only at millisecond scale or coarser (micro/nanosecond precision is not achievable this way).

---

## 3. Race Condition

A **race condition** occurs when multiple threads access and modify the same shared data concurrently without synchronization, and the final result depends unpredictably on the order in which their operations interleave. This is the central hazard of multi-threading.

```java
class Counter {
    public int count = 0;
    
    public void increment() {
        count++;   // this is NOT atomic — actually three steps: read, add 1, write
    }
}
```

```java
public static void main(String[] args) throws InterruptedException {
    Counter c = new Counter();
    
    Thread t1 = new Thread(() -> {
        for (int i = 0; i < 1000) c.increment();
    });
    
    Thread t2 = new Thread(() -> {
        for (int i = 0; i < 1000) c.increment();
    });
    
    t1.start();
    t2.start();
    t1.join();   // wait for both threads to complete
    t2.join();
    
    System.out.println(c.count);   // expect 2000, but might print 1337, 1891, 1999, etc.
}
```

**Why the result is unpredictable:**

The operation `count++` is compiled to approximately:

```java
int temp = count;      // read current value
temp = temp + 1;       // increment
count = temp;          // write back
```

With two threads running concurrently, possible interleavings include:

```
Thread 1: read count (0)
Thread 2: read count (0)
Thread 1: add 1, write (count = 1)
Thread 2: add 1, write (count = 1)   ← oops, both increments resulted in 1, not 2
```

Or:

```
Thread 1: read count (0), add 1
Thread 2: read count (0), add 1
Thread 1: write (count = 1)
Thread 2: write (count = 1)   ← same problem
```

With enough iterations, both threads will interfere with each other many times, and the final count will be far less than 2000.

**Solution: synchronization** — ensure only one thread accesses the shared data at a time (see section 4 for details):

```java
class Counter {
    public int count = 0;
    
    public synchronized void increment() {
        count++;   // only one thread can be inside this method at a time
    }
}
```

With `synchronized`, the interleaving problem disappears — at most one thread is executing `increment()` at any moment, so `count++` always happens atomically from the outside perspective.

**Race conditions are notoriously hard to debug:**

- They often don't happen in single-threaded tests.
- They may not reproduce consistently (depends on OS scheduler timing, which is non-deterministic).
- A small code change (adding a print statement, changing compiler optimization flags) can make them vanish or reappear.

This is why multi-threaded code requires careful design and testing; race conditions are the reason concurrent programming is considered one of the hardest areas of software engineering.

---

## 4. Multiple Threads

**Creating and starting threads** — two approaches:

**Approach 1: Extend Thread class**

```java
class MyThread extends Thread {
    private String name;
    
    public MyThread(String name) {
        this.name = name;
    }
    
    @Override
    public void run() {
        // this is the code that executes when the thread starts
        for (int i = 0; i < 5; i++) {
            System.out.println(name + ": " + i);
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
```

```java
public static void main(String[] args) {
    MyThread t1 = new MyThread("Thread-1");
    MyThread t2 = new MyThread("Thread-2");
    
    t1.start();   // start() spawns a new thread and calls run() inside it
    t2.start();
    
    // main thread continues here while t1 and t2 run concurrently
    System.out.println("Main thread finished");
}
```

**Critical:** call `start()`, not `run()` directly. Calling `run()` executes it in the current thread (no new thread created). Calling `start()` spawns a new thread and invokes `run()` inside it.

```java
t.run();      // WRONG — runs in the current thread, no parallelism
t.start();    // CORRECT — spawns a new thread
```

**Approach 2: Implement Runnable interface** (preferred in modern Java)

```java
class MyRunnable implements Runnable {
    private String name;
    
    public MyRunnable(String name) {
        this.name = name;
    }
    
    @Override
    public void run() {
        for (int i = 0; i < 5; i++) {
            System.out.println(name + ": " + i);
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
```

```java
public static void main(String[] args) {
    Thread t1 = new Thread(new MyRunnable("Thread-1"));
    Thread t2 = new Thread(new MyRunnable("Thread-2"));
    
    t1.start();
    t2.start();
}
```

Or with a lambda (since `Runnable` is a functional interface with a single abstract method `run()`):

```java
public static void main(String[] args) {
    Thread t1 = new Thread(() -> {
        for (int i = 0; i < 5; i++) {
            System.out.println("Thread-1: " + i);
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
    });
    
    Thread t2 = new Thread(() -> {
        for (int i = 0; i < 5; i++) {
            System.out.println("Thread-2: " + i);
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                break;
            }
        }
    });
    
    t1.start();
    t2.start();
}
```

**Waiting for thread completion — join():**

The `join()` method blocks the calling thread until the target thread finishes:

```java
public static void main(String[] args) throws InterruptedException {
    Thread t1 = new Thread(() -> {
        for (int i = 0; i < 5; i++) {
            System.out.println("t1: " + i);
        }
    });
    
    t1.start();
    System.out.println("Waiting for t1...");
    t1.join();   // main thread blocks here until t1 completes
    System.out.println("t1 finished");
}
```

Without `join()`, the main thread would print "t1 finished" before t1 actually completes (both run concurrently). `join()` synchronizes them, ensuring the main thread doesn't proceed until t1 is done.

**Synchronization — the synchronized keyword:**

To prevent race conditions (section 3), use `synchronized` to ensure only one thread executes a method or block at a time:

```java
class Counter {
    private int count = 0;
    
    public synchronized void increment() {
        count++;
    }
    
    public synchronized int getCount() {
        return count;
    }
}
```

A method marked `synchronized` acquires a **lock** (monitor) on the object before executing, and releases it after — only one thread can hold the lock at a time, so only one thread can be inside a `synchronized` method of the same object concurrently.

**Synchronized blocks** (more fine-grained control):

```java
class DataProcessor {
    private List<Integer> data = new ArrayList<>();
    
    public void addData(int value) {
        // non-synchronized code here (not critical)
        System.out.println("Processing value: " + value);
        
        synchronized (data) {   // acquire lock on 'data' object
            data.add(value);     // only critical section is synchronized
        }
        // lock is released here
    }
}
```

This is more efficient than synchronizing the entire method if only part of it needs protection.

**Important:** synchronization is *not* automatic — the programmer must identify shared data and protect it explicitly. There's no compile-time or runtime warning if you forgot to synchronize; the program will silently produce wrong results due to race conditions.

---

## 5. Runnable vs Thread

Both `Runnable` (interface) and `Thread` (class) are used to create threads, but they differ in flexibility and design.

| Aspect | Thread | Runnable |
|---|---|---|
| **Type** | Class (`extends`) | Interface (`implements`) |
| **Extends** | One class only | Can still `extends` another class |
| **Usage** | `new MyThread().start()` | `new Thread(runnable).start()` |
| **Flexibility** | Lower — tied to Thread inheritance | Higher — allows other inheritance |
| **Recommended** | Rarely (unless Thread-specific features needed) | Almost always (modern standard) |

**Extending Thread directly:**

```java
class MyThread extends Thread {
    public void run() { /* ... */ }
}

MyThread t = new MyThread();
t.start();
```

This commits the class to *being* a Thread. If the class needs to inherit from another class (e.g., `extends JFrame` to be a GUI window), you cannot also extend Thread — Java allows single inheritance only.

**Implementing Runnable:**

```java
class MyTask implements Runnable {
    public void run() { /* ... */ }
}

Thread t = new Thread(new MyTask());
t.start();
```

The class is merely *describable as* a `Runnable` task, decoupled from the Thread mechanism. If the class needs to inherit from something else, it still can.

```java
class MyGUIWindow extends JFrame implements Runnable {
    public void run() { /* task code */ }
}

Thread t = new Thread(new MyGUIWindow());
t.start();
```

**Modern recommendation:** implement `Runnable` (or use lambda syntax, which requires `Runnable`) unless you need Thread-specific methods (`setPriority()`, etc.) that you can still call on the Thread object holding the Runnable:

```java
Runnable task = () -> { /* ... */ };
Thread t = new Thread(task);
t.setPriority(Thread.MAX_PRIORITY);   // you can still set priority
t.start();
```

---

## 6. Thread States

A thread in Java progresses through several states during its lifetime:

```
         start()
           ↓
    [New] → [Runnable] ← [Blocked/Waiting]
                ↓
            [Running]
                ↓
         [Terminated]
```

**New state:** thread object created but `start()` not yet called.

```java
Thread t = new Thread(() -> System.out.println("Hello"));   // NEW state
```

**Runnable state:** `start()` called; thread is ready to run and waiting for the OS scheduler to give it CPU time. "Runnable" includes both threads actually executing right now and threads waiting for their turn.

```java
t.start();   // thread transitions to RUNNABLE
```

**Running state:** the thread currently has CPU time and is executing its `run()` method. Technically, "Running" is part of the "Runnable" state in Java's threading model — once a thread's `run()` method completes, it transitions to Terminated.

**Blocked/Waiting state:** thread gives up CPU voluntarily, waiting for some condition:

- **Waiting:** called `wait()` on an object (section 4's synchronization note), or `join()` on another thread; resumes when notified or the other thread finishes.
- **Timed Waiting:** called `Thread.sleep()` or `wait(timeout)`; resumes after time expires or notification.
- **Blocked:** trying to acquire a lock (`synchronized` method) but another thread holds it; resumes when the lock is released.

```java
Thread t = new Thread(() -> {
    synchronized (someObject) {   // if lock is held elsewhere, thread blocks here
        // ...
    }
});

t.start();
// if someObject is locked, t is in BLOCKED state until lock is available
```

**Terminated state:** `run()` method returns (normally or via exception); thread is dead and cannot be restarted.

```java
t.run();      // thread completes
// t is now TERMINATED
t.start();    // illegal — throws IllegalThreadStateException
```

**Checking thread state:**

```java
Thread t = new Thread(() -> {
    System.out.println("Running");
});

System.out.println(t.getState());   // NEW
t.start();
System.out.println(t.getState());   // RUNNABLE (or RUNNING, depending on OS scheduler)

try {
    Thread.sleep(100);              // main thread sleeps briefly
    System.out.println(t.getState());   // likely TERMINATED (thread probably finished by now)
} catch (InterruptedException e) { }
```

**State transitions are not directly controllable by user code:**

- A thread cannot be told to enter Blocked or Waiting state directly; these happen as side effects of calling methods like `synchronized`, `wait()`, `sleep()`, `join()`.
- A thread cannot be forcibly stopped or resumed (the deprecated `stop()` and `resume()` methods, which existed in early Java, were removed for safety reasons).
- A thread can be interrupted (via `interrupt()`), but the thread itself must decide whether to respond (by catching `InterruptedException` or checking `Thread.currentThread().isInterrupted()`).

**Practical state flow in a realistic multi-threaded application:**

```java
public static void main(String[] args) throws InterruptedException {
    Thread worker = new Thread(() -> {
        System.out.println("Worker: starting");
        try {
            Thread.sleep(2000);   // worker enters TIMED_WAITING
        } catch (InterruptedException e) {
            System.out.println("Worker: interrupted");
        }
        System.out.println("Worker: done");
    });
    
    System.out.println("Main: " + worker.getState());   // NEW
    
    worker.start();   // transitions to RUNNABLE
    System.out.println("Main: " + worker.getState());   // RUNNABLE or TIMED_WAITING
    
    Thread.sleep(1000);   // let worker enter sleep
    System.out.println("Main: " + worker.getState());   // TIMED_WAITING (sleeping)
    
    worker.join();   // main waits for worker to finish
    System.out.println("Main: " + worker.getState());   // TERMINATED
}
```

### Note for C++ Background

C++ does not have threads built into the language itself — threading is provided by libraries (`std::thread` in C++11 and later). The concept of thread states is similar, but C++ threads are lower-level and offer less automatic protection against race conditions (C++ gives you raw tools; Java has `synchronized` and other higher-level concurrency utilities). C++ also lacks a direct equivalent to `join()` (though `std::thread` has it now), and C++ thread interruption is more primitive (there's no standard way to interrupt a thread cleanly; you typically use a shared atomic flag the thread polls). Java's threading model is higher-level and more opinionated (e.g., mandatory synchronization primitives), while C++ threading is more bare-metal and flexible but requires more care from the programmer.
