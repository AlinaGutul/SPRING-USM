# Ride Sharing Application

## Implemented User Stories

### 1. User Management Subsystem

#### User Registration and Authentication
- **User Registration**: As a new user, I want to register an account so that I can access the system’s features.

#### Profile Management
- **Profile Update**: As a user, I want to update my profile information (e.g., name, email) so that I can keep my account up-to-date.
- **Upgrade to Driver**: As a user, I want to be able to upgrade to a driver so that I can create rides.

#### Driver-Specific Information
- **Provide Additional Information**: As a driver, I want to provide additional information (e.g., years of experience, vehicle registration number) to upgrade my profile and offer rides.
- **Downgrade to User**: As a driver, I want to be able to downgrade to a regular user so that I can stop being a driver.

---

### 2. Ride Management Subsystem

#### Ride Creation
- **Create Ride Offer**: As a driver, I want to create a ride offer with details such as route, departure time, and available seats so that passengers can view and book my ride.

#### Ride Search and View
- **View Ride Details**: As a passenger, I want to view the details of a ride, including departure time, route, and driver information, so that I can make an informed decision before booking a seat.
- **View Ride Details**: As a driver, I want to view the details of a ride, including departure time, route, and driver information, so that I can make an informed decision before booking a seat.

#### Ride Management for Drivers
- **Manage Rides**: As a driver, I want to access a dashboard to manage my created rides so that I can track bookings.
- **Update Ride Status**: As a driver, I want to update the status of my rides (e.g., upcoming, ongoing, completed) so that passengers can see accurate information.

---

### 3. Booking Management Subsystem

- **Book a Seat**: As a passenger, I want to book a seat in an available ride so that I can secure my spot.
- **View Pending Bookings**: As a passenger, I want to see my pending ride bookings so that I can track which requests are still awaiting confirmation.
- **Book a Seat**: As a driver, I want to book a seat in an available ride so that I can secure my spot.
- **View Pending Bookings**: As a driver, I want to see my pending ride bookings so that I can track which requests are still awaiting confirmation.

#### Booking Approval and Rejection
- **View Pending Ride Requests**: As a driver, I want to view my pending ride requests so that I can track which requests are still awaiting my approval.
- **Approve/Reject Bookings**: As a driver, I want to approve or reject passenger booking requests so that I can maintain control over who joins my ride.

#### Booked Ride Management
- **Manage Booked Rides (Passenger)**: As a passenger, I want to manage my booked rides from a dashboard so that I can keep track of my upcoming trips.
- **View Booked Rides (Driver)**: As a driver, I want to view all my booked rides so that I can plan my schedule effectively.
---

### 4. Review and Rating Subsystem

#### Leave a Review
- **Post-Ride Review**: As a passenger, I want to leave a review for the driver after a ride so that I can share my experience with other users.

#### View Reviews and Ratings
- **View Driver Reviews (Passenger)**: As a passenger, I want to view reviews of a driver before booking a ride so that I can feel confident about my safety.
- **View Driver Reviews (Driver)**: As a driver, I want to view reviews of other drivers before booking a ride so that I can feel confident about my safety.

---

### 5. Vehicle Management Subsystem

#### Vehicle Registration
- **Register Vehicle**: As a driver, I want to register my vehicle, including details like make, model, and registration number, so that passengers can see information about my vehicle.

#### Vehicle Search
- **View Models by Vendor**: As a driver, I want to view all available vehicle models from a specific vendor so that I can browse vehicle options.

## Setting Up the Local Database Using Docker Compose

### Prerequisites
- Docker
- Docker Compose

### Steps

1. **Clone the Repository:** Ensure you have the latest code on your machine.
2. **Create a `.env` File:** In the root directory, add a `.env` file with these variables:
   ```
   DB_USERNAME=your_custom_username
   DB_PASSWORD=your_custom_password
   DB_PORT=5432
   DB_NAME=your_database_name
   ```
3. **Run Docker Compose:** Start the container by running:
    ```
    docker-compose up
    ```
4. **Stop Database:** When finished, the container can be stopped by running:
    ```
    docker-compose down
    ```
   
## Difference Between Statement and PreparedStatement in JDBC
### 1. **SQL Injection Vulnerability:**
      ``Statement`` is prone to SQL injection because it dynamically constructs queries by concatenating user input,
      while ``PreparedStatement`` precompiles queries and securely binds parameters.


Vulnerable Code Using Statement:
```java
String maliciousInput = "1 OR 1=1";
Statement statement = connection.createStatement();
String query = "SELECT * FROM users WHERE id = " + maliciousInput;
ResultSet rs = statement.executeQuery(query);
// Executes: SELECT * FROM users WHERE id = 1 OR 1=1
```

Secure Code Using PreparedStatement:
```java
String userInput = "1";
String query = "SELECT * FROM users WHERE id = ?";
PreparedStatement preparedStatement = connection.prepareStatement(query);
preparedStatement.setInt(1, Integer.parseInt(userInput));
ResultSet rs = preparedStatement.executeQuery();
```

### 2. **Performance and Caching:**
   - **Statement:** Each query is sent to the database as a new string. The database parses, compiles, and executes the <br/>
   query every time, which can be inefficient for repetitive queries.
   - **PreparedStatement:** Queries are precompiled once and stored in a cache. Subsequent executions reuse the cached <br/>
   query plan, significantly improving performance



### 3. **Code Readability and Maintainability:**
   Using PreparedStatement makes your code cleaner and reduces errors when handling dynamic queries.

Using Statement:
```java
String query = "INSERT INTO users (id, name, email) VALUES (" + userId + ", '" + userName + "', '" + userEmail + "')";
```
Using PreparedStatement:
```java
String query = "INSERT INTO users (id, name, email) VALUES (?, ?, ?)";
PreparedStatement preparedStatement = connection.prepareStatement(query);
preparedStatement.setInt(1, userId);
preparedStatement.setString(2, userName);
preparedStatement.setString(3, userEmail);
```

### 4. **Batch Execution:**
   The ```PreparedStatement``` interface supports batch execution, which allows you to execute multiple SQL statements in a 
   single database connection. This feature is especially useful when inserting, updating, or deleting large amounts of 
   data, as it reduces the number of database round trips and improves performance.

**Key Advantages:**

- **Improved Performance:** Multiple SQL statements are sent to the database in a single batch, reducing the overhead of multiple network calls.
- **Simpler Code:** No need to execute each SQL statement individually.
- **Reduced Latency:** Fewer interactions between the application and the database server.

**Example:**
```java
    public static void main(String[] args) {
        String jdbcUrl = "jdbc:postgresql://localhost:5432/database";
        String dbUser = "user";
        String dbPassword = "password";

        try (Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)) {
            String query = "INSERT INTO users (first_name, last_name, email) VALUES (?, ?, ?)";
            PreparedStatement preparedStatement = connection.prepareStatement(query);

            // Add first batch
            preparedStatement.setString(1, "Maria");
            preparedStatement.setString(2, "Procopii");
            preparedStatement.setString(3, "maria.pr@example.com");
            preparedStatement.addBatch();

            // Add second batch
            preparedStatement.setString(1, "Alex");
            preparedStatement.setString(2, "Procopii");
            preparedStatement.setString(3, "alex.pr@example.com");
            preparedStatement.addBatch();

            // Execute batch
            int[] affectedRows = preparedStatement.executeBatch();
            System.out.println("Batch executed successfully. Rows affected: " + affectedRows.length);

        } catch (SQLException e) {
           ...
        }
    }
```

# DatabaseUtils Utility Class: Comparison of Approaches (a) and (b)

## **Approach (a): Using `Object... args`**
### **Advantages:**
1. **Ease of Use**: Developers can pass parameters directly in a variadic way, making the API user-friendly.
2. **Readability**: The method signature is clean and concise.
3. **Compatibility**: Works well for most use cases involving simple parameter bindings.

### **Disadvantages:**
1. **Flexibility**: Limited flexibility in handling complex statements, such as those requiring conditional parameter binding or advanced settings.
2. **Error Prone**: The order and types of arguments must strictly match the placeholders in the query, increasing the risk of runtime errors.

---

## **Approach (b): Using `Consumer<PreparedStatement>`**
### **Advantages:**
1. **Flexibility**: Exposes the `PreparedStatement` to the caller, allowing for custom and dynamic parameter bindings.
2. **Advanced Use Cases**: Suitable for scenarios where additional configuration of the `PreparedStatement` is required.

### **Disadvantages:**
1. **Complexity**: Adds an extra layer of complexity for the caller, as they now need to handle parameter bindings manually.
2. **Risk of Misuse**: Exposing the `PreparedStatement` directly could lead to misuse, such as forgetting to bind required parameters or altering the statement improperly.

---

## **When to Use Which?**
- **Approach (a)** is ideal for straightforward and common use cases where simplicity and readability are priorities.
- **Approach (b)** is better for advanced scenarios requiring greater flexibility and control over the `PreparedStatement`.

---

# DataSource vs. DriverManager

## **DriverManager**
### **Advantages:**
1. **Simple to Use**: Suitable for small-scale applications with minimal database connections.
2. **Lightweight**: No additional setup is required beyond registering the driver.

### **Disadvantages:**
1. **Connection Management**: Does not provide connection pooling, which can lead to inefficiencies in larger applications.
2. **Scalability**: Inefficient for high-concurrency environments due to the overhead of creating and closing connections.

---

## **DataSource**
### **Advantages:**
1. **Connection Pooling**: Supports connection pooling, improving performance in high-load environments.
2. **Configuration**: Allows centralized configuration for database properties, improving maintainability.
3. **Resource Management**: Reduces the overhead of repeatedly creating and destroying database connections.

### **Disadvantages:**
1. **Setup Complexity**: Requires additional configuration and setup compared to `DriverManager`.
2. **Overhead**: Adds an abstraction layer that may be unnecessary for small applications.

---

# Summary
- Use **DriverManager** for simple, small-scale projects.
- Use **DataSource** for scalable and high-performance applications requiring efficient connection management.