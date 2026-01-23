# Isolation Lab Guide

This module demonstrates database isolation levels and concurrency anomalies using Spring Transactions.

## Prerequisites
- The application must be running on `http://localhost:8080`
- Use two separate terminal windows to simulate concurrent transactions

## Initial Data
The database is pre-loaded with:
- Stock ID: 1, Product: "Notebook", Quantity: 10

## Scenario A: Dirty Read (READ_UNCOMMITTED)
**Concept:** Transaction A makes a change but hasn't committed yet. Transaction B reads that uncommitted change (which is dangerous if A rolls back).

### Steps:
1. **Terminal 1** - Start the dirty write (will sleep 10s then rollback):
   ```bash
   curl -X POST http://localhost:8080/api/isolation/dirty-read/start
   ```

2. **Terminal 2** - Immediately (within 10 seconds) read the stock:
   ```bash
   curl http://localhost:8080/api/isolation/dirty-read/read
   ```

**What to expect:**
- Terminal 1: Transaction starts, updates quantity to 999, sleeps 10s, then rolls back
- Terminal 2: Should read quantity = 999 (the uncommitted value) if called during the sleep
- After rollback, the actual quantity remains 10

**Logs to watch:**
- "Transaction A: Updated quantity to 999, now sleeping for 10 seconds..."
- "Transaction B: Read quantity = 999" (if read during sleep)
- "Transaction A: Woke up, now throwing RuntimeException to force rollback"

## Scenario B: Non-Repeatable Read (READ_COMMITTED)
**Concept:** Transaction A reads a row. Transaction B updates that row and commits. Transaction A reads the row again and gets a different value.

### Steps:
1. **Terminal 1** - Start the non-repeatable read test (will sleep 10s between reads):
   ```bash
   curl -X POST http://localhost:8080/api/isolation/non-repeatable/start
   ```

2. **Terminal 2** - Immediately update the stock:
   ```bash
   curl -X POST http://localhost:8080/api/isolation/non-repeatable/update
   ```

**What to expect:**
- Terminal 1: Reads quantity (should be 10), sleeps 10s, reads again
- Terminal 2: Updates quantity to 50 and commits immediately
- Terminal 1: Second read should show 50 (different from first read) - NON-REPEATABLE READ DETECTED

**Logs to watch:**
- "Transaction A: Read 1 = 10"
- "Transaction B: Update committed immediately"
- "Transaction A: Read 2 = 50"
- "Transaction A: NON-REPEATABLE READ DETECTED! Values changed between reads."

## Scenario C: Phantom Read
**Concept:** Transaction A counts rows (e.g., "How many products have qty > 5?"). Transaction B inserts a NEW product. Transaction A counts again and sees the count changed (a "Phantom" row appeared).

### Steps:
1. **Terminal 1** - Start the phantom read test (will sleep 10s between counts):
   ```bash
   curl -X POST http://localhost:8080/api/isolation/phantom/start
   ```

2. **Terminal 2** - Immediately insert a new stock:
   ```bash
   curl -X POST http://localhost:8080/api/isolation/phantom/insert
   ```

**What to expect:**
- Terminal 1: Counts stocks with quantity > 5 (initially 1 - Notebook), sleeps 10s, counts again
- Terminal 2: Inserts new stock (Tablet, quantity 20) which qualifies (quantity > 5)
- Terminal 1: Second count should be 2 (different from first count) - PHANTOM READ DETECTED

**Logs to watch:**
- "Transaction A: Count 1 = 1"
- "Transaction B: Insert committed"
- "Transaction A: Count 2 = 2"
- "Transaction A: PHANTOM READ DETECTED! Row count changed between reads."

## Reset Data
To reset the database to initial state:
```bash
curl -X POST http://localhost:8080/api/isolation/reset
```

## Isolation Levels Demonstrated
1. **READ_UNCOMMITTED:** Allows dirty reads (Scenario A)
2. **READ_COMMITTED:** Prevents dirty reads but allows non-repeatable reads (Scenario B)
3. **REPEATABLE_READ:** Prevents non-repeatable reads but allows phantom reads (not explicitly shown)
4. **SERIALIZABLE:** Prevents all anomalies (not shown in this lab)

## Notes
- H2 Database supports all standard isolation levels
- The sleep durations (10 seconds) give you time to run the second command
- All endpoints return immediately (they start background threads for long-running transactions)
- Check the application console for detailed transaction logs
