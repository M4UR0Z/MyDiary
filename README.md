
## MyDiary

MyDiary is a simple program for managing a personal diary, written entirely in Java.
This version is designed with Java Swing for the user interface (stay tuned for JavaFX release incomig...),
powered by the [H2 database](https://www.h2database.com/html/main.html) for storing data.

It can run on any JVM, starting with JDK 11, although JDK 17 and later are recommended.

When you first run the program, it creates an empty database, setting the default password to 's3cr3t'.
It is highly recommended to change it via
 - *|Settings| -> |Change Password*|

from the bottom command bar.
<br>

#### Security info
The program will prompts for a password upon startup, required to connect to the internal database,
*but keep in mind that it is not designed to secure data*, but rather as an **utility** 
(personal diary, activity log and so on).
