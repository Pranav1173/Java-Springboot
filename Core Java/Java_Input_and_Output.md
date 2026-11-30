# Java Input and Output (I/O)

## Table of Contents

1. [Fundamentals Before I/O Operation](#1-fundamentals-before-io-operation)
2. [More on File class](#2-more-on-file-class)
3. [Reading Data from File to Java using FileReader](#3-reading-data-from-file-to-java-using-filereader)
4. [BufferedReader and FileReader](#4-bufferedreader-and-filereader)
5. [Introduction to Serialization and Deserialization](#5-introduction-to-serialization-and-deserialization)
6. [Deserialization](#6-deserialization)
7. [Creating File and Directory using File class](#7-creating-file-and-directory-using-file-class)
8. [Writing Data onto file using FileWriter](#8-writing-data-onto-file-using-filewriter)
9. [BufferedWriter and FileWriter](#9-bufferedwriter-and-filewriter)
10. [Write Operation with PrintWriter](#10-write-operation-with-printwriter)
11. [Serialization](#11-serialization)
12. [Transient (Selective Serialization)](#12-transient-selective-serialization)

---

## 1. Fundamentals Before I/O Operation

**I/O (Input/Output)** in Java refers to reading data from external sources (files, network, keyboard) and writing data to external destinations (files, network, console). The `java.io` package provides classes for stream-based I/O operations.

**Key concepts before working with I/O:**

**Streams** — a sequence of bytes flowing from a source to a destination. Java models I/O as streams:

- **Input stream** — data flows from source (file, network, keyboard) to the program.
- **Output stream** — data flows from the program to destination (file, network, console).

```
File/Network/Keyboard → Input Stream → Java Program → Output Stream → File/Network/Console
```

**Byte streams vs Character streams:**

- **Byte streams** (`InputStream`, `OutputStream`) — read/write raw bytes (0-255), used for binary data.
- **Character streams** (`Reader`, `Writer`) — read/write characters (Unicode), used for text data, internally handle encoding.

For text files, always prefer character streams (they handle encoding automatically); for binary files (images, executables), use byte streams.

**Common I/O classes hierarchy:**

```
InputStream                           OutputStream
├── FileInputStream                   ├── FileOutputStream
├── BufferedInputStream               ├── BufferedOutputStream
└── ObjectInputStream                 └── ObjectOutputStream

Reader                                Writer
├── FileReader                        ├── FileWriter
├── BufferedReader                    ├── BufferedWriter
└── InputStreamReader                 └── OutputStreamWriter
```

**Buffering** — reading/writing one byte/character at a time from disk is slow (disk I/O is expensive). Buffering reads large chunks into memory, then serves from memory, dramatically improving performance.

**Exception handling** — I/O operations throw checked exceptions (`IOException` and subclasses), requiring try-catch or throws declaration:

```java
try {
    // I/O operation
    FileReader fr = new FileReader("data.txt");
    // ... read
    fr.close();
} catch (IOException e) {
    System.err.println("Error reading file: " + e.getMessage());
}
```

**Resource management** — files and streams must be closed after use to release system resources. Use try-with-resources (Java 7+) for automatic closure:

```java
try (FileReader fr = new FileReader("data.txt")) {
    // read from fr
    // fr is automatically closed here
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

---

## 2. More on File class

The **File class** (from `java.io.File`) represents a file or directory path, providing methods to query and manipulate files/directories without actually reading/writing file contents.

**Creating a File object** — just represents the path, does not read the file:

```java
File file = new File("data.txt");                    // relative path
File file2 = new File("/home/user/data.txt");        // absolute path
File file3 = new File("C:\\Users\\user\\data.txt");  // Windows absolute path

// Using separator constant (cross-platform)
File file4 = new File("documents" + File.separator + "data.txt");
```

**Querying file/directory information:**

```java
File file = new File("data.txt");

boolean exists = file.exists();                    // true if file exists
boolean isFile = file.isFile();                    // true if it's a file (not directory)
boolean isDir = file.isDirectory();                // true if it's a directory
boolean isAbsolute = file.isAbsolute();            // true if path is absolute

long size = file.length();                         // file size in bytes
long lastMod = file.lastModified();                // last modification time (milliseconds since epoch)

String name = file.getName();                      // "data.txt" — filename only
String path = file.getPath();                      // "data.txt" or full path
String absPath = file.getAbsolutePath();           // absolute path
String parent = file.getParent();                  // parent directory path
```

**Directory operations:**

```java
File dir = new File("myDirectory");

boolean created = dir.mkdir();                     // create directory, true if successful
boolean createdAll = dir.mkdirs();                 // create directory and parents if needed

// List files
File[] files = dir.listFiles();                    // array of File objects in directory
String[] names = dir.list();                       // array of filenames (String)

// Filtering files
File[] txtFiles = dir.listFiles(f -> f.getName().endsWith(".txt"));

// Get parent directory as File object
File parent = dir.getParentFile();
```

**Deleting files/directories:**

```java
File file = new File("data.txt");
boolean deleted = file.delete();                   // true if successful; directory must be empty

// Delete directory with contents (manual recursion required)
void deleteRecursive(File file) {
    if (file.isDirectory()) {
        for (File child : file.listFiles()) {
            deleteRecursive(child);
        }
    }
    file.delete();
}
```

**Renaming/moving:**

```java
File oldFile = new File("old.txt");
File newFile = new File("new.txt");

boolean renamed = oldFile.renameTo(newFile);       // true if successful
```

**Important caveat:** the File class only manipulates paths and metadata — it does not read/write contents. To actually read or write file data, use FileReader/FileWriter or streams (sections 3-4, 8-9).

---

## 3. Reading Data from File to Java using FileReader

**FileReader** is a character-based stream for reading text from a file. It automatically handles character encoding (converting file bytes to Unicode characters).

**Basic FileReader usage:**

```java
try (FileReader fr = new FileReader("data.txt")) {
    int charCode;
    
    // read() returns one character (as int), or -1 at EOF
    while ((charCode = fr.read()) != -1) {
        char ch = (char) charCode;
        System.out.print(ch);           // prints each character
    }
} catch (IOException e) {
    System.err.println("Error reading file: " + e.getMessage());
}
```

This reads one character at a time, which is inefficient. For better performance, use BufferedReader (section 4) or read into a character array:

**Reading into a character array:**

```java
try (FileReader fr = new FileReader("data.txt")) {
    char[] buffer = new char[1024];     // read up to 1024 characters at once
    int charsRead;
    
    while ((charsRead = fr.read(buffer)) != -1) {
        System.out.print(new String(buffer, 0, charsRead));  // print only chars actually read
    }
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

This is much faster than reading one character at a time because it reduces the number of system calls.

**FileReader constructors:**

```java
FileReader fr1 = new FileReader("data.txt");                    // uses default charset
FileReader fr2 = new FileReader("data.txt", StandardCharsets.UTF_8);  // specify charset (Java 11+)

// Or via File object
File file = new File("data.txt");
FileReader fr3 = new FileReader(file);
```

**FileReader exceptions:**

- `FileNotFoundException` — file does not exist (subclass of IOException).
- `IOException` — general I/O error (permission denied, hardware failure, etc.).

Both are checked exceptions requiring try-catch or throws declaration.

**Important:** always close FileReader after use (try-with-resources does this automatically), or resources are leaked.

---

## 4. BufferedReader and FileReader

**BufferedReader** wraps a Reader (like FileReader) and buffers input for improved performance. Instead of reading one character at a time from disk, BufferedReader maintains an internal buffer (typically 8192 bytes), reducing expensive disk I/O calls.

**BufferedReader layers:**

```
File on Disk
    ↓
FileReader (handles encoding, reads raw characters)
    ↓
BufferedReader (buffers input for performance)
    ↓
Java Program
```

**Creating a BufferedReader:**

```java
try (BufferedReader br = new BufferedReader(new FileReader("data.txt"))) {
    // read from buffered reader
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**Reading lines — the key benefit of BufferedReader:**

```java
try (BufferedReader br = new BufferedReader(new FileReader("data.txt"))) {
    String line;
    
    while ((line = br.readLine()) != null) {
        System.out.println(line);   // each line printed
    }
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

`readLine()` reads an entire line (up to `\n` or `\r\n`), returning the line without the newline character. This is far more convenient than character-by-character or array-based reading.

**Other BufferedReader methods:**

```java
BufferedReader br = new BufferedReader(new FileReader("data.txt"));

// Single character
int charCode = br.read();

// Into character array
char[] buffer = new char[1024];
int charsRead = br.read(buffer);

// Entire line
String line = br.readLine();

// Mark and reset (limited)
br.mark(256);                // mark current position
// ... read some characters
br.reset();                  // return to marked position

// Skip characters
br.skip(10);                 // skip 10 characters

br.close();
```

**Performance comparison:**

```java
// SLOW — character-by-character
try (FileReader fr = new FileReader("largeFile.txt")) {
    int charCode;
    while ((charCode = fr.read()) != -1) {
        process((char) charCode);
    }
}

// FAST — buffered, line-by-line
try (BufferedReader br = new BufferedReader(new FileReader("largeFile.txt"))) {
    String line;
    while ((line = br.readLine()) != null) {
        process(line);
    }
}
```

For text file input, **always use BufferedReader** with FileReader. Never use raw FileReader for production code.

---

## 5. Introduction to Serialization and Deserialization

**Serialization** is the process of converting a Java object into a byte stream, allowing it to be stored in a file or transmitted over a network. **Deserialization** is the reverse — reconstructing an object from a byte stream.

**Why serialization matters:**

```java
Person person = new Person("Alice", 25);

// Without serialization — cannot directly save to file
// person object exists only in memory; if program ends, it's lost

// With serialization — convert to bytes, save to file
// byte stream can be written to file, transmitted, etc.
```

**The Serializable interface:**

To make a class serializable, implement the `Serializable` marker interface (has no methods, just indicates the class can be serialized):

```java
import java.io.Serializable;

class Person implements Serializable {
    private static final long serialVersionUID = 1L;  // version identifier
    
    private String name;
    private int age;
    
    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }
    
    // getters, setters, etc.
}
```

The `serialVersionUID` is a version identifier — if a class is modified (fields added/removed), the serialVersionUID should be updated. When deserializing, Java checks this ID to ensure the byte stream matches the current class definition.

**ObjectOutputStream — write (serialize) objects:**

```java
Person person = new Person("Alice", 25);

try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("person.dat"))) {
    oos.writeObject(person);   // serialize person to file
    System.out.println("Object serialized");
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**ObjectInputStream — read (deserialize) objects:**

```java
try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("person.dat"))) {
    Person person = (Person) ois.readObject();   // deserialize from file
    System.out.println("Person: " + person.getName() + ", Age: " + person.getAge());
} catch (IOException | ClassNotFoundException e) {
    System.err.println("Error: " + e.getMessage());
}
```

`readObject()` throws `ClassNotFoundException` if the class definition is not found in the classpath.

**Serializing multiple objects:**

```java
// Write
try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("people.dat"))) {
    oos.writeObject(new Person("Alice", 25));
    oos.writeObject(new Person("Bob", 30));
    oos.writeObject(new Person("Charlie", 35));
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}

// Read
try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("people.dat"))) {
    Person p1 = (Person) ois.readObject();
    Person p2 = (Person) ois.readObject();
    Person p3 = (Person) ois.readObject();
} catch (IOException | ClassNotFoundException e) {
    System.err.println("Error: " + e.getMessage());
}
```

Or use a loop with exception handling for unknown count:

```java
try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("people.dat"))) {
    try {
        while (true) {
            Person person = (Person) ois.readObject();
            System.out.println(person);
        }
    } catch (EOFException e) {
        // End of file reached — normal
    }
} catch (IOException | ClassNotFoundException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**Important:** serialization includes private fields by default — sensitive data should be handled carefully (see section 12, transient keyword).

---

## 6. Deserialization

**Deserialization** reconstructs an object from a byte stream (typically from a file). The process is straightforward once an object has been serialized.

**Basic deserialization process:**

```java
import java.io.*;

try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("person.dat"))) {
    // readObject() returns Object, so cast to the expected type
    Person person = (Person) ois.readObject();
    
    System.out.println("Name: " + person.getName());
    System.out.println("Age: " + person.getAge());
} catch (IOException e) {
    System.err.println("I/O error: " + e.getMessage());
} catch (ClassNotFoundException e) {
    System.err.println("Class not found: " + e.getMessage());
}
```

**Error scenarios during deserialization:**

1. **File not found** — `FileNotFoundException` (subclass of IOException).
2. **Class not found** — `ClassNotFoundException` if the class definition is not in the classpath.
3. **Version mismatch** — `InvalidClassException` if `serialVersionUID` does not match (class was modified).
4. **Corrupted file** — `StreamCorruptedException` if the byte stream is not a valid serialized object.

```java
try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("person.dat"))) {
    Person person = (Person) ois.readObject();
} catch (FileNotFoundException e) {
    System.err.println("File not found: " + e.getMessage());
} catch (ClassNotFoundException e) {
    System.err.println("Class definition not found: " + e.getMessage());
} catch (InvalidClassException e) {
    System.err.println("Class version mismatch: " + e.getMessage());
} catch (IOException e) {
    System.err.println("I/O error: " + e.getMessage());
}
```

**Deserialization with collections:**

```java
// Serialize a list of objects
List<Person> people = Arrays.asList(
    new Person("Alice", 25),
    new Person("Bob", 30)
);

try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("people.dat"))) {
    oos.writeObject(people);  // entire list serialized
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}

// Deserialize the list
try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("people.dat"))) {
    @SuppressWarnings("unchecked")
    List<Person> people = (List<Person>) ois.readObject();  // cast with suppressed warning
    
    for (Person p : people) {
        System.out.println(p);
    }
} catch (IOException | ClassNotFoundException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**Important considerations:**

- Only objects that implement `Serializable` can be deserialized.
- All fields are restored to their values at serialization time.
- If a field's type no longer exists or has changed incompatibly, `InvalidClassException` is thrown.
- Transient fields (section 12) are set to default values (null for objects, 0 for numbers) during deserialization.

---

## 7. Creating File and Directory using File class

The **File class** provides methods to create new files and directories.

**Creating a file:**

```java
File file = new File("newFile.txt");

// Just creating a File object does NOT create the file — it's just a path representation
// To actually create the file:

try {
    boolean created = file.createNewFile();   // returns true if file was created, false if already exists
    
    if (created) {
        System.out.println("File created successfully");
    } else {
        System.out.println("File already exists");
    }
} catch (IOException e) {
    System.err.println("Error creating file: " + e.getMessage());
}
```

**Creating a directory:**

```java
File dir = new File("myDirectory");

boolean created = dir.mkdir();         // create single directory, true if successful

if (created) {
    System.out.println("Directory created");
} else {
    System.out.println("Directory already exists or creation failed");
}
```

**Creating nested directories:**

```java
File dir = new File("parent/child/grandchild");

// mkdir() fails if parent directories don't exist
boolean created1 = dir.mkdir();        // likely false if parent/child doesn't exist

// mkdirs() creates all parent directories as needed
boolean created2 = dir.mkdirs();       // true (creates all levels)

if (created2) {
    System.out.println("All directories created");
}
```

**Practical example — create file and write to it:**

```java
try {
    File file = new File("output.txt");
    
    if (file.createNewFile()) {
        System.out.println("File created");
    } else {
        System.out.println("File already exists");
    }
    
    // Now write to the file (using FileWriter, section 8)
    try (FileWriter fw = new FileWriter(file)) {
        fw.write("Hello, World!");
    }
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**Creating a complete directory structure:**

```java
File structure = new File("src/main/java/com/example");

if (structure.mkdirs()) {
    System.out.println("Directory structure created");
    
    // Create files in the structure
    File javaFile = new File(structure, "Main.java");
    if (javaFile.createNewFile()) {
        System.out.println("Java file created");
    }
}
```

**Checking before creating:**

```java
File file = new File("data.txt");

if (!file.exists()) {
    if (file.createNewFile()) {
        System.out.println("New file created");
    }
} else if (file.isFile()) {
    System.out.println("File already exists");
} else if (file.isDirectory()) {
    System.out.println("Path is a directory, not a file");
}
```

---

## 8. Writing Data onto file using FileWriter

**FileWriter** is a character-based stream for writing text to a file. It automatically handles character encoding (converting Unicode characters to file bytes).

**Basic FileWriter usage:**

```java
try (FileWriter fw = new FileWriter("output.txt")) {
    fw.write("Hello, World!");
    System.out.println("Data written to file");
} catch (IOException e) {
    System.err.println("Error writing file: " + e.getMessage());
}
```

The file is created if it doesn't exist; if it already exists, it is overwritten.

**Writing character-by-character:**

```java
try (FileWriter fw = new FileWriter("output.txt")) {
    String text = "Hello";
    
    for (int i = 0; i < text.length(); i++) {
        fw.write(text.charAt(i));   // write one character at a time
    }
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

This is inefficient for large amounts of data (many system calls). For better performance, use BufferedWriter (section 9) or write entire strings/arrays.

**Writing strings and arrays:**

```java
try (FileWriter fw = new FileWriter("output.txt")) {
    fw.write("First line\n");
    fw.write("Second line\n");
    
    // Write character array
    char[] chars = {'H', 'e', 'l', 'l', 'o'};
    fw.write(chars);
    fw.write("\n");
    
    // Write substring
    String text = "Hello, World!";
    fw.write(text, 0, 5);   // write first 5 characters ("Hello")
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**FileWriter constructors:**

```java
FileWriter fw1 = new FileWriter("file.txt");                    // overwrite if exists
FileWriter fw2 = new FileWriter("file.txt", true);              // append if exists
FileWriter fw3 = new FileWriter("file.txt", StandardCharsets.UTF_8);  // specify charset (Java 11+)
FileWriter fw4 = new FileWriter("file.txt", true, StandardCharsets.UTF_8);  // append with charset

// Or via File object
File file = new File("file.txt");
FileWriter fw5 = new FileWriter(file);
FileWriter fw6 = new FileWriter(file, true);  // append mode
```

**Append vs Overwrite:**

```java
// Overwrite — replaces entire file
try (FileWriter fw = new FileWriter("data.txt", false)) {
    fw.write("This replaces everything");
}

// Append — adds to end of file
try (FileWriter fw = new FileWriter("data.txt", true)) {
    fw.write("\nThis is appended");
}
```

**Important:** FileWriter does not automatically flush to disk. Data may remain in memory until `flush()` or `close()` is called. Try-with-resources ensures closure, but explicit `flush()` is sometimes needed:

```java
try (FileWriter fw = new FileWriter("data.txt")) {
    fw.write("Important data");
    fw.flush();   // force write to disk immediately
    // even if exception occurs later, data is safely on disk
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

---

## 9. BufferedWriter and FileWriter

**BufferedWriter** wraps a Writer (like FileWriter) and buffers output for improved performance, reducing the number of system calls needed to write to disk.

**BufferedWriter layers:**

```
Java Program
    ↓
BufferedWriter (buffers output, typically 8192 bytes)
    ↓
FileWriter (handles encoding, writes to disk)
    ↓
File on Disk
```

**Creating a BufferedWriter:**

```java
try (BufferedWriter bw = new BufferedWriter(new FileWriter("output.txt"))) {
    // write to buffered writer
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**Writing lines — the key benefit of BufferedWriter:**

```java
try (BufferedWriter bw = new BufferedWriter(new FileWriter("output.txt"))) {
    bw.write("First line");
    bw.newLine();              // platform-independent newline (\n on Unix, \r\n on Windows)
    
    bw.write("Second line");
    bw.newLine();
    
    bw.write("Third line");
    bw.newLine();
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

`newLine()` writes the appropriate line separator for the platform, superior to hardcoding `\n` or `\r\n`.

**Other BufferedWriter methods:**

```java
BufferedWriter bw = new BufferedWriter(new FileWriter("file.txt"));

bw.write(string);              // write string
bw.write(string, off, len);    // write substring
bw.write(charArray);           // write character array
bw.write(character);           // write single character

bw.newLine();                  // write platform-appropriate line separator
bw.flush();                    // force buffered data to disk
bw.close();                    // close and flush
```

**Practical example — writing formatted data:**

```java
try (BufferedWriter bw = new BufferedWriter(new FileWriter("students.txt"))) {
    String[] names = {"Alice", "Bob", "Charlie"};
    int[] scores = {85, 92, 78};
    
    for (int i = 0; i < names.length; i++) {
        bw.write(names[i] + ": " + scores[i]);
        bw.newLine();
    }
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**Performance comparison:**

```java
// SLOW — unbuffered
try (FileWriter fw = new FileWriter("large.txt")) {
    for (int i = 0; i < 100_000; i++) {
        fw.write("Line " + i + "\n");   // 100k disk I/O calls
    }
}

// FAST — buffered
try (BufferedWriter bw = new BufferedWriter(new FileWriter("large.txt"))) {
    for (int i = 0; i < 100_000; i++) {
        bw.write("Line " + i);
        bw.newLine();                    // buffered, fewer actual disk I/O calls
    }
}
```

For text file output, **always use BufferedWriter** with FileWriter. Never use raw FileWriter for production code.

---

## 10. Write Operation with PrintWriter

**PrintWriter** is a convenience wrapper around a Writer that provides formatted output methods (`print()`, `println()`, `printf()`), similar to `System.out.println()`.

**Creating a PrintWriter:**

```java
try (PrintWriter pw = new PrintWriter(new FileWriter("output.txt"))) {
    // write to file
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}

// Or with auto-flushing
try (PrintWriter pw = new PrintWriter(new FileWriter("output.txt"), true)) {
    // auto-flush on println()
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**Common PrintWriter methods:**

```java
PrintWriter pw = new PrintWriter(new FileWriter("data.txt"));

pw.print("Hello");              // write without newline
pw.println("World");            // write with newline
pw.printf("%s: %d\n", "Score", 95);  // formatted output like System.out.printf()

pw.println();                   // blank line

// Multiple arguments
pw.println("Name: Alice, Age: 25");

pw.flush();                     // force write to disk
pw.close();
```

**PrintWriter vs PrintStream difference:**

- `PrintStream` (System.out, System.err) — byte-based, does not throw exceptions (swallows them), used in legacy code.
- `PrintWriter` (recommended for new code) — character-based, throws checked exceptions, more flexible.

**Practical example — formatted output to file:**

```java
class Student {
    String name;
    int id;
    double gpa;
    
    // constructor, getters...
}

try (PrintWriter pw = new PrintWriter(new FileWriter("students.txt"))) {
    List<Student> students = Arrays.asList(
        new Student("Alice", 1, 3.8),
        new Student("Bob", 2, 3.5),
        new Student("Charlie", 3, 3.9)
    );
    
    pw.println("ID\tName\t\tGPA");
    pw.println("---\t--------\t----");
    
    for (Student s : students) {
        pw.printf("%d\t%-10s\t%.1f\n", s.id, s.name, s.gpa);
    }
    
    pw.println("\nTotal students: " + students.size());
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**Auto-flushing:**

PrintWriter can automatically flush on every `println()`:

```java
// With auto-flush (second parameter = true)
PrintWriter pw = new PrintWriter(new FileWriter("log.txt"), true);

pw.println("Log entry 1");  // immediately written to disk
pw.println("Log entry 2");  // immediately written to disk

pw.close();
```

Without auto-flushing, data may remain in the buffer until `flush()` or `close()` is explicitly called. Auto-flushing is useful for log files where each entry should be persisted immediately.

---

## 11. Serialization

**Serialization** is the process of converting a Java object into a byte stream for storage or transmission. The reverse process is deserialization (section 6).

**Making a class serializable:**

```java
import java.io.Serializable;

class Person implements Serializable {
    private static final long serialVersionUID = 1L;   // version ID
    
    private String name;
    private int age;
    private transient String password;                 // not serialized (section 12)
    
    public Person(String name, int age, String password) {
        this.name = name;
        this.age = age;
        this.password = password;
    }
    
    // getters, setters
}
```

**Serializing a single object:**

```java
Person person = new Person("Alice", 25, "secret123");

try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("person.dat"))) {
    oos.writeObject(person);
    System.out.println("Person serialized successfully");
} catch (IOException e) {
    System.err.println("Serialization error: " + e.getMessage());
}
```

**Serializing multiple objects:**

```java
List<Person> people = Arrays.asList(
    new Person("Alice", 25, "pass1"),
    new Person("Bob", 30, "pass2"),
    new Person("Charlie", 35, "pass3")
);

try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("people.dat"))) {
    // Write entire list
    oos.writeObject(people);
    System.out.println("List serialized");
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}

// Or write objects individually
try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("people.dat"))) {
    for (Person p : people) {
        oos.writeObject(p);
    }
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}
```

**SerialVersionUID:**

The `serialVersionUID` uniquely identifies a class version. If you serialize an object and later modify the class (add/remove fields), update the ID:

```java
class Person implements Serializable {
    private static final long serialVersionUID = 2L;   // incremented after changes
    
    private String name;
    private int age;
    private String email;                              // new field added
}
```

If you deserialize an old serialized object with the updated class, Java checks the ID and throws `InvalidClassException` if they don't match. Update the ID to indicate the class is incompatible with old serialized versions, or use `serialver` tool to generate a matching ID.

**Practical example — saving application state:**

```java
class GameState implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int level;
    private int score;
    private List<Item> inventory;
    
    // constructor, getters, setters...
}

// Save game
GameState state = new GameState(5, 1000, inventory);

try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("savegame.dat"))) {
    oos.writeObject(state);
    System.out.println("Game saved");
} catch (IOException e) {
    System.err.println("Save failed: " + e.getMessage());
}

// Load game
try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("savegame.dat"))) {
    GameState loadedState = (GameState) ois.readObject();
    System.out.println("Game loaded: Level " + loadedState.getLevel());
} catch (IOException | ClassNotFoundException e) {
    System.err.println("Load failed: " + e.getMessage());
}
```

---

## 12. Transient (Selective Serialization)

**Transient** is a keyword marking fields that should NOT be serialized. When an object is serialized, transient fields are skipped; when deserialized, they are set to default values (null for objects, 0 for primitives).

**Use cases for transient:**

1. **Sensitive data** (passwords, tokens) — should not be persisted to disk.
2. **Temporary data** (cache, computed values) — can be recalculated after deserialization.
3. **Non-serializable fields** (Thread, InputStream) — cannot be serialized, must be marked transient.

**Example — marking sensitive fields:**

```java
class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String username;
    private transient String password;           // NOT serialized
    private transient String sessionToken;       // NOT serialized
    private String email;
    
    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
    }
    
    // getters, setters (never expose password)
}
```

**Serialization with transient fields:**

```java
User user = new User("alice", "secret123", "alice@example.com");

try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("user.dat"))) {
    oos.writeObject(user);
    System.out.println("User serialized");
} catch (IOException e) {
    System.err.println("Error: " + e.getMessage());
}

// File contains: username="alice", email="alice@example.com"
// File does NOT contain: password, sessionToken
```

**Deserialization with transient fields:**

```java
try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("user.dat"))) {
    User user = (User) ois.readObject();
    
    System.out.println("Username: " + user.username);           // alice
    System.out.println("Email: " + user.email);                 // alice@example.com
    System.out.println("Password: " + user.password);           // null (transient field)
    System.out.println("Session token: " + user.sessionToken);  // null (transient field)
} catch (IOException | ClassNotFoundException e) {
    System.err.println("Error: " + e.getMessage());
}
```

After deserialization, transient fields are set to default values. The application must reinitialize them (e.g., prompt for password login, generate new session token).

**Transient with non-serializable fields:**

If a class has a field of a type that doesn't implement `Serializable` (like `Thread`, `InputStream`, `Connection`), that field must be marked transient, or serialization will fail:

```java
class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private transient Thread worker;            // Thread is not Serializable
    private transient InputStream input;        // InputStream is not Serializable
}
```

Without the `transient` keyword, `ObjectOutputStream.writeObject(task)` throws `NotSerializableException`.

**Custom serialization with writeObject/readObject:**

For complex scenarios (transient fields that need special handling), override serialization methods:

```java
class User implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String username;
    private transient String password;
    
    // Custom serialization
    private void writeObject(ObjectOutputStream oos) throws IOException {
        oos.defaultWriteObject();              // write non-transient fields
        // Custom logic here (e.g., encrypt password, then write)
    }
    
    // Custom deserialization
    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject();               // read non-transient fields
        // Custom logic here (e.g., decrypt password, reconstruct cache)
    }
}
```

This advanced technique allows fine-grained control over what gets serialized and how deserialization initializes fields.

### Note for C++ Background

C++ has no built-in serialization framework comparable to Java's. Serialization of objects is typically handled manually using libraries (Protobuf, JSON libraries, Boost serialization) or custom serialization code. C++ has no keyword equivalent to `transient`. Memory layout of objects in C++ is more directly tied to the file format, so serialization often requires explicit endianness and size handling. Java's approach (automatic, built-in, type-safe) is more opinionated and simpler, while C++ requires more manual control but also more flexibility.
