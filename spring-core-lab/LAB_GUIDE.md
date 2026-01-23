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

### 4. Virtual Threads (Java 21)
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
