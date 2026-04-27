# Project Report: Client-Server Directory Application for School of ICT (UW-CST)

## 1. Abstract
This report details the design and implementation of a client-server application developed for the School of ICT at the University of Rwanda's College of Science and Technology (UR-CST). The application provides a decentralized way for teachers and students to retrieve contact information from a centralized directory. Using Java, the system implements a multithreaded server leveraging standard TCP socket connections to handle multiple concurrent clients efficiently. The resulting system effectively centralizes information management while offering a robust interface for diverse directory queries.

## 2. Introduction
### 2.1. Background
The School of ICT at the University of Rwanda's College of Science and Technology (UR-CST) consists of four distinct departments along with a central IT administration. Accurate and accessible contact information for both students and employees is vital for seamless communication across these departments.

### 2.2. Problem Statement
Currently, contact data—Department number, First Name, Last Name, Phone Number, and Email Address—is maintained in a central database. However, there is a clear need for a flexible, concurrent, remote-access solution allowing users (both students and teachers) to query this central server without directly interacting with the base administration system. The application must support inquiries based on a combination of names and department numbers, manage multiple clients concurrently, and safely handle invalid search attempts or record-not-found scenarios.

## 3. Implementation
The solution was implemented as a Java client-server application utilizing standard TCP Sockets and multi-threading for concurrency.

### 3.1. Central Server and Database Representation
The `CentralDirectory` class acts as the proxy for the centralized database, constructed as an in-memory repository (via Java Collections Framework `List`) of `PersonRecord` objects. Each record encapsulates the required fields: department number, first and last name, email address, and phone number. This mock database exposes querying functionality, allowing filtering by full name or by a combination of department number and last name.

### 3.2. Multithreaded Server Architecture
The server side is implemented in `SocketCstServerService` and utilizes `java.net.ServerSocket` to listen for incoming connections on a designated port (default 5050). To ensure that multiple clients are accommodated concurrently, the server utilizes a thread pool mechanism via `Executors.newCachedThreadPool()`. Each time an incoming client `Socket` connection is accepted from the main thread, the connection socket is dispatched to a `ClientHandler` `Runnable` which executes asynchronously within the thread pool. 

### 3.3. Client Application Structure
The `SocketCstClient` acts as the user's interface, providing a streamlined and interactive console menu covering 7 operations. Depending on the user's input, standard arguments are combined into `Request` objects, which encode the payload and are forwarded across the wire through `DirectoryClientConnection`. Responses from the server—which may include value payloads, lists, or explicit error reports—are deserialized and presented accurately in the console.

### 3.4. Communication Protocol and Error Handling
Data communication is built over standard `BufferedReader` and `PrintWriter` layers operating over the native TCP sockets socket streams. It utilizes a custom strict string-based Wire Format. The protocol inherently factors in error management: `ClientHandler` processes argument validation and missing database records seamlessly, safely escalating invalid checks into `Response.error(...)` objects. These explicit error messages ensure the client immediately surfaces readable contexts (e.g., *No person found with last name ...*) without crashing the application.

## 4. Discussion: Advantages of Sockets + Threads
The selected design pattern for server concurrency heavily impacts application scalability and efficiency. Implementing **Sockets + Threads**—specifically via `ExecutorService`—provides the following core advantages for this project:

1. **True Concurrency and Responsiveness**: Dispatching each client payload to a separate thread ensures that I/O operations (which are blocking by nature) do not freeze the main acceptance loop. If one client connection suffers from high latency, it entirely avoids blocking the server thread from accepting other incoming clients.
2. **Minimal Overlay/Protocol Overhead**: Unlike relying on Java RMI (Remote Method Invocation) or broader RPC frameworks that necessitate complex boilerplate definitions, extensive interface abstractions (e.g. stubs and skeletons, or `rmiregistry` configuration), plain TCP Sockets combined with Threads carry significantly lower protocol overhead. It is straightforward and gives precise low-level control of data serialization over the loopback interface or LAN.
3. **Thread Pool Resource Efficiency**: Utilizing `Executors.newCachedThreadPool()` optimally recycles threads according to process demand, avoiding the intensive instantiation cost of manually spinning up a new unmanaged `Thread(...)` for every short-lived connection.
4. **Isolative Resilience**: By separating clients into bounded runnables, a runtime exception thrown within a particular `ClientHandler`'s execution loop is completely isolated. Consequently, erratic inputs from poorly formatted clients won't fatally terminate the primary `SocketCstServerService` listener.

## 5. Conclusions
The constructed client-server directory thoroughly guarantees the project directives for the UR-CST School of ICT. TCP Sockets orchestrate reliable, streamlined data transmission between distributed clients and the central hub, while the thread pool implementation satisfies the necessity for strong, multi-client concurrency. The implemented architectural pattern forms a resilient, extensible foundation that allows straightforward future adjustments, such as easily transitioning from an embedded collection framework to an absolute SQL database repository under the same multithreaded network wrapper.
