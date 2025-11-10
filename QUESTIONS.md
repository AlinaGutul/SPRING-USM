## Application Context configuration

### 1. What is the difference between the @Configuration, @Component and @Service annotations ?

* @Component - makes the class to be managed by spring and are autodetected through classpath scanning.
* @Configuration - class contains bean definitions, can define beans using the @Bean annotation.
* @Service - used to annotate service layer classes. It indicates that the class contains business logic and is
functionally identical to @Component, but its use improves the readability and clarity of the code, emphasizing the role of the class.

### 2. How can we customize the component scanning process ?

Using @ComponentScan annotation which will allows you to define the base packages for component scanning 
and apply filters to include or exclude specific components.

### 3. What value will a property have if it is defined in two different profiles both of which are active ?

If a property is defined in two different profiles that are both active, 
the value of the property will depend on the order in which the profiles are processed.

Example:
```java
spring.profiles.active=dev,prod
```
Since prod is listed after dev, Spring Boot will use the value from application-prod.properties

### 4. Why would we use factory beans instead of regular beans ?

It's a design matter and depends on the architecture. If we have classes with static factory methods, 
we are able to omit adding unnecessary constructors breaking the design just to fit a DI framework.

### 5. How can we override any property defined in any .properties file ?

We can override it by passing the property through command line.

### 6. Does PostDestruct get called for a prototype scope bean ?

For prototype bean @PreDestroy method is not invoked. Spring manages the full lifecycle of Singleton beans 
but with Prototype beans, the destruction or cleanup falls outside of Spring’s responsibility.

## Autoconfiguration

### 1. What is the difference between regular configuration and autoconfiguration ?

* Regular Configuration is written explicitly by using `@Configuration` classes. Requires manual setup of beans and dependencies.

Example:
```java
@Configuration
public class MyConfig {
    @Bean
    public MyService myService() {
        return new MyService();
    }
}
```

* Auto-Configuration automatically configures beans based on the classpath, existing beans, or property settings. 
Uses `@Conditional` annotations for conditional bean creation.

Example:
```java
@Configuration
@ConditionalOnClass(DataSource.class)
public class DataSourceAutoConfiguration {
    @Bean
    public DataSource dataSource() {
        return new HikariDataSource();
    }
}
```

### 2. Would all conditional annotations on bean definitions work in regular configuration classes ?

All conditional annotations (`@ConditionalOnClass`, `@ConditionalOnMissingBean`, `@ConditionalOnProperty`, etc.) 
work in regular configuration classes.

Example:
```java
@Configuration
public class MyConfig {
    @Bean
    @ConditionalOnProperty(name = "my.feature.enabled", havingValue = "true")
    public MyFeature myFeature() {
        return new MyFeature();
    }
}
```

### 3. How can we customize the auto-configuration process ?

1. **Override Beans**
   Defining a bean with the same name or type to replace an auto-configured bean.

2. **Property Customization**
   Adjusting properties in `application.properties` or `application.yml`.
   ```properties
   server.port=9090
   spring.datasource.url=jdbc:mysql://localhost:3306/mydb
   ```

3. **Exclude Auto-Configuration**
    - Using `@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})`.
   ```java
   @SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
   public class MyApplication {
   }
   ```

4. **Custom Conditions**
   Defining custom conditions for beans.
   ```java
   public class OnCustomCondition implements Condition {
       @Override
       public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
           return "true".equals(context.getEnvironment().getProperty("custom.condition.enabled"));
       }
   }
   ```

### 4. What is the condition that causes a tomcat server to start on port 8080 when the application starts ?

Tomcat is included as the default server with `spring-boot-starter-web` with default port (`8080`).

   To change it:
   ```properties
   server.port=9090
   ```
Auto-Configuration Condition for it is the presence of `org.apache.catalina.startup.Tomcat` on the classpath which triggers
the auto-configuration of Tomcat.

### 5. Find a way to debug autoconfiguration on application startup.

We can enable debug logs by adding the following property to `application.properties`:
```properties
debug=true
```

### 6. What information can you see ?
- This will show **enabled** and **disabled** auto-configurations during startup and will provide details on why 
- certain configurations were applied or skipped.

Example Logs:
```
Positive matches:
-----------------
DataSourceConfiguration.Hikari matched:
  - @ConditionalOnClass found required class 'com.zaxxer.hikari.HikariDataSource' (OnClassCondition)
  - @ConditionalOnProperty (spring.datasource.type=com.zaxxer.hikari.HikariDataSource) matched (OnPropertyCondition)

Negative matches:
-----------------
CassandraAutoConfiguration:
  Did not match:
     - @ConditionalOnClass did not find required class 'com.datastax.oss.driver.api.core.CqlSession' (OnClassCondition)
```

### 7. Try and find a way to disable the auto configuration based on the conditions.

1. **Globally Disable**:
   Using `spring.autoconfigure.exclude`:
   ```properties
   spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
   ```

2. **Programmatically Disable**:
   ```java
   @SpringBootApplication(exclude = {HibernateJpaAutoConfiguration.class})
   public class MyApplication {
   }
   ```

3. **Custom Conditions**:
   Writing custom conditions to disable specific beans or configurations dynamically.

## Introduction to Spring Test

### 1. How can we configure the application context when running tests with @SpringBootTest annotation ?

1. Specify classes which we want to be present in the context:
```java
@SpringBootTest(classes = {CustomTestConfig.class})
```
2. Overriding properties:
```java
@SpringBootTest(properties = {"spring.datasource.url=...."})
```
3. Using different profile:
```java
@SpringBootTest
@ActiveProfiles("test")
```
4. Using @MockBean and @SpyBean to override the beans present in context.

### 2. How can you exclude auto-configuration from a test?

1. Using @EnableAutoConfiguration
```java
@EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class})
public class TestConfig {
}
```
2. Using spring.autoconfigure.exclude in test properties using @SpringBootTest
```java
@SpringBootTest(properties = "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration")
class MyTest {
}
```
3. Using spring.autoconfigure.exclude in test properties using application.properties in test folder
```java
spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
```

### 3. How many application contexts can be cached when running tests? 

By default 32 or the number specified in `spring.test.context.cache.maxSize`

### 4. What are the side effects if we increase the cache size ?

The benefit is the improved performance, tests will run faster, but the drawback is higher memory usage.

### 5. What would be the side effects if there was no caching ?

This will lead to new context for every test method which will ensures complete isolation between tests. Can be useful
in scenarios with shared state issues, but tests will run slower because the context must be reloaded for every test,
even if it’s identical to a previous one.

### 6. Can @MockBean be used if the bean is not already defined in the application context?

Yes, this mock bean will be added to the context. In cases when is already present, the bean will be overwritten by this mock bean.

### Exercises:
### 1. Create a simple test case (doesn’t need to be application logic related) that shows how dirty context can affect the correctness of tests.
The problem can occur if we change the state of a singleton bean. 

Example:
```java
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ItemService {
    private final List<String> items = new ArrayList<>();

    public void addItem(String item) {
        items.add(item);
    }

    public List<String> getItems() {
        return new ArrayList<>(items);
    }

    public void clearItems() {
        items.clear();
    }
}
```
```java
@SpringBootTest
class ItemServiceTest {

    @Autowired
    private ItemService itemService;

    @Test
    void testAddItem() {
        itemService.addItem("item");
        final List<String> items = itemService.getItems();
        
        assertEquals(1, items.size());
        assertEquals("item", items.get(0));
    }

    @Test
    void testListIsInitiallyEmpty() {
        List<String> items = itemService.getItems();
        
        assertEquals(0, items.size());
    }
}
```
In this example the second test might fail because first test adds an item in the list. As we cannot guarantee
the order in which tests will be executed, we can have failed tests.
To resolve this problem we can use `@DirtiesContext` which will indicate that the application context has been modified
in a way that it should be considered "dirty" and needs to be reset.

As an alternative, `@Order` can be used, which will indicate the order of test execution, but this method is not so 
handy because we need to determine all the time which order of test execution will not make the context dirty for other tests.

### 2. Try inserting properties into the test without writing them into any .properties file.

This can be achieved by the use of `@TestPropertySource` and `@Value` annotations in the test class.
```java
@SpringBootTest
@TestPropertySource(properties = {
        "app.name=TestApp",
        "app.version=1.0.0"
})
class PropertyTest {

   @Autowired
   private PropertyService service;

   @Test
   void testPropertyValues() {
      assertEquals("TestApp", service.getAppName());
      assertEquals("1.0.0", service.getAppVersion());
   }
}
......

@Service
class PropertyService {

   @Value("${app.name}")
   private String appName;

   @Value("${app.version}")
   private String appVersion;

   public String getAppName() {
      return appName;
   }

   public String getAppVersion() {
      return appVersion;
   }
}
```