# Servlets and JSP (Java Web Development)

## Table of Contents

1. [Introduction](#1-introduction)
2. [Static Response vs Dynamic Response](#2-static-response-vs-dynamic-response)
3. [Install Apache Tomcat Server](#3-install-apache-tomcat-server)
4. [First Web App with Static Response](#4-first-web-app-with-static-response)
5. [Servlet Life Cycle](#5-servlet-life-cycle)
6. [Redirecting Responses to JSP and HTML Files](#6-redirecting-responses-to-jsp-and-html-files)
7. [HttpSession](#7-httpsession)
8. [Introduction to JSP](#8-introduction-to-jsp)
9. [Servlet vs JSP](#9-servlet-vs-jsp)
10. [MVC Using Servlet, JSP and JDBC](#10-mvc-using-servlet-jsp-and-jdbc)
11. [Fundamentals of Client-Server Architecture](#11-fundamentals-of-client-server-architecture)
12. [Introduction to Servlet](#12-introduction-to-servlet)
13. [Configure Apache Tomcat in Eclipse IDE](#13-configure-apache-tomcat-in-eclipse-ide)
14. [First Servlet Web App with Dynamic Response](#14-first-servlet-web-app-with-dynamic-response)
15. [Servlet doGet() vs doPost()](#15-servlet-doget-vs-dopost)
16. [Request Dispatching and forward() vs include()](#16-request-dispatching-and-forward-vs-include)
17. [Registration App using Servlet and JDBC](#17-registration-app-using-servlet-and-jdbc)
18. [JSP Tags and Web App using JSP](#18-jsp-tags-and-web-app-using-jsp)
19. [Introduction to MVC](#19-introduction-to-mvc)

---

## Sample Project Structure and Shared Code

Several sections build the same small web application, called `demoapp`. The database objects and the JDBC helper classes come from the JDBC notes, so read those first or use the code shown here.

Project layout (this is the layout Tomcat expects after deployment):

```
demoapp/                          <- web application root (URL: /demoapp)
├── index.html                    <- static page, publicly accessible
├── register.html                 <- static registration form
├── WEB-INF/                      <- hidden from browsers; the container uses it internally
│   ├── web.xml                   <- optional; annotations can replace it (section 12)
│   ├── views/                    <- JSP pages that only servlets may forward to
│   │   ├── employees.jsp
│   │   └── register-result.jsp
│   ├── lib/                      <- third-party JARs (JDBC driver, JSTL, BCrypt)
│   └── classes/                  <- compiled .class files of your servlets
```

Key rule: anything under `WEB-INF` cannot be requested directly by a browser. Put JSP pages that should only be shown through a servlet in `WEB-INF`.

Database objects used by the registration app (section 17). Run in MySQL, as in the JDBC notes:

```sql
USE company_db;

CREATE TABLE IF NOT EXISTS users (
    user_id  INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL          -- stores a BCrypt hash, never plain text
);
```

Shared Java classes from the JDBC notes, used in sections 10 and 17. The `Employee` class and `DBConfig` class are in the package `com.example.jdbc`:

```java
package com.example.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConfig {
    private static final String URL      = "jdbc:mysql://localhost:3306/company_db";
    private static final String USER     = "app_user";
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    private DBConfig() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
```

Required libraries for Tomcat 10.1 (copy into `WEB-INF/lib` or add with Maven):

```xml
<dependencies>
    <!-- Servlet API: provided by Tomcat, so the scope is provided (not copied into the WAR) -->
    <dependency>
        <groupId>jakarta.servlet</groupId>
        <artifactId>jakarta.servlet-api</artifactId>
        <version>6.0.0</version>
        <scope>provided</scope>
    </dependency>

    <!-- JSP API: also provided by Tomcat -->
    <dependency>
        <groupId>jakarta.servlet.jsp</groupId>
        <artifactId>jakarta.servlet.jsp-api</artifactId>
        <version>3.1.1</version>
        <scope>provided</scope>
    </dependency>

    <!-- JSTL tags (c:forEach, c:if, c:out): not provided by Tomcat, must be packaged -->
    <dependency>
        <groupId>org.glassfish.web</groupId>
        <artifactId>jakarta.servlet.jsp.jstl</artifactId>
        <version>3.0.1</version>
    </dependency>

    <!-- MySQL driver from the JDBC notes -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.4.0</version>
    </dependency>

    <!-- BCrypt password hashing, used in section 17 -->
    <dependency>
        <groupId>org.mindrot</groupId>
        <artifactId>jbcrypt</artifactId>
        <version>0.4</version>
    </dependency>
</dependencies>
```

Version note: Tomcat 10 and later use the `jakarta.*` package names shown in this file. Tomcat 9 and older use `javax.*` instead (for example, `javax.servlet.http.HttpServlet`). The concepts are identical; only the imports change.

---

## 1. Introduction

A **web application** is a program that runs on a server and is accessed by browsers over HTTP. Java provides two core technologies for building the server side:

- **Servlets**: Java classes that receive HTTP requests and produce responses. They are the foundation.
- **JSP (JavaServer Pages)**: text files, mainly HTML, with embedded Java. They are compiled into servlets automatically.

Both run inside a **servlet container** (also called a web container), such as Apache Tomcat. The container listens for HTTP requests, finds the servlet or JSP that matches the URL, creates the request and response objects, and calls your code.

```
Browser  --HTTP request-->  Apache Tomcat (servlet container)
                              |
                              +-- matches URL /demoapp/hello
                              +-- creates HttpServletRequest and HttpServletResponse
                              +-- calls HelloServlet.service() -> doGet()
                              |
Browser  <--HTTP response--  writes HTML into the response
```

Why Java for web applications: the same server-side code can handle many concurrent users, it connects directly to databases through JDBC (section 17 of the JDBC notes), and mature frameworks such as Spring MVC are built on the servlet API.

Modern note: the enterprise Java specifications were moved from Oracle's Java EE to the Eclipse Foundation as **Jakarta EE**. Servlet and JSP are part of Jakarta EE, which is why package names changed to `jakarta.*`.

---

## 2. Static Response vs Dynamic Response

A **static response** is a file sent exactly as it is stored on the server. Every user gets the same content.

A **dynamic response** is generated by code at request time. The content can depend on the request, the user, the time, or data in a database.

| Aspect | Static response | Dynamic response |
|---|---|---|
| Source | A file such as `index.html` | Code (servlet or JSP) that builds the output |
| Content | Same for every request | Can differ per request |
| Server work | Copy the file | Run code, possibly query a database |
| Example | Company homepage with fixed text | Search results, logged-in user's dashboard |
| Technology | Plain HTML and CSS | Servlet, JSP |

Static example, served by Tomcat with no Java code:

```html
<!-- demoapp/index.html -->
<!DOCTYPE html>
<html>
<head><title>Demo App</title></head>
<body>
    <h1>Welcome to Demo App</h1>
    <p>This page never changes.</p>
</body>
</html>
```

Dynamic example, where the output depends on the request:

```java
// The response includes the current time and the name from the URL
String name = request.getParameter("name");
out.println("<h1>Hello, " + name + "</h1>");
out.println("<p>Time: " + LocalTime.now() + "</p>");
```

Most real applications mix both: static files for images, stylesheets, and fixed pages, and dynamic output for everything that depends on the user or the data.

---

## 3. Install Apache Tomcat Server

Apache Tomcat is an open-source servlet container. It is the most common server for learning and for small applications.

Prerequisites:

1. A JDK, version 17 or later for Tomcat 10.1. Check with `java -version`.
2. Set the `JAVA_HOME` environment variable to the JDK folder, because Tomcat uses it to find Java.

Steps on Windows:

1. Go to tomcat.apache.org and download **Tomcat 10.1** as a 64-bit Windows zip (or the installer).
2. Extract the zip to a simple path such as `C:\tomcat\apache-tomcat-10.1.x`. Avoid spaces in the path.
3. Start the server from a terminal in the `bin` folder:

```
cd C:\tomcat\apache-tomcat-10.1.x\bin
startup.bat
```

4. Open a browser and visit `http://localhost:8080`. The Tomcat welcome page should appear.
5. Stop the server with:

```
shutdown.bat
```

Steps on Linux or macOS:

```
cd /opt/tomcat/bin
chmod +x *.sh
./startup.sh
./shutdown.sh
```

Folder layout of the installation:

```
apache-tomcat-10.1.x/
├── bin/          startup and shutdown scripts
├── conf/         server.xml (port settings), tomcat-users.xml (manager logins)
├── lib/          Tomcat's own libraries, including the Servlet API
├── logs/         catalina.<date>.log: read this first when something fails
├── webapps/      deploy applications here (each folder or .war becomes an app)
└── work/         compiled JSP classes created by Tomcat
```

Deploying an application is as simple as copying a folder into `webapps`. Tomcat picks it up automatically, and the URL is `http://localhost:8080/<folder-name>/`.

Changing the port. If port 8080 is used by another program, edit `conf/server.xml`:

```xml
<Connector port="8081" protocol="HTTP/1.1"
           connectionTimeout="20000"
           redirectPort="8443" />
```

Enabling the manager web application for deploy and status pages (optional). Add a user to `conf/tomcat-users.xml`:

```xml
<tomcat-users xmlns="http://tomcat.apache.org/xml" version="1.0">
    <role rolename="manager-gui"/>
    <user username="admin" password="ChangeMe#2026" roles="manager-gui"/>
</tomcat-users>
```

Then visit `http://localhost:8080/manager/html`. Tomcat 10.1 restricts the manager app to localhost by default, and you should keep it that way on any shared machine.

Troubleshooting:

- Browser shows nothing: read the latest file in `logs`. A missing `JAVA_HOME` is the most common cause.
- "Port 8080 already in use": another server, often a previous Tomcat instance, is running. Stop it or change the port.
- Startup window closes immediately: run `startup.bat` from a terminal so the error stays visible.

---

## 4. First Web App with Static Response

The simplest web application is a folder containing HTML files. No Java code and no configuration file are required.

Step 1: create the folder structure:

```
demoapp/
└── index.html
```

Step 2: write the page:

```html
<!-- demoapp/index.html -->
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Demo App</title>
</head>
<body>
    <h1>My First Web App</h1>
    <p>This page is served as a static file.</p>
    <a href="about.html">About this app</a>
</body>
</html>
```

Step 3: add a second page for the link to follow:

```html
<!-- demoapp/about.html -->
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>About</title></head>
<body>
    <h1>About</h1>
    <p>Static pages do not run any Java code.</p>
    <a href="index.html">Back home</a>
</body>
</html>
```

Step 4: deploy by copying `demoapp` into `apache-tomcat-10.1.x/webapps/`.

Step 5: open `http://localhost:8080/demoapp/index.html`. The URL path after the port is the folder name, followed by the file path inside the folder.

What happens for each request:

```
GET /demoapp/index.html
  -> Tomcat finds the webapp named demoapp
  -> Tomcat finds index.html inside it
  -> Tomcat sends the file contents with Content-Type: text/html
```

A request for a missing file returns status 404 (Not Found). Tomcat shows its default 404 page.

Requesting a folder such as `http://localhost:8080/demoapp/` shows `index.html` automatically, because Tomcat treats `index.html` as the default welcome file.

---

## 5. Servlet Life Cycle

A **servlet** is a Java class that extends `HttpServlet`. The container controls its life cycle, which has three main phases.

Life cycle flow:

```
                         +-----------------------------+
 first request  -------> |  load class, create object  |   (once per servlet)
                         +--------------+--------------+
                                        |
                                        v
                         +-----------------------------+
                         |  init(ServletConfig)        |   (once, before any request)
                         +--------------+--------------+
                                        |
           +----------------------------+----------------------------+
           |                            |                            |
           v                            v                            v
  request 1: service()        request 2: service()         request N: service()
   -> doGet() or doPost()      -> doGet() or doPost()       -> doGet() or doPost()
           |
           v   (server shuts down or app is undeployed)
                         +-----------------------------+
                         |  destroy()                  |   (once, at the end)
                         +-----------------------------+
```

Full example that logs every phase:

```java
package com.example.web;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.atomic.AtomicInteger;

@WebServlet("/lifecycle")
public class LifeCycleServlet extends HttpServlet {

    // One instance serves all requests, so this field is shared between threads.
    // AtomicInteger makes increments safe when requests run at the same time.
    private final AtomicInteger requestCount = new AtomicInteger(0);

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);          // keep the default behaviour: stores the config
        System.out.println("init() called once: servlet instance created");
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int count = requestCount.incrementAndGet();
        System.out.println("service() call number " + count + " on thread "
                + Thread.currentThread().getName());
        super.service(request, response);   // dispatches to doGet, doPost, and so on
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<h1>Requests handled so far: " + requestCount.get() + "</h1>");
        }
    }

    @Override
    public void destroy() {
        System.out.println("destroy() called: servlet is being removed");
    }
}
```

Test sequence: open `http://localhost:8080/demoapp/lifecycle` several times and watch the Tomcat console:

```
init() called once: servlet instance created
service() call number 1 on thread http-nio-8080-exec-1
service() call number 2 on thread http-nio-8080-exec-2
service() call number 3 on thread http-nio-8080-exec-3
...
destroy() called: servlet is being removed
```

Points to remember:

- `init()` runs once. Use it for expensive setup such as loading configuration or opening a connection pool.
- `service()` runs for every request and decides which `doXxx` method to call based on the HTTP method.
- `destroy()` runs once, during shutdown. Use it to release resources.
- Several requests can run at the same time on different threads. Instance fields are shared, so either make them thread-safe or keep request data in local variables.
- A servlet is created lazily by default. Add `loadOnStartup` to create it at deployment time:

```java
@WebServlet(urlPatterns = "/lifecycle", loadOnStartup = 1)
public class LifeCycleServlet extends HttpServlet { /* ... */ }
```

---

## 6. Redirecting Responses to JSP and HTML Files

After processing a request, a servlet often needs to send the user to another page. There are two ways: a **redirect** and a **forward**. They look similar but behave differently.

Redirect with `sendRedirect`: the server tells the browser to make a new request to another URL. The browser's address bar changes. The request and its attributes are lost.

```java
@WebServlet("/go")
public class RedirectDemoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String target = request.getParameter("to");

        if ("html".equals(target)) {
            // Public static page in the web root
            response.sendRedirect(request.getContextPath() + "/about.html");
        } else if ("jsp".equals(target)) {
            // Public JSP page in the web root
            response.sendRedirect(request.getContextPath() + "/home.jsp");
        } else {
            response.sendRedirect(request.getContextPath() + "/index.html");
        }
    }
}
```

The browser receives a response like this and makes a second request:

```
HTTP/1.1 302 Found
Location: /demoapp/about.html
```

Forward with `RequestDispatcher.forward`: the server passes the same request and response to another resource inside the application. The browser's address bar stays the same, and request attributes are kept. This is how servlets pass data to JSP views.

```java
@WebServlet("/show")
public class ForwardDemoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("message", "Data prepared by the servlet");

        // The JSP lives in WEB-INF, so only forward() can reach it, not a direct URL
        RequestDispatcher dispatcher =
                request.getRequestDispatcher("/WEB-INF/views/home.jsp");
        dispatcher.forward(request, response);
    }
}
```

Supporting view `WEB-INF/views/home.jsp`:

```jsp
<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<body>
    <h1>Home</h1>
    <p>${requestScope.message}</p>
</body>
</html>
```

Comparing the two:

| Aspect | sendRedirect | forward |
|---|---|---|
| Where it happens | Browser makes a new request | Inside the server, same request |
| Address bar | Changes to the new URL | Stays the same |
| Request attributes | Lost | Available to the target page |
| Can target WEB-INF | No | Yes |
| Number of HTTP requests | Two | One |
| Typical use | After a form submission (PRG pattern, section 17) | Passing data to a JSP view |

Redirecting to a JSP file requires the JSP to be publicly accessible. For JSP pages that should only be shown through a servlet, use `forward`.

---

## 7. HttpSession

HTTP is stateless: each request is independent, and the server does not remember the previous one. An **HttpSession** stores data for one user across many requests. The container identifies the user with a cookie named `JSESSIONID`.

Login example, storing the user name in the session:

```java
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // Demo check only. Real applications verify the password against the database.
        if ("alice".equals(username) && "secret".equals(password)) {
            HttpSession session = request.getSession(true);   // create a session if none exists
            session.setAttribute("username", username);
            session.setMaxInactiveInterval(30 * 60);          // expire after 30 idle minutes
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/login.html?error=1");
        }
    }
}
```

Protected page that reads the session:

```java
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);   // do NOT create a new session here

        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }

        String username = (String) session.getAttribute("username");
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<h1>Dashboard</h1>");
            out.println("<p>Welcome back, " + username + "</p>");
            out.println("<a href='" + request.getContextPath() + "/logout'>Logout</a>");
        }
    }
}
```

Logout invalidates the session, which removes all its data on the server:

```java
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login.html");
    }
}
```

Important methods:

| Method | Purpose |
|---|---|
| `request.getSession()` | Returns the session, creating it if needed |
| `request.getSession(true)` | Same as above, made explicit |
| `request.getSession(false)` | Returns the session or null; never creates one |
| `session.setAttribute(name, value)` | Store an object |
| `session.getAttribute(name)` | Read an object, or null if absent |
| `session.removeAttribute(name)` | Remove one attribute |
| `session.setMaxInactiveInterval(seconds)` | Idle timeout |
| `session.invalidate()` | Destroy the session and all its data |

Sessions are stored in server memory by default. Two things to keep in mind:

1. Store only what you need, and never store large objects. Every active user takes up memory.
2. Do not put passwords or secrets in a session. Store an identifier, such as a user id, instead.

Cookie inspection in a browser's developer tools shows the `JSESSIONID` value. Deleting that cookie logs the user out in practice, because the server no longer finds the session.

---

## 8. Introduction to JSP

**JSP (JavaServer Pages)** is a text file with HTML and embedded Java. It is easier to write page layouts in JSP than in servlets, because the markup is the main content and the Java code is the exception.

A JSP file is compiled into a servlet the first time it is requested. Later requests run the compiled version, which is why JSP is as fast as a servlet after the first load.

First JSP page:

```jsp
<%-- demoapp/hello.jsp --%>
<%@ page language="java" contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.time.LocalDate" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Hello JSP</title>
</head>
<body>
    <h1>Hello from JSP</h1>

    <%-- This JSP comment is removed by the server and never reaches the browser --%>
    <!-- This HTML comment IS sent to the browser -->

    <p>Today is <%= LocalDate.now() %></p>

    <%
        for (int i = 1; i <= 3; i++) {
            out.println("<p>Line " + i + "</p>");
        }
    %>
</body>
</html>
```

Request `http://localhost:8080/demoapp/hello.jsp`. The first load is slower because Tomcat translates and compiles the page. Tomcat stores the generated servlet source and class under `work/Catalina/localhost/demoapp/org/apache/jsp/`, so you can inspect what JSP becomes.

Rough equivalent of the generated code (simplified):

```java
public final class hello_jsp extends HttpJspBase {
    public void _jspService(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        JspWriter out = pageContext.getOut();
        out.write("<!DOCTYPE html>\n<html>\n<head>...");
        out.print(LocalDate.now());
        // ... the loop from the scriptlet runs here ...
    }
}
```

Editing a JSP file does not require restarting Tomcat in development: Tomcat notices the change and recompiles the page on the next request, as long as auto-reload is enabled (the default for development in most IDE setups).

JSP advantages over servlets for pages:

- The HTML structure is visible and easy to edit.
- Designers can work on the layout without writing Java.
- Less boilerplate: no `out.println` for every line of markup.

Section 18 covers the JSP tag types in detail.

---

## 9. Servlet vs JSP

Both produce dynamic output. The difference is which part is the main content.

- A **servlet** is Java code with HTML written as strings. It is best for controller logic: reading input, calling business code, deciding what to do next.
- A **JSP** is HTML with Java embedded. It is best for presentation: showing data in a layout.

The same page written both ways:

Servlet version:

```java
@WebServlet("/greet-servlet")
public class GreetServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String name = request.getParameter("name");
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<html><body>");
            out.println("<h1>Hello, " + name + "</h1>");
            out.println("<p>Generated by a servlet</p>");
            out.println("</body></html>");
        }
    }
}
```

JSP version:

```jsp
<%-- greet.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<body>
    <h1>Hello, ${param.name}</h1>
    <p>Generated by a JSP</p>
</body>
</html>
```

Both URLs produce the same page for `?name=Priya`. The JSP is shorter for this page, but the servlet is clearer for logic-heavy code like this:

```java
@WebServlet("/discount")
public class DiscountServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        double amount = Double.parseDouble(request.getParameter("amount"));
        double discount = amount > 1000 ? amount * 0.10 : 0;

        request.setAttribute("finalAmount", amount - discount);
        request.getRequestDispatcher("/WEB-INF/views/price.jsp").forward(request, response);
    }
}
```

Comparison:

| Aspect | Servlet | JSP |
|---|---|---|
| Main nature | Java class | HTML page |
| Output written with | out.println or PrintWriter | Plain markup |
| Best for | Controllers, business decisions | Views, layouts |
| Compiled | Yes, by you | Yes, automatically by Tomcat |
| Easy to read the page structure | Hard | Easy |
| Easy to add logic | Easy | Awkward in large amounts |
| Mapped by | @WebServlet or web.xml | Its file path |

The usual rule in real projects: servlets handle the request and the logic, and JSP pages display the result. Section 19 shows this pattern.

---

## 10. MVC Using Servlet, JSP and JDBC

This section builds a working list page using the pattern that section 19 explains in theory. The data comes from the `employees` table of the JDBC notes.

Data access layer (Model), using the `Employee` class and `DBConfig` from the shared code:

```java
package com.example.web;

import com.example.jdbc.DBConfig;
import com.example.jdbc.Employee;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDao {

    public List<Employee> findAll() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT emp_id, name, department, salary FROM employees ORDER BY emp_id";

        try (Connection con = DBConfig.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                employees.add(new Employee(
                        rs.getInt("emp_id"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getBigDecimal("salary")));
            }
        }
        return employees;
    }
}
```

Controller, a servlet that gets data from the model and forwards to a view:

```java
package com.example.web;

import com.example.jdbc.Employee;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/employees")
public class EmployeeListServlet extends HttpServlet {

    private final EmployeeDao dao = new EmployeeDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Employee> employees = dao.findAll();           // Model
            request.setAttribute("employees", employees);       // hand data to the view
            request.getRequestDispatcher("/WEB-INF/views/employees.jsp")
                   .forward(request, response);                 // View
        } catch (SQLException e) {
            throw new ServletException("Could not load employees", e);
        }
    }
}
```

View, a JSP page that displays the list. It contains no SQL and no business logic:

```jsp
<%-- WEB-INF/views/employees.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Employees</title></head>
<body>
    <h2>Employees</h2>
    <table border="1" cellpadding="6">
        <tr>
            <th>ID</th><th>Name</th><th>Department</th><th>Salary</th>
        </tr>
        <c:forEach var="e" items="${employees}">
            <tr>
                <td>${e.id}</td>
                <td><c:out value="${e.name}"/></td>
                <td><c:out value="${e.department}"/></td>
                <td>${e.salary}</td>
            </tr>
        </c:forEach>
    </table>
    <p>Total: ${fn:length(employees)}</p>
</body>
</html>
```

The `fn:length` call needs the JSTL functions library. Add this line at the top of the file if you use it:

```jsp
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
```

Request flow:

```
Browser: GET /demoapp/employees
   |
   v
EmployeeListServlet (controller)
   |  calls dao.findAll()
   v
EmployeeDao (model) -- JDBC --> MySQL employees table
   |  returns List<Employee>
   v
EmployeeListServlet stores the list as a request attribute
   |  forward()
   v
employees.jsp (view) renders the HTML table
   |
   v
Browser shows the table
```

Using `<c:out>` for text values escapes characters such as `<` and `&`. Plain `${...}` output in JSP is not escaped, so names containing HTML would be interpreted by the browser. Prefer `c:out` for user-provided text.

---

## 11. Fundamentals of Client-Server Architecture

A web application is a **client-server** system. The client (usually a browser) asks for something, and the server provides it. This interaction is a request-response cycle over the **HTTP** protocol.

```
+-----------+                              +------------------+
|  Browser  |  ---- HTTP request --->      |  Server (Tomcat) |
|  (client) |  <--- HTTP response ---      |  (application)   |
+-----------+                              +--------+---------+
                                                    |
                                                    v
                                           +------------------+
                                           |  Database        |
                                           +------------------+
```

Example of the raw text exchanged for a login-form submission:

```
POST /demoapp/login HTTP/1.1
Host: localhost:8080
Content-Type: application/x-www-form-urlencoded
Content-Length: 29
Cookie: JSESSIONID=3F9A21C0B7E4D1F2

username=alice&password=secret
```

```
HTTP/1.1 302 Found
Location: /demoapp/dashboard
Set-Cookie: JSESSIONID=3F9A21C0B7E4D1F2; Path=/demoapp; HttpOnly
```

Parts of a request:

- **Method**: what the client wants to do (GET to read, POST to submit data).
- **URL**: which resource, plus optional query string such as `?name=Priya`.
- **Headers**: metadata such as the content type and cookies.
- **Body**: the data sent, for example form fields in a POST.

Parts of a response:

- **Status code**: the result (table below).
- **Headers**: metadata such as content type, location for redirects, and cookies to set.
- **Body**: the HTML, JSON, image, or other content.

Common status codes:

| Code | Meaning | Typical cause |
|---|---|---|
| 200 OK | Success | Page served normally |
| 302 Found | Redirect | `sendRedirect` |
| 400 Bad Request | Client sent invalid data | Missing required parameter |
| 401 Unauthorized | Login required | Protected page without login |
| 404 Not Found | No resource at this URL | Typo in the URL |
| 405 Method Not Allowed | Method not supported | POST to a servlet without doPost |
| 500 Internal Server Error | Exception in server code | Uncaught RuntimeException or SQL error |

Key property: HTTP is **stateless**. Each request stands alone. Features that need memory across requests, such as login, use cookies and sessions (section 7).

---

## 12. Introduction to Servlet

A servlet is a Java class that handles HTTP requests inside a servlet container. The Servlet API is provided by the `jakarta.servlet` packages.

Class hierarchy:

```
Servlet (interface)
   |
GenericServlet (abstract, protocol-independent)
   |
HttpServlet (abstract, HTTP-specific)   <- extend this for web applications
   |
your servlet, e.g. HelloServlet
```

Key types:

| Type | Role |
|---|---|
| `HttpServlet` | Base class with `doGet`, `doPost`, `doPut`, `doDelete` methods |
| `HttpServletRequest` | Information about the incoming request: parameters, headers, session |
| `HttpServletResponse` | Used to write the response: status, headers, output stream |
| `ServletException` | General servlet failure |

The simplest possible servlet:

```java
package com.example.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/simple")
public class SimpleServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("Hello from a servlet");
        }
    }
}
```

Deployment: compile the class into `WEB-INF/classes` (or let Maven or your IDE do it), then request `http://localhost:8080/demoapp/simple`.

Mapping with `web.xml` (the older method, still supported). Use this when you prefer configuration over annotations:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee
                             https://jakarta.ee/xml/ns/jakartaee/web-app_6_0.xsd"
         version="6.0">

    <servlet>
        <servlet-name>SimpleServlet</servlet-name>
        <servlet-class>com.example.web.SimpleServlet</servlet-class>
    </servlet>

    <servlet-mapping>
        <servlet-name>SimpleServlet</servlet-name>
        <url-pattern>/simple</url-pattern>
    </servlet-mapping>

    <welcome-file-list>
        <welcome-file>index.html</welcome-file>
    </welcome-file-list>
</web-app>
```

Annotations and `web.xml` do the same job. If both declare the same servlet, `web.xml` takes precedence. Modern projects usually choose annotations.

URL pattern forms:

```java
@WebServlet("/hello")          // exact match: /hello
@WebServlet("/users/*")        // path prefix: /users/anything
@WebServlet("*.do")            // extension match: anything ending in .do
```

Accessing request data. The request object gives access to the query string, form fields, and headers:

```java
String name = request.getParameter("name");        // ?name=... or form field
String method = request.getMethod();               // GET, POST, ...
String agent = request.getHeader("User-Agent");    // header value
String path = request.getRequestURI();             // /demoapp/simple
```

A servlet is a Java class, so it can use every standard library feature, including JDBC, collections, and streams.

---

## 13. Configure Apache Tomcat in Eclipse IDE

Eclipse can start and stop Tomcat, deploy applications, and show logs without manual copying. The following steps use Eclipse IDE for Enterprise Java and Web Developers.

Step 1: install the tools. Install a JDK 17 or later, and Eclipse for Enterprise Java and Web Developers from eclipse.org. Install Tomcat 10.1 separately, as in section 3.

Step 2: add the server to Eclipse.

1. Open the **Servers** view: Window, then Show View, then Servers. If nothing is listed, choose "No servers are available, click this link" to create one.
2. Select **New Server**, then **Apache**, then **Apache Tomcat v10.1 Server**.
3. Click **Next**. Browse to the Tomcat installation folder, for example `C:\tomcat\apache-tomcat-10.1.x`.
4. Select the JRE (JDK) to use, then click **Finish**.

Step 3: create a dynamic web project.

1. Choose File, then New, then **Dynamic Web Project**.
2. Name it `demoapp`.
3. Set the target runtime to **Apache Tomcat v10.1**. Keep the dynamic web module version at 6.0.
4. Finish, and accept the offer to open the web perspective.

Eclipse creates this structure. In recent versions the web content folder is `src/main/webapp`; in older versions it is `WebContent`:

```
demoapp/
├── src/                      <- Java source, for example com/example/web/*.java
├── src/main/webapp/          <- web content: HTML, JSP, WEB-INF
│   ├── index.html
│   └── WEB-INF/
│       └── web.xml           <- optional
└── build/classes             <- compiled output
```

Step 4: write the first servlet. Right-click `src`, then New, then Servlet. Eclipse can generate a class with `@WebServlet` annotations. Edit it as shown in section 12.

Step 5: run on the server. Right-click the project, then Run As, then **Run on Server**. Select the Tomcat server and click Finish. Eclipse deploys the application and opens a browser inside the IDE at the project URL.

Step 6: debugging and logs. Use the **Console** view for `System.out` output from servlets. Use the Servers view to restart or stop Tomcat, and right-click the server to open its log files.

Common problems:

| Symptom | Likely cause | Fix |
|---|---|---|
| HTTP 404 on your servlet | URL pattern or context path is wrong | Check the path after `/demoapp/` against `@WebServlet` |
| Servlet API classes not found | Runtime not set to Tomcat 10.1 | Project Properties, Targeted Runtimes |
| Changes do not appear | Old build still deployed | Right-click the server, then Clean, or republish |
| Port already in use | Another server on 8080 | Change the port in the server settings |
| `javax` import errors | Code written for Tomcat 9 | Use `jakarta` imports for Tomcat 10.1 |

---

## 14. First Servlet Web App with Dynamic Response

This is the first complete application where the response changes with each request. It reads a parameter from the URL and includes the current server time.

The servlet:

```java
package com.example.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;

@WebServlet("/hello")
public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String name = request.getParameter("name");
        if (name == null || name.isBlank()) {
            name = "Guest";
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><meta charset='UTF-8'><title>Hello</title></head>");
            out.println("<body>");
            out.println("<h1>Hello, " + escapeHtml(name) + "</h1>");
            out.println("<p>Server time: " + LocalTime.now() + "</p>");
            out.println("</body></html>");
        }
    }

    // Prevents user input from injecting HTML or script (cross-site scripting)
    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}
```

Test with different URLs:

```
http://localhost:8080/demoapp/hello
http://localhost:8080/demoapp/hello?name=Priya
http://localhost:8080/demoapp/hello?name=%3Cscript%3Ealert(1)%3C/script%3E
```

The third URL sends a script tag as input. Because of `escapeHtml`, the browser shows the text instead of running it.

Static HTML form to call the servlet, placed at `src/main/webapp/index.html` (or `demoapp/index.html`):

```html
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Greeting</title></head>
<body>
    <form action="hello" method="get">
        <label>Your name:
            <input type="text" name="name">
        </label>
        <button type="submit">Say hello</button>
    </form>
</body>
</html>
```

The form's `action="hello"` is relative. From `/demoapp/index.html` it resolves to `/demoapp/hello`.

Because the form uses `method="get"`, the name appears in the URL as `hello?name=Priya`. Section 15 explains when to choose GET or POST.

---

## 15. Servlet doGet() vs doPost()

HTTP defines several methods. The two used most in web forms are GET and POST.

| Aspect | GET | POST |
|---|---|---|
| Purpose | Retrieve data | Send data that changes something |
| Data location | Query string in the URL | Request body |
| Visible in address bar | Yes | No |
| Bookmarkable | Yes | No |
| Length limit | Limited by URL length | Effectively unlimited |
| Repeating the request | Safe | Browser may ask for confirmation |
| Servlet method | doGet | doPost |
| Typical use | Search, view a page | Register, login, place order |

The servlet chooses the method by overriding `doGet` or `doPost`. Each method is called only for matching HTTP requests.

A servlet supporting both, with a form that posts:

```java
package com.example.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/feedback")
public class FeedbackServlet extends HttpServlet {

    // GET: show the empty form
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<h2>Send feedback</h2>");
            out.println("<form method='post' action='feedback'>");
            out.println("  <textarea name='comment' rows='4' cols='40'></textarea><br>");
            out.println("  <button type='submit'>Send</button>");
            out.println("</form>");
        }
    }

    // POST: process the submitted data
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String comment = request.getParameter("comment");
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<h2>Thank you</h2>");
            out.println("<p>You wrote: " + (comment == null ? "" : comment) + "</p>");
        }
    }
}
```

What happens with the default behaviour: if a servlet does not override `doPost`, a POST request receives status 405 (Method Not Allowed). The base class `HttpServlet` provides this behaviour for each method you do not implement.

Test the difference with a tool such as `curl`:

```
curl "http://localhost:8080/demoapp/feedback?comment=hi"     -> doGet, data in URL
curl -X POST -d "comment=hi" http://localhost:8080/demoapp/feedback   -> doPost, data in body
```

Rule of thumb: use GET for reading, and POST for any action that creates, changes, or deletes data. A GET that changes data is dangerous because browsers, caches, and link prefetchers may repeat it.

Accessing the parameter is the same in both methods, because `getParameter` reads from either the query string or the form body.

---

## 16. Request Dispatching and forward() vs include()

A **RequestDispatcher** passes control from one resource to another inside the application. There are two operations.

- `forward()`: hands the whole request to another resource. The first resource stops writing output. Used for controller-to-view flow.
- `include()`: inserts the output of another resource into the current response, then control returns to the first resource. Used for shared fragments such as headers and footers.

Shared fragments with `include()`:

```jsp
<%-- WEB-INF/views/header.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<div style="background:#2c3e50;color:white;padding:10px">
    <strong>Demo App</strong>
</div>
```

```jsp
<%-- WEB-INF/views/footer.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<div style="border-top:1px solid #ccc;margin-top:20px;padding:10px">
    Copyright 2026 Demo App
</div>
```

A servlet that builds a page from parts:

```java
@WebServlet("/page")
public class PageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<html><body>");

        // include(): insert the header output here, then continue
        RequestDispatcher header = request.getRequestDispatcher("/WEB-INF/views/header.jsp");
        header.include(request, response);

        out.println("<h2>Main content</h2>");
        out.println("<p>This part is written by the servlet.</p>");

        RequestDispatcher footer = request.getRequestDispatcher("/WEB-INF/views/footer.jsp");
        footer.include(request, response);

        out.println("</body></html>");
    }
}
```

Caution: do not mix a `PrintWriter` obtained earlier with `include()` output in a way that changes the order. Writes and includes both go to the same response, so the order in the code is the order in the page.

Forward for a controller-to-view handoff:

```java
@WebServlet("/report")
public class ReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("title", "Monthly Report");
        request.setAttribute("total", 42);

        // forward(): the JSP produces the whole response
        request.getRequestDispatcher("/WEB-INF/views/report.jsp").forward(request, response);

        // Nothing may be written to the response after forward() returns.
        // Writing here would throw IllegalStateException.
    }
}
```

View file:

```jsp
<%-- WEB-INF/views/report.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<body>
    <h1>${requestScope.title}</h1>
    <p>Total items: ${requestScope.total}</p>
</body>
</html>
```

Quick comparison:

| Aspect | forward() | include() |
|---|---|---|
| Control | Does not come back | Comes back to the caller |
| Output | Target produces the response | Target output is added to the response |
| Response after the call | Must not write | Can keep writing |
| Typical use | Controller to view | Header, footer, widgets |
| Same request and response | Yes | Yes |
| Browser URL changes | No | No |

Another common use is `RequestDispatcher` for servlet-to-servlet calls. The target must be a servlet or JSP inside the same application, and the path starts with `/`.

---

## 17. Registration App using Servlet and JDBC

This section combines what you have learned into one application: a static form, a servlet that validates input, a JDBC insert with a PreparedStatement, password hashing, and a JSP result page.

Step 1: the static registration form, `demoapp/register.html`:

```html
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Register</title></head>
<body>
    <h2>Create an account</h2>
    <form action="register" method="post">
        <p><label>Name:
            <input type="text" name="name" required>
        </label></p>
        <p><label>Email:
            <input type="email" name="email" required>
        </label></p>
        <p><label>Password (8+ characters):
            <input type="password" name="password" minlength="8" required>
        </label></p>
        <button type="submit">Register</button>
    </form>
</body>
</html>
```

Step 2: the servlet that processes the form:

```java
package com.example.web;

import com.example.jdbc.DBConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final int MYSQL_DUPLICATE_KEY = 1062;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = trimOrNull(request.getParameter("name"));
        String email = trimOrNull(request.getParameter("email"));
        String password = request.getParameter("password");

        // Server-side validation: never trust the browser alone
        if (name == null || email == null || password == null || password.length() < 8) {
            request.setAttribute("error", "Please fill every field. Password needs 8+ characters.");
            forwardToResult(request, response);
            return;
        }

        // Hash the password. Never store plain text.
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());

        String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";

        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email.toLowerCase());
            ps.setString(3, hash);
            ps.executeUpdate();

            request.setAttribute("message", "Registration successful. Welcome, " + name + "!");

        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_DUPLICATE_KEY) {
                request.setAttribute("error", "That email is already registered.");
            } else {
                // Log the details for developers, show a safe message to the user
                log("Registration failed", e);
                request.setAttribute("error", "Something went wrong. Please try again later.");
            }
        }

        forwardToResult(request, response);
    }

    private void forwardToResult(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/register-result.jsp")
               .forward(request, response);
    }

    private String trimOrNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
```

Step 3: the result page, `WEB-INF/views/register-result.jsp`:

```jsp
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Registration</title></head>
<body>
    <c:choose>
        <c:when test="${not empty error}">
            <p style="color:red"><c:out value="${error}"/></p>
            <p><a href="register.html">Try again</a></p>
        </c:when>
        <c:otherwise>
            <p style="color:green"><c:out value="${message}"/></p>
            <p><a href="login.html">Go to login</a></p>
        </c:otherwise>
    </c:choose>
</body>
</html>
```

Step 4: login verification. The same password hash is checked with `BCrypt.checkpw`:

```java
package com.example.web;

import com.example.jdbc.DBConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginAuthServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        String sql = "SELECT name, password FROM users WHERE email = ?";

        try (Connection con = DBConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email == null ? "" : email.trim().toLowerCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && BCrypt.checkpw(password, rs.getString("password"))) {
                    HttpSession session = request.getSession(true);
                    session.setAttribute("username", rs.getString("name"));
                    response.sendRedirect(request.getContextPath() + "/dashboard");
                    return;
                }
            }
        } catch (SQLException e) {
            log("Login query failed", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        // Same message whether the email or the password was wrong
        response.sendRedirect(request.getContextPath() + "/login.html?error=1");
    }
}
```

Step 5: deploy and test: copy the project into Tomcat (or run it from Eclipse), then:

1. Open `http://localhost:8080/demoapp/register.html`.
2. Submit a new user. Expect the green success message.
3. Submit the same email again. Expect "That email is already registered."
4. Check the table in MySQL. The `password` column contains a value beginning with `$2a$`, which is a BCrypt hash, not the original password.

Design points worth knowing:

- Validation happens on the server. Browser `required` attributes are a convenience only.
- The PreparedStatement protects against SQL injection, as shown in the JDBC notes.
- The duplicate-email check uses the error code 1062, which requires the `UNIQUE` constraint on the `email` column.
- The response after a POST is a forward here. Using a redirect after a successful POST (the Post-Redirect-Get pattern) is safer: a refresh does not submit the form again. Passing the success message to the next page then needs a session attribute or a query parameter.

Post-Redirect-Get version of the success path:

```java
// Instead of forwarding after success:
HttpSession session = request.getSession();
session.setAttribute("flash", "Registration successful. Welcome, " + name + "!");
response.sendRedirect(request.getContextPath() + "/register-done.jsp");
```

The page then reads and removes the flash message:

```jsp
<%
    String flash = (String) session.getAttribute("flash");
    session.removeAttribute("flash");   // show the message only once
%>
<p><c:out value="${empty flash ? 'No message' : flash}"/></p>
```

Note that scriptlets are used there only to demonstrate the session. In real pages, a small servlet or filter would read the flash attribute and set it as a request attribute.

---

## 18. JSP Tags and Web App using JSP

A JSP page can contain several kinds of tags. Each one has a specific job.

| Tag type | Syntax | Purpose |
|---|---|---|
| Scriptlet | `<% ... %>` | Java statements executed for each request |
| Expression | `<%= ... %>` | Java expression whose value is written to the page |
| Declaration | `<%! ... %>` | Fields and methods added to the generated servlet class |
| Directive | `<%@ ... %>` | Settings for the page: content type, imports, taglib |
| Comment | `<%-- ... --%>` | Removed by the server; never sent to the browser |
| Standard action | `<jsp:... />` | Built-in XML tags: include, forward, useBean, setProperty, getProperty |
| Expression Language | `${ ... }` | Short syntax to read data from scopes and beans |
| JSTL | `<c:... >` | Standard tag library: loops, conditions, output escaping |

Complete example page showing each type:

```jsp
<%-- WEB-INF/views/profile.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%!
    // Declaration: a method added to the generated servlet class
    private String greeting(String name) {
        return "Welcome, " + name;
    }
%>

<%-- JSP comment: not sent to the browser --%>
<!-- HTML comment: IS sent to the browser -->

<html>
<head><meta charset="UTF-8"><title>Profile</title></head>
<body>

    <%-- Standard action: insert another page's output --%>
    <jsp:include page="/WEB-INF/views/header.jsp" />

    <%-- Scriptlet: Java code executed for each request --%>
    <%
        String user = (String) session.getAttribute("username");   // implicit object: session
        if (user == null) {
            user = "guest";
        }
        List<String> tips = Arrays.asList("Keep your password private", "Log out on shared computers");
    %>

    <%-- Expression: value written directly into the page --%>
    <h2><%= greeting(user) %></h2>
    <p>HTTP method used: <%= request.getMethod() %></p>

    <%-- Expression Language: shorter, and handles null safely --%>
    <p>Logged in as: ${sessionScope.username}</p>
    <p>Request parameter, if any: <c:out value="${param.topic}"/></p>

    <%-- JSTL conditional --%>
    <c:if test="${empty sessionScope.username}">
        <p><a href="login.html">Please log in</a></p>
    </c:if>

    <%-- JSTL loop over a Java List created in the scriptlet --%>
    <h3>Tips</h3>
    <ul>
        <c:forEach var="tip" items="<%= tips %>">
            <li><c:out value="${tip}"/></li>
        </c:forEach>
    </ul>

    <%-- Counting loop --%>
    <ol>
        <c:forEach var="i" begin="1" end="3">
            <li>Step ${i}</li>
        </c:forEach>
    </ol>

</body>
</html>
```

Header fragment included above, `WEB-INF/views/header.jsp`:

```jsp
<%@ page contentType="text/html;charset=UTF-8" %>
<div style="background:#34495e;color:white;padding:8px">Demo App Header</div>
```

Expression Language details:

- `${sessionScope.username}` reads a session attribute. Other scopes are `requestScope`, `applicationScope`, and `pageScope`.
- `${param.name}` reads a request parameter. `${header['User-Agent']}` reads a header.
- Missing values show as an empty string instead of "null". Empty checks are written as `${empty x}`.
- EL calls getters automatically: `${employee.name}` calls `getName()`.

Using a JavaBean with `useBean` and `setProperty`. A bean is a class with a no-argument constructor and getters and setters:

```java
package com.example.web;

public class UserBean {
    private String name;
    private int age;

    public UserBean() { }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
}
```

```jsp
<%-- WEB-INF/views/bean-demo.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:useBean id="user" class="com.example.web.UserBean" scope="request" />
<jsp:setProperty name="user" property="*" />   <%-- copies matching request parameters --%>

<p>Name: ${user.name}</p>
<p>Age: ${user.age}</p>
```

A form that posts `name` and `age` to this page through a forward, or a request URL such as `bean-demo.jsp?name=Priya&age=28`, fills the bean. `property="*"` matches parameter names to setter names. Type conversion is automatic for `int` and `String`.

Implicit objects available in every scriptlet and expression:

| Object | Type | Use |
|---|---|---|
| request | HttpServletRequest | Parameters, attributes, headers |
| response | HttpServletResponse | Headers, cookies, redirects |
| session | HttpSession | Per-user data |
| application | ServletContext | Application-wide data |
| out | JspWriter | Writing output |
| pageContext | PageContext | Access to all scopes |
| config | ServletConfig | Servlet initialization parameters |
| exception | Throwable | Only in error pages marked `isErrorPage="true"` |

Good JSP practice in modern projects: keep scriptlets short or absent, use EL and JSTL for output and loops, and move Java logic into servlets or beans. Scriptlets make pages harder to maintain and are discouraged in new code.

Error page example:

```jsp
<%-- WEB-INF/views/error.jsp --%>
<%@ page isErrorPage="true" contentType="text/html;charset=UTF-8" %>
<h2>Something went wrong</h2>
<p>Please try again later.</p>
```

Register it in `web.xml` so that uncaught exceptions use this page:

```xml
<error-page>
    <exception-type>java.lang.Throwable</exception-type>
    <location>/WEB-INF/views/error.jsp</location>
</error-page>
```

---

## 19. Introduction to MVC

**MVC (Model-View-Controller)** is a way to organize an application by responsibility:

- **Model**: data and business rules. Classes such as `Employee`, and DAO classes that talk to the database.
- **View**: presentation only. JSP pages that display data.
- **Controller**: receives requests, calls the model, chooses the view. Servlets.

```
                   +-----------------+
   request  -----> |   Controller    |  (Servlet)
                   |  decides what   |
                   +---+---------+---+
                       |         |
            uses model |         | selects view
                       v         v
              +----------+   +-----------+
              |  Model   |   |   View    |  (JSP)
              | (DAO,    |   | shows the |
              |  beans)  |   |  result   |
              +----+-----+   +-----+-----+
                   |               |
                   v               v
               database         HTML response
```

Why separate these responsibilities:

- A change to the database layout touches only the model.
- A change to the page design touches only the view.
- Business rules can be tested without a browser or a database, by giving the model plain Java inputs.
- Several views can display the same data, for example a web page and a JSON API.

Example without MVC: a single servlet mixes everything.

```java
// Anti-pattern: SQL, business rules, and HTML in one method
@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
    try (Connection con = DBConfig.getConnection();
         Statement st = con.createStatement();
         ResultSet rs = st.executeQuery("SELECT name, salary FROM employees")) {
        PrintWriter out = response.getWriter();
        out.println("<table>");
        while (rs.next()) {
            double bonus = rs.getDouble("salary") * 0.1;   // business rule inside the view code
            out.println("<tr><td>" + rs.getString("name") + "</td><td>" + bonus + "</td></tr>");
        }
        out.println("</table>");
    } catch (SQLException e) {
        throw new IOException(e);
    }
}
```

Same feature with MVC: the business rule moves to the model, the query stays in the DAO, the servlet controls flow, and the JSP renders.

Model, with the business rule:

```java
package com.example.web;

import com.example.jdbc.Employee;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BonusCalculator {

    private static final BigDecimal BONUS_RATE = new BigDecimal("0.10");

    public BigDecimal bonusFor(Employee employee) {
        return employee.getSalary()
                       .multiply(BONUS_RATE)
                       .setScale(2, RoundingMode.HALF_UP);
    }
}
```

Controller:

```java
@WebServlet("/bonuses")
public class BonusServlet extends HttpServlet {

    private final EmployeeDao dao = new EmployeeDao();
    private final BonusCalculator calculator = new BonusCalculator();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Map<Employee, BigDecimal> bonuses = new LinkedHashMap<>();
            for (Employee e : dao.findAll()) {
                bonuses.put(e, calculator.bonusFor(e));
            }
            request.setAttribute("bonuses", bonuses);
            request.getRequestDispatcher("/WEB-INF/views/bonuses.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Could not calculate bonuses", e);
        }
    }
}
```

View:

```jsp
<%-- WEB-INF/views/bonuses.jsp --%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<html>
<body>
    <h2>Bonus report</h2>
    <table border="1">
        <tr><th>Name</th><th>Salary</th><th>Bonus</th></tr>
        <c:forEach var="entry" items="${bonuses}">
            <tr>
                <td><c:out value="${entry.key.name}"/></td>
                <td>${entry.key.salary}</td>
                <td>${entry.value}</td>
            </tr>
        </c:forEach>
    </table>
</body>
</html>
```

Recommended project layout for an MVC web application:

```
src/main/java/com/example/
├── jdbc/                   <- DBConfig, data classes used by the model
├── web/                    <- servlets (controllers), DAO classes, business rules
│   ├── EmployeeListServlet.java     controller
│   ├── BonusServlet.java            controller
│   ├── EmployeeDao.java             model (data access)
│   └── BonusCalculator.java         model (business rule)
src/main/webapp/
├── index.html
└── WEB-INF/views/                   views (JSP)
```

Frameworks such as Spring MVC implement the same pattern with annotations: `@Controller` replaces the servlet, `@Service` and `@Repository` replace the model classes, and the view resolver locates the JSP. Learning servlets and JSP first makes those frameworks much easier to understand, because the request-response flow is the same underneath.

### Note for C++ Background

C++ has no standard web server or servlet model. A comparable application is usually written with a framework such as Crow, Drogon, or Pistache, or behind a reverse proxy such as nginx that forwards requests to a C++ program over FastCGI or a custom protocol. Java's servlet container does much of the infrastructure work in C++ code: it accepts connections, parses HTTP, manages threads, and maps URLs to classes. The closest C++ concept to a servlet is a handler function or object that receives a request and a response, and the closest concept to JSP is a template engine such as Inja or a server-side template language. Session handling in C++ is usually implemented by the application itself, typically with a cookie holding an identifier and a server-side map, which is the same idea as HttpSession.
