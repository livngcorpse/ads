# Global Financial Transaction Routing & Risk Detection System

A real-time financial transaction processing system built with custom data structures for routing, storage, analytics, and risk detection.

## 📚 Overview

This system simulates a production-grade financial transaction processing platform with custom implementations of fundamental data structures. It demonstrates practical applications of:

- **Graph Theory** for optimal transaction routing
- **Hash Tables** for high-performance account storage and lookup
- **Segment Trees** for real-time analytics and pattern detection
- **Heaps** for risk-based transaction prioritization
- **Union-Find** for fraud network detection

## 🏗️ Architecture

```
src/
├── graph/              # Graph data structure and routing algorithms
├── hashing/            # Custom HashMap and Bloom Filter implementations
├── trees/              # Segment Tree for analytics
├── heap/               # Max Heap for risk detection
├── disjointset/        # Union-Find for fraud network detection
├── model/              # Domain models (Account, Transaction, etc.)
├── engine/             # Business logic and workflow engine
├── utils/              # Utility classes and constants
└── Main.java           # Application entry point
```

## 📦 Data Structures

### 1. Graph (src/graph/)
**Purpose:** Transaction routing and fraud pattern detection

**Complexity:**
- Add Node: O(1)
- Add Edge: O(1)
- Dijkstra's Algorithm: O((V + E) log V)
- Bellman-Ford: O(VE)

**Features:**
- Weighted directed graph using adjacency list
- Shortest path computation
- Negative cycle detection for fraud patterns

### 2. Hash Table (src/hashing/)
**Purpose:** Account and transaction storage

**Complexity:**
- Put: O(1) average
- Get: O(1) average
- Remove: O(1) average

**Features:**
- Chaining-based collision handling
- Dynamic resizing
- Bloom Filter for fast fraud pre-check

### 3. Segment Tree (src/trees/)
**Purpose:** Real-time transaction analytics

**Complexity:**
- Build: O(n)
- Update: O(log n)
- Query: O(log n)

**Features:**
- Range sum queries
- Maximum transaction value queries
- Support for dynamic updates

### 4. Max Heap (src/heap/)
**Purpose:** Risk-based transaction prioritization

**Complexity:**
- Insert: O(log n)
- Extract Max: O(log n)
- Peek: O(1)

**Features:**
- Priority-based transaction processing
- Risk score tracking

### 5. Union-Find (src/disjointset/)
**Purpose:** Fraud network and suspicious account group detection

**Complexity:**
- Find: O(α(n)) amortized (inverse Ackermann)
- Union: O(α(n)) amortized
- Path compression and union by rank optimization

**Features:**
- Connected component detection
- Fraud network analysis

## 🔄 Transaction Workflow

```
1. User initiates transaction (e.g., A → B, ₹50,000)
   ↓
2. HashMap fetches sender and receiver account details
   ↓
3. Graph computes optimal routing path using Dijkstra
   ↓
4. Segment Tree analyzes recent transaction patterns
   ↓
5. Risk Engine computes risk score using Max Heap
   ↓
6. Decision: ALLOW / FLAG / BLOCK
```

## 🎯 Features

| Feature | Description |
|---------|-------------|
| Add Account | Register new accounts with initial balances |
| Add Route | Define transaction paths with costs |
| Perform Transaction | Execute transactions with full validation |
| Compute Shortest Path | Find optimal routing between accounts |
| Detect Suspicious Behavior | Identify fraud patterns and anomalies |
| Display Analytics | View system statistics and trends |
| Show Flagged Accounts | List accounts under suspicion |
| Random Generator | Generate test transactions |

## 🚀 Getting Started

### Prerequisites

- Java Development Kit (JDK) 8 or higher
- Maven or Gradle (optional, for dependency management)

### Building and Running

```bash
# Compile all source files
javac -d out src/**/*.java

# Run the application
java -cp out Main
```

Or using the provided build script:

```bash
./build.sh    # Linux/Mac
build.bat     # Windows
```

### Running Tests

```bash
# Run with sample transactions
java -cp out Main
```

## 📊 Sample Transaction

```
Transaction: Account A → Account B (₹50,000)

Processing Steps:
1. HashMap: Fetch Account A and Account B details
2. Graph: Compute shortest path (A → C → B)
3. Segment Tree: Query recent activity (last 100 transactions)
4. Heap: Compute risk score = 25.5

Result:
- Route: A → C → B (Distance: 250)
- Risk Score: 25.5 (LOW)
- Decision: ALLOW
```

## 🔒 Risk Scoring

Transactions are scored based on:
- Amount exceeding account balance
- Unusual routing patterns
- Negative cycles in transaction graph
- Historical fraud patterns

**Risk Levels:**
- **LOW (0-30):** Allowed immediately
- **MEDIUM (31-60):** Flagged for review
- **HIGH (61-80):** Blocked and flagged
- **CRITICAL (81-100):** Automatically blocked with alert

## 🛠️ Custom Implementations

All data structures are implemented from scratch:

- **Graph.java**: Custom adjacency list implementation
- **HashMapCustom.java**: Hash table with chaining
- **BloomFilter.java**: Probabilistic data structure
- **SegmentTree.java**: Range query tree
- **MaxHeap.java**: Priority queue implementation
- **UnionFind.java**: Disjoint set with optimizations

## 📝 License

MIT License - See LICENSE file for details.

## 👨‍💻 Author

Built as a demonstration of data structure applications in financial systems.
