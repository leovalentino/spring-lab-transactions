# Spring Core Lab Guide

This project demonstrates advanced Spring Core concepts through practical examples.

## Prerequisites
- Java 21
- Maven
- Spring Boot 3.2+

## Running the Application
```bash
mvn spring-boot:run
```

## Experiments

### 1. Bean Lifecycle Lab
**Endpoint:** `GET http://localhost:8080/api/lifecycle`

**What to look for in logs:**
The exact order of execution should be:
1. Constructor called
2. BeanNameAware: Bean name is lifecycleBean
3. BeanPostProcessor.postProcessBeforeInitialization
4. @PostConstruct called
5. InitializingBean.afterPropertiesSet() called
6. BeanPostProcessor.postProcessAfterInitialization
7. @PreDestroy called (on shutdown)
8. DisposableBean.destroy() called (on shutdown)

**Curl Command:**
```bash
curl http://localhost:8080/api/lifecycle
```

### 2. Proxy & Transaction Trap
**Trap Scenario:** `GET http://localhost:8080/api/transaction/trap`
**Fix Scenario:** `GET http://localhost:8080/api/transaction/fix`

**What to look for in logs:**
- **Trap:** Notice that when calling `innerMethod()` directly via `this`, the `@Transactional(propagation = Propagation.REQUIRES_NEW)` annotation is ignored. Both methods run in the same transaction, and the exception may affect the outer transaction.
- **Fix:** When calling `innerMethod()` through the proxy (self-injection), the transaction is properly suspended and a new one is created. The exception in the inner method should roll back only its own transaction, not the outer one.

**Curl Commands:**
```bash
# Trap scenario
curl http://localhost:8080/api/transaction/trap

# Fix scenario
curl http://localhost:8080/api/transaction/fix
```

### 3. Scopes & Concurrency
**Endpoint:** `GET http://localhost:8080/api/concurrency`

**What to look for in logs:**
1. A unique UUID is generated for each HTTP request
2. The main request thread can access the UserContext bean
3. The background thread may fail to access the request-scoped bean, demonstrating that request-scoped beans are tied to the HTTP request lifecycle and thread context

**Curl Command:**
```bash
curl http://localhost:8080/api/concurrency
```

### 4. Rollback Rules (Checked vs. Unchecked)
**Runtime Exception (Rolls back):** `GET http://localhost:8080/api/transaction/rollback/runtime`
**Checked Exception (Commits):** `GET http://localhost:8080/api/transaction/rollback/checked`
**Forced Rollback:** `GET http://localhost:8080/api/transaction/rollback/forced`

**What to look for in logs:**
1. **Runtime Exception:** Product is saved, then RuntimeException is thrown. The transaction is rolled back, so the product should NOT exist in the database.
2. **Checked Exception:** Product is saved, then Exception is thrown. By default, Spring doesn't roll back on checked exceptions, so the product SHOULD exist in the database.
3. **Forced Rollback:** Using `@Transactional(rollbackFor = Exception.class)` forces rollback even for checked exceptions.

**Curl Commands:**
```bash
# Runtime exception (rolled back)
curl http://localhost:8080/api/transaction/rollback/runtime

# Checked exception (committed)
curl http://localhost:8080/api/transaction/rollback/checked

# Forced rollback
curl http://localhost:8080/api/transaction/rollback/forced
```

### 5. Programmatic Transactions (TransactionTemplate)
**Endpoint:** `GET http://localhost:8080/api/transaction/programmatic`

**What to look for in logs:**
1. Non-transactional operations before and after the database operation
2. The transaction scope is limited to just the database save operation
3. This reduces the time the database connection is held, improving performance

**Curl Command:**
```bash
curl http://localhost:8080/api/transaction/programmatic
```

### 6. Propagation Zoo (Transaction Propagation Types)
**SUPPORTS (No Active Transaction):** `GET http://localhost:8080/api/prop/supports/none`
**SUPPORTS (With Active Transaction):** `GET http://localhost:8080/api/prop/supports/active`
**NOT_SUPPORTED:** `GET http://localhost:8080/api/prop/notsupported`
**MANDATORY (Fail):** `GET http://localhost:8080/api/prop/mandatory/fail`
**MANDATORY (Success):** `GET http://localhost:8080/api/prop/mandatory/success`
**NEVER (Fail):** `GET http://localhost:8080/api/prop/never/fail`
**NEVER (Success):** `GET http://localhost:8080/api/prop/never/success`
**NESTED:** `GET http://localhost:8080/api/prop/nested`

**What to look for in logs:**
1. **SUPPORTS (No Active):** Transaction Active should be `false`. The method runs non-transactionally.
2. **SUPPORTS (With Active):** Transaction Active should be `true`. The method joins the existing transaction.
3. **NOT_SUPPORTED:** When called from a transaction, the transaction is suspended (Active=`false` inside method), then resumes afterwards.
4. **MANDATORY (Fail):** Should throw an exception because no transaction exists. Mandatory requires an existing transaction.
5. **MANDATORY (Success):** Should succeed because called from within a transaction.
6. **NEVER (Fail):** Should throw an IllegalTransactionStateException because a transaction exists. Never must not be called within a transaction.
7. **NEVER (Success):** Should succeed because no transaction exists. The method runs non-transactionally.
8. **NESTED:** Creates a savepoint. When an exception occurs in the nested method, only the nested operations are rolled back, while the parent transaction continues and commits.

**Curl Commands:**
```bash
# SUPPORTS without transaction
curl http://localhost:8080/api/prop/supports/none

# SUPPORTS with transaction
curl http://localhost:8080/api/prop/supports/active

# NOT_SUPPORTED (suspends transaction)
curl http://localhost:8080/api/prop/notsupported

# MANDATORY (should fail)
curl http://localhost:8080/api/prop/mandatory/fail

# MANDATORY (should succeed)
curl http://localhost:8080/api/prop/mandatory/success

# NEVER (should fail)
curl http://localhost:8080/api/prop/never/fail

# NEVER (should succeed)
curl http://localhost:8080/api/prop/never/success

# NESTED (savepoint rollback)
curl http://localhost:8080/api/prop/nested
```

### 7. Transaction Synchronization (Ghost Event Problem)
**Good Implementation (No Error):** `GET http://localhost:8080/api/transaction/synchronization/good`
**Good Implementation (With Error):** `GET http://localhost:8080/api/transaction/synchronization/good-error`
**Bad Implementation (No Error):** `GET http://localhost:8080/api/transaction/synchronization/bad`
**Bad Implementation (With Error):** `GET http://localhost:8080/api/transaction/synchronization/bad-error`

**What to look for in logs:**
1. **Good Implementation:** Email is sent only in `afterCommit()`, which runs after the transaction commits. If an error occurs, the email is never sent.
2. **Bad Implementation:** Email is sent immediately, even if the transaction rolls back later, causing a "ghost event" (false positive notification).

**Curl Commands:**
```bash
# Good implementation - no error
curl http://localhost:8080/api/transaction/synchronization/good

# Good implementation - with error
curl http://localhost:8080/api/transaction/synchronization/good-error

# Bad implementation - no error
curl http://localhost:8080/api/transaction/synchronization/bad

# Bad implementation - with error
curl http://localhost:8080/api/transaction/synchronization/bad-error
```

### 8. Isolation Lab (Database Isolation Levels)
**Comprehensive guide:** See `LAB_GUIDE_ISOLATION.md` for detailed instructions on running concurrent transaction scenarios.

**Available endpoints:**
- Dirty Read (READ_UNCOMMITTED): `POST /api/isolation/dirty-read/start` and `GET /api/isolation/dirty-read/read`
- Non-Repeatable Read (READ_COMMITTED): `POST /api/isolation/non-repeatable/start` and `POST /api/isolation/non-repeatable/update`
- Phantom Read: `POST /api/isolation/phantom/start` and `POST /api/isolation/phantom/insert`
- Reset Data: `POST /api/isolation/reset`

**What to learn:**
1. **Dirty Read:** Reading uncommitted changes that may be rolled back
2. **Non-Repeatable Read:** Seeing different values for the same row within a transaction
3. **Phantom Read:** Seeing different numbers of rows that match a condition within a transaction

### 9. Virtual Threads (Java 21)
**Endpoint:** `GET http://localhost:8080/api/virtual`

**What to look for in logs:**
1. The thread name should indicate it's a virtual thread (look for "VirtualThread" in the name)
2. `Thread.currentThread().isVirtual()` should return `true`
3. The endpoint sleeps for 1 second, but with virtual threads, this doesn't block platform threads

**Curl Command:**
```bash
curl http://localhost:8080/api/virtual
```

## Additional Notes
- H2 Console is available at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

## Project Structure
Each module is organized in its own package:
- `lifecycle`: Bean lifecycle demonstrations
- `transaction`: Transaction propagation examples
- `scope`: Request scope and concurrency examples
- `virtual`: Virtual threads integration
