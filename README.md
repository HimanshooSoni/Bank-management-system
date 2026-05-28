# 🏦 JavaCore National Bank — Bank Management System

> A complete Java project showcasing **core + advanced Java concepts**, designed for resume and interview demonstrations.

---

## 📁 Project Structure

```
BankManagementSystem/
├── src/com/bank/
│   ├── model/
│   │   ├── Account.java          ← Abstract base class (OOP, Encapsulation)
│   │   ├── SavingsAccount.java   ← Inheritance + Method Overriding
│   │   ├── CheckingAccount.java  ← Polymorphism
│   │   └── Transaction.java      ← Immutable class + Enum
│   ├── exception/
│   │   ├── BankException.java          ← Custom checked exception (base)
│   │   ├── AccountNotFoundException.java
│   │   └── InsufficientFundsException.java
│   ├── util/
│   │   ├── Repository.java       ← Generic interface <T, ID>
│   │   └── AccountRepository.java← Generic implementation + Streams
│   ├── pattern/
│   │   ├── BankConfig.java       ← Singleton Pattern (Bill Pugh)
│   │   ├── TransactionObserver.java ← Observer Pattern (interface)
│   │   └── ObserverFactory.java  ← Concrete observers + Factory
│   ├── service/
│   │   ├── BankService.java      ← Core logic (synchronized, Streams)
│   │   ├── InterestScheduler.java← Multithreading (ExecutorService, Future)
│   │   └── FileReportService.java← File I/O (BufferedWriter, NIO)
│   └── main/
│       └── BankDemo.java         ← Demo runner (main method)
├── build.sh                      ← Build & run script
└── README.md
```

---

## 🚀 How to Run

**Requirements:** Java 17+ installed

```bash
# Option 1: Using build script (Linux/Mac)
chmod +x build.sh
./build.sh

# Option 2: Manual compile + run
mkdir -p out
find src -name "*.java" | xargs javac -d out
cd out
java com.bank.main.BankDemo
```

---

## ✅ Java Concepts Demonstrated

### 🔷 Core Java

| Concept | Where Used | What to Say in Interview |
|---|---|---|
| **Abstract Classes** | `Account.java` | "Account is abstract — you can't create a plain account, only Savings or Checking. This enforces correct usage." |
| **Inheritance** | `SavingsAccount`, `CheckingAccount` | "Both extend Account and inherit deposit/withdraw logic, but override behavior where needed." |
| **Polymorphism** | `BankDemo` line ~120 | "Same `calculateInterest()` call, different result per type at runtime — that's runtime polymorphism." |
| **Encapsulation** | All model classes | "All fields are private. Balance can only change through deposit/withdraw — business rules enforced." |
| **Interfaces** | `Repository`, `TransactionObserver` | "Interfaces define contracts. Any class implementing Repository must provide all CRUD methods." |
| **Enums** | `Transaction.Type`, `Transaction.Status` | "Enums prevent magic strings — I can't accidentally pass 'DEPOSITT' instead of Type.DEPOSIT." |
| **Custom Exceptions** | `exception/` package | "I created a checked exception hierarchy. BankException → AccountNotFoundException. Callers are forced to handle them." |
| **Collections** | `HashMap`, `LinkedList`, `ArrayList` | "HashMap for O(1) account lookup by number. LinkedList for transaction history (fast head insertions)." |
| **Generics** | `Repository<T, ID>` | "The Repository interface works for any type — I could use it for Account, Transaction, or Customer." |
| **Optional** | `findById()` in repository | "Optional avoids NullPointerException. Instead of returning null, I return Optional.empty()." |

### 🔶 Advanced Java

| Concept | Where Used | What to Say in Interview |
|---|---|---|
| **Streams + Lambda** | `AccountRepository`, `BankService` | "I use streams to filter active accounts, group by type, find max balance — all without for-loops." |
| **Singleton Pattern** | `BankConfig.java` | "Bill Pugh singleton — thread-safe without synchronized overhead, using the JVM class loading guarantee." |
| **Observer Pattern** | `TransactionObserver`, `ObserverFactory` | "When a transaction happens, SMS, Email, and FraudDetection are all notified. BankService doesn't know their details — loose coupling." |
| **Multithreading** | `InterestScheduler.java` | "ExecutorService manages a thread pool. I use Callable+Future when I need a result, Runnable when I don't." |
| **synchronized** | `BankService.deposit/withdraw` | "synchronized ensures only one thread modifies a balance at a time — prevents race conditions." |
| **AtomicInteger** | `InterestScheduler` | "AtomicInteger is thread-safe without synchronized — compare-and-swap under the hood." |
| **CompletableFuture** | `processAccountsInParallel()` | "CompletableFuture lets me run multiple account processes in parallel and join when all are done." |
| **File I/O** | `FileReportService.java` | "try-with-resources automatically closes BufferedWriter even if an exception occurs — no resource leaks." |
| **NIO (java.nio)** | `Files.writeString()`, `Paths.get()` | "NIO is the modern approach. Files.writeString is cleaner than creating FileWriter + BufferedWriter manually." |

---

## 💬 Common Interview Questions & Answers

**Q: Why use an abstract class instead of an interface for Account?**
> "Account has shared state (balance, accountNumber) and partial behavior (deposit/withdraw). An interface can't hold state. Abstract class is the right choice when you want to share both data and logic across subclasses."

**Q: What's the difference between Callable and Runnable?**
> "Runnable.run() returns void and can't throw checked exceptions. Callable.call() returns a value via Future and can throw exceptions. I use Callable in InterestScheduler because I need to know how many accounts were processed."

**Q: Why CopyOnWriteArrayList for observers?**
> "Observers can be added/removed while transactions are happening on other threads. CopyOnWriteArrayList makes reads thread-safe by working on a snapshot copy during iteration — no ConcurrentModificationException."

**Q: What's the Bill Pugh Singleton?**
> "The static inner class SingletonHolder is only loaded when getInstance() is called — lazy initialization. And since class loading in Java is thread-safe, no synchronized keyword is needed. It's the most efficient singleton approach."

**Q: What design patterns did you use?**
> "Three patterns: Singleton (BankConfig — one config globally), Observer (transaction notifications — loose coupling), and Repository (data access abstraction — the service doesn't care how data is stored)."

---

## 📊 Sample Output

```
╔════════════════════════════════════════════════════════════╗
║     JAVACORE NATIONAL BANK - SYSTEM BOOT                  ║
╚════════════════════════════════════════════════════════════╝

🏦 Bank Config (Singleton): Bank: JavaCore National Bank (JCB001) | Fee: 0.1%

👂 Registering observers (SMS, Email, Fraud Detection)...

📋 Creating accounts...
✅ Account created: [SAVINGS] ACC123456 | Holder: Alice Johnson | Balance: $5000.00

💰 Performing transactions...
  📱 SMS ALERT: DEPOSIT of $2000.00 on account ACC123456. Balance: $7000.00
  📧 EMAIL: Transaction receipt sent for TXN#A1B2C3D4
  🚨 FRAUD ALERT: Large transaction detected! $15000.00 on ACC789012

⏰ [InterestWorker-1] Running interest job...
  Interest applied: $280.00 to account ACC123456
```

---

*Built to demonstrate Java 17+ features including pattern matching, text blocks, and sealed classes readiness.*
