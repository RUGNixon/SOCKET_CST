# Socket_CST

Simple Java TCP client-server application for the University of Rwanda CST directory assignment.

## Features

- TCP socket communication between client and server
- Threaded server that can handle multiple clients at the same time
- Swing client interface with:
  - connection controls
  - full directory table
  - lookup forms for email and phone number
  - department browser
  - activity feed
- Swing server dashboard with:
  - start and stop controls
  - connection count
  - activity log
- Console client and console server still available
- Requests for email address by:
  - first name + last name
  - last name + department number
- Requests for phone number by:
  - first name + last name
  - last name + department number
- Request for all employees/students in a department
- Automatic fetch of the full central directory when the client connects
- Clear error messages when a record is not found

## Project Structure

- `src/com/ur/socketcst/common`: shared models and text protocol helpers
- `src/com/ur/socketcst/server`: central server and threaded client handler
- `src/com/ur/socketcst/client`: console client

## Compile

From the project folder:

```powershell
if (Test-Path out) { Remove-Item -Recurse -Force out }
New-Item -ItemType Directory -Path out | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object FullName
javac -d out $sources
```

## Run the Server GUI

```powershell
java -cp out com.ur.socketcst.server.SocketCstServerGui
```

## Run the Client GUI

```powershell
java -cp out com.ur.socketcst.client.SocketCstClientGui
```

## Run the Console Server

```powershell
java -cp out com.ur.socketcst.server.SocketCstServer
```

Optional custom port:

```powershell
java -cp out com.ur.socketcst.server.SocketCstServer 6060
```

## Run the Console Client

```powershell
java -cp out com.ur.socketcst.client.SocketCstClient
```

Optional host and port:

```powershell
java -cp out com.ur.socketcst.client.SocketCstClient 127.0.0.1 6060
```

## Sample Departments

- `1` Network Engineering
- `2` Information Systems
- `3` Computer Science
- `4` Software Engineering
