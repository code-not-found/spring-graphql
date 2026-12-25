# Spring GraphQL Hello World Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/spring-graphql-hello-world/)._

This example builds a small GraphQL API with [Spring for GraphQL](https://spring.io/projects/spring-graphql) and [Spring Boot](https://spring.io/projects/spring-boot). Clients of our API create a greeting, fetch it again by its id, and choose which of its fields they get back.

## What You Will Build

A Spring Boot application with a GraphQL API at `/graphql` that has one query, `greeting`, and one mutation, `createGreeting`. A Spring Boot test creates and fetches greetings, and sends requests that our API must reject, to prove it works.

## What You Need

* About 11 minutes to read
* A favourite text editor or IDE
* A JDK 25, or a JDK 17 or later if you change the `java.version` property in the `pom.xml`
* Nothing else: the Maven wrapper downloads Maven, and the test runs without starting a server

> [!TIP]
> Looking for more Spring GraphQL tutorials? See the [overview](../README.md).

## What is GraphQL?

[GraphQL](https://graphql.org/) is a query language for APIs. The server publishes a **schema**: the types it knows, and the operations a client can call. A [query](https://graphql.org/learn/queries/) reads data, and a [mutation](https://graphql.org/learn/mutations/) changes it.

What sets it apart from REST is that **the client asks for exactly the fields it needs**. There is one endpoint, and the response has the same shape as the request:

```mermaid
flowchart LR
    A["Client A<br/>needs id and message"] -- "greeting { id message }" --> API
    B["Client B<br/>needs only the message"] -- "greeting { message }" --> API
    API["/graphql<br/>one endpoint, one schema"] --> Data[("greetings")]
```

[GraphQL Java](https://www.graphql-java.com/) implements GraphQL for Java: it reads the schema and executes the requests. **Spring for GraphQL connects it to Spring**, so that a request ends up in a method of a controller, as in Spring MVC. That method is most of what we write in this tutorial.

## General Project Overview

Tools used:

* Spring for GraphQL 2.1 (managed by Spring Boot)
* GraphQL Java 26.2 (managed by Spring Boot)
* Spring Boot 4.2
* Java 25
* Maven 3.10 (provided by the Maven wrapper)

We build the following project:

```text
spring-graphql-hello-world
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/graphql
    │   │   ├── Greeting.java
    │   │   ├── GreetingController.java
    │   │   ├── GreetingRepository.java
    │   │   └── SpringGraphqlHelloWorldApplication.java
    │   └── resources
    │       ├── application.yml
    │       └── graphql
    │           └── schema.graphqls
    └── test
        ├── java/com/codenotfound/graphql
        │   └── SpringGraphqlHelloWorldApplicationTests.java
        └── resources/graphql-test
            ├── createGreeting.graphql
            ├── greeting.graphql
            └── greetingMessage.graphql
```

## Maven Setup

We build the project with [Maven](https://maven.apache.org/). The project contains the Maven wrapper, so there is nothing to install: `./mvnw` (`mvnw` on Windows) downloads Maven 3.10 on first use. Maven uses the JDK in `JAVA_HOME` or on the `PATH`.

> [!NOTE]
> Spring Boot 4 runs on Java 17 and higher. To build with an older JDK, change the `java.version` property in the `pom.xml`.

The quickest way to create the project is this [pre-filled Spring Initializr link](https://start.spring.io/#!type=maven-project&language=java&platformVersion=4.2.1&packaging=jar&jvmVersion=25&groupId=com.codenotfound&artifactId=spring-graphql-hello-world&name=spring-graphql-hello-world&description=Spring%20GraphQL%20Hello%20World%20Example&packageName=com.codenotfound.graphql&dependencies=web,graphql). It generates the `pom.xml` below, with three changes: we removed the empty `<url/>`, `<licenses>`, `<developers>` and `<scm>` elements, we removed the `spring-boot-starter-webmvc-test` dependency, which our test doesn't need, and we excluded Mockito, which our test doesn't use:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.2.1</version>
    <relativePath/> <!-- lookup parent from repository -->
  </parent>
  <groupId>com.codenotfound</groupId>
  <artifactId>spring-graphql-hello-world</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <name>spring-graphql-hello-world</name>
  <description>Spring GraphQL Hello World Example</description>
  <properties>
    <java.version>25</java.version>
  </properties>
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-graphql</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>

    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-graphql-test</artifactId>
      <scope>test</scope>
      <exclusions>
        <exclusion>
          <groupId>org.mockito</groupId>
          <artifactId>*</artifactId>
        </exclusion>
      </exclusions>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
    </plugins>
  </build>

</project>
```

The three starters each have a job:

* `spring-boot-starter-graphql` brings in Spring for GraphQL and GraphQL Java.
* `spring-boot-starter-webmvc` brings in Spring MVC and Tomcat, which serve our API over HTTP. Spring for GraphQL doesn't choose a transport for you: it also works with WebFlux, WebSocket and RSocket.
* `spring-boot-starter-graphql-test` brings in JUnit, AssertJ and the `GraphQlTester` that our test uses.

## Spring Boot Setup

A Spring Boot application starts from a class annotated with [`@SpringBootApplication`](https://docs.spring.io/spring-boot/api/java/org/springframework/boot/autoconfigure/SpringBootApplication.html):

```java
package com.codenotfound.graphql;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringGraphqlHelloWorldApplication {

  public static void main(String[] args) {
    SpringApplication.run(SpringGraphqlHelloWorldApplication.class, args);
  }
}
```

With the starters on the classpath, Spring Boot configures the GraphQL side for us:

| Bean created by Spring Boot | Used by | Configured by |
| --- | --- | --- |
| A [`GraphQlSource`](https://docs.spring.io/spring-graphql/docs/2.1.1/api/org/springframework/graphql/execution/GraphQlSource.html), which holds the schema and GraphQL Java | The `ExecutionGraphQlService` that executes each request | The `.graphqls` files in `classpath:graphql/`, and `spring.graphql.schema.*` |
| An [`AnnotatedControllerConfigurer`](https://docs.spring.io/spring-graphql/docs/2.1.1/api/org/springframework/graphql/data/method/annotation/support/AnnotatedControllerConfigurer.html) | The `GraphQlSource`, to connect the fields of the schema to methods | The annotated methods in `GreetingController` |
| A [`GraphQlHttpHandler`](https://docs.spring.io/spring-graphql/docs/2.1.1/api/org/springframework/graphql/server/webmvc/GraphQlHttpHandler.html) | Spring MVC, for each `POST` to `/graphql` | `spring.graphql.http.*` |

The only configuration we write is `application.yml`:

```yaml
spring:
  graphql:
    graphiql:
      enabled: true

logging:
  level:
    root: WARN
    com.codenotfound: INFO
    org.springframework.boot.tomcat.TomcatWebServer: INFO
```

* `spring.graphql.graphiql.enabled` turns on [GraphiQL](https://docs.spring.io/spring-graphql/reference/graphiql.html), a page at `/graphiql` where you can try out the API in a browser. It is off by default.
* `logging.level` hides the framework's log messages, except the ones that show the port.

> [!WARNING]
> GraphiQL is meant for development. The page has no login, and loads its scripts from a public CDN, so don't leave it on in production.

## Define the Schema

We start with the schema, because it is the contract between our API and its clients. Spring Boot reads every `.graphqls` file in `src/main/resources/graphql`. Ours is `schema.graphqls`:

```graphql
type Query {
  greeting(id: ID!): Greeting
}

type Mutation {
  createGreeting(message: String!): Greeting!
}

type Greeting {
  id: ID!
  message: String!
}
```

* `Query` and `Mutation` are [special types](https://graphql.org/learn/schema/#the-query-mutation-and-subscription-types): their fields are the operations a client can call.
* `Greeting` is a type of our own, with two fields. `ID` and `String` are [scalar types](https://graphql.org/learn/schema/#scalar-types) that GraphQL has built in.
* An exclamation mark means [non-null](https://graphql.org/learn/schema/#non-null). `createGreeting` needs a `message`, and always returns a greeting. `greeting` has no mark on its return type, so it may return `null` when there is no greeting with that id.

## Create the Data

A record holds the data of one greeting. Its components have the same names as the fields of the `Greeting` type, so GraphQL Java finds the values without any mapping code:

```java
package com.codenotfound.graphql;

public record Greeting(String id, String message) {
}
```

A real application would read from a database or another API. To keep the example small, our repository keeps the greetings in memory, so they are gone after a restart:

```java
package com.codenotfound.graphql;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

@Repository
public class GreetingRepository {

  private final Map<String, Greeting> greetings = new ConcurrentHashMap<>();

  public Greeting create(String message) {
    Greeting greeting = new Greeting(UUID.randomUUID().toString(), message);
    greetings.put(greeting.id(), greeting);
    return greeting;
  }

  public Optional<Greeting> findById(String id) {
    return Optional.ofNullable(greetings.get(id));
  }
}
```

Requests can run at the same time, so we use a `ConcurrentHashMap` instead of a plain `HashMap`.

## Create the Controller

The controller connects the two operations of the schema to Java methods:

```java
package com.codenotfound.graphql;

import java.util.Optional;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class GreetingController {

  private final GreetingRepository repository;

  public GreetingController(GreetingRepository repository) {
    this.repository = repository;
  }

  @QueryMapping
  public Optional<Greeting> greeting(@Argument String id) {
    return repository.findById(id);
  }

  @MutationMapping
  public Greeting createGreeting(@Argument String message) {
    return repository.create(message);
  }
}
```

* [`@QueryMapping`](https://docs.spring.io/spring-graphql/docs/2.1.1/api/org/springframework/graphql/data/method/annotation/QueryMapping.html) binds a method to a field of `Query`, and [`@MutationMapping`](https://docs.spring.io/spring-graphql/docs/2.1.1/api/org/springframework/graphql/data/method/annotation/MutationMapping.html) to a field of `Mutation`. The name of the method is the name of the field.
* [`@Argument`](https://docs.spring.io/spring-graphql/docs/2.1.1/api/org/springframework/graphql/data/method/annotation/Argument.html) binds a parameter to the argument with the same name.
* The `greeting` method returns an `Optional`. When it is empty, the client gets `null`.
* The controller always returns the whole greeting. GraphQL Java picks the fields that the client asked for.

## How it works

What happens when a client asks for the message of a greeting:

```mermaid
sequenceDiagram
    actor Client
    participant Handler as GraphQlHttpHandler
    participant Engine as GraphQL Java
    participant Controller as GreetingController

    Client->>Handler: POST /graphql (the query)
    Handler->>Engine: execute the query
    Engine->>Engine: validate it against the schema
    alt the query doesn't fit the schema
        Engine-->>Client: errors
    else the query is valid
        Engine->>Controller: greeting(id)
        Controller-->>Engine: Greeting with id and message
        Engine-->>Client: data with only the message
    end
```

A request that doesn't fit the schema never reaches our controller. That is why we don't check for a missing `message` ourselves.

## Testing the API

The test needs GraphQL requests to send. We keep them in files under `src/test/resources/graphql-test`, where the tester looks for them by name. `createGreeting.graphql` creates a greeting:

```graphql
mutation createGreeting($message: String!) {
  createGreeting(message: $message) {
    id
    message
  }
}
```

`greeting.graphql` fetches a greeting with all its fields:

```graphql
query greeting($id: ID!) {
  greeting(id: $id) {
    id
    message
  }
}
```

And `greetingMessage.graphql` asks for the message only:

```graphql
query greetingMessage($id: ID!) {
  greeting(id: $id) {
    message
  }
}
```

`$message` and `$id` are [variables](https://graphql.org/learn/queries/#variables). The test fills them in, so the same request works for every greeting.

```java
package com.codenotfound.graphql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureHttpGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.graphql.GraphQlResponse;
import org.springframework.graphql.test.tester.HttpGraphQlTester;

@SpringBootTest
@AutoConfigureHttpGraphQlTester
class SpringGraphqlHelloWorldApplicationTests {

  @Autowired
  private HttpGraphQlTester graphQlTester;

  @Test
  void createGreetingReturnsTheNewGreeting() {
    Greeting greeting = createGreeting("Hello GraphQL!");

    assertThat(greeting.id()).isNotBlank();
    assertThat(greeting.message()).isEqualTo("Hello GraphQL!");
  }

  @Test
  void greetingReturnsTheGreetingWithThatId() {
    createGreeting("Another greeting");
    Greeting greeting = createGreeting("Hello GraphQL!");

    Greeting found = graphQlTester.documentName("greeting")
        .variable("id", greeting.id())
        .execute()
        .path("greeting").entity(Greeting.class).get();

    assertThat(found).isEqualTo(greeting);
  }

  @Test
  void responseContainsOnlyTheRequestedFields() {
    Greeting greeting = createGreeting("Hello GraphQL!");

    Map<String, Object> fields = graphQlTester.documentName("greetingMessage")
        .variable("id", greeting.id())
        .execute()
        .path("greeting").entity(new ParameterizedTypeReference<Map<String, Object>>() {}).get();

    assertThat(fields).containsOnly(entry("message", "Hello GraphQL!"));
  }

  @Test
  void unknownIdReturnsNull() {
    GraphQlResponse response = graphQlTester.documentName("greeting")
        .variable("id", "unknown")
        .execute()
        .returnResponse();

    assertThat(response.getErrors()).isEmpty();
    assertThat(response.<Map<String, Object>>getData()).containsOnly(entry("greeting", null));
  }

  @Test
  void missingMessageIsRejected() {
    graphQlTester.documentName("createGreeting")
        .execute()
        .errors()
        .satisfy(errors -> assertThat(errors).singleElement()
            .satisfies(error -> assertThat(error.getMessage())
                .contains("Variable 'message' has an invalid value")));
  }

  @Test
  void unknownFieldIsRejected() {
    graphQlTester.document("{ greeting(id: \"1\") { sender } }")
        .execute()
        .errors()
        .satisfy(errors -> assertThat(errors).singleElement()
            .satisfies(error -> assertThat(error.getMessage())
                .contains("Field 'sender' in type 'Greeting' is undefined")));
  }

  private Greeting createGreeting(String message) {
    return graphQlTester.documentName("createGreeting")
        .variable("message", message)
        .execute()
        .path("createGreeting").entity(Greeting.class).get();
  }
}
```

A few things to notice:

* [`@AutoConfigureHttpGraphQlTester`](https://docs.spring.io/spring-boot/api/java/org/springframework/boot/graphql/test/autoconfigure/tester/AutoConfigureHttpGraphQlTester.html) gives us an [`HttpGraphQlTester`](https://docs.spring.io/spring-graphql/docs/2.1.1/api/org/springframework/graphql/test/tester/HttpGraphQlTester.html). It sends each request to `/graphql` in the whole application, but without a real server, so there is no port to choose.
* `path("greeting")` selects a part of the response, and `entity(Greeting.class).get()` turns it into our record.
* `responseContainsOnlyTheRequestedFields` reads the greeting as a `Map`. A `Greeting` would hide the difference, as its `id` would just be `null`.
* `unknownIdReturnsNull` reads the whole response, to check that there is no greeting and no error either.
* The last two tests send requests that don't fit the schema: one without the message, and one that asks for a field that doesn't exist. The tester fails a test on any error it doesn't expect, so these tests read the errors with `errors().satisfy(...)`.

Run the tests with:

```shell
./mvnw test
```

On Windows, use `mvnw test`. The test output ends like this:

```text
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.186 s -- in com.codenotfound.graphql.SpringGraphqlHelloWorldApplicationTests
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

## Run it

Start the application (on Windows, use `mvnw` instead of `./mvnw`):

```shell
./mvnw spring-boot:run
```

Maven compiles the code and starts the application on an embedded Tomcat on port 8080:

```text
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v4.2.1)

2026-12-24T15:08:50.956+01:00  INFO 8356 --- [           main] c.c.g.SpringGraphqlHelloWorldApplication : Starting SpringGraphqlHelloWorldApplication using Java 25.0.5.1 with PID 8356 (C:\repos\spring-graphql\spring-graphql-hello-world\target\classes started by CodeNotFound in C:\repos\spring-graphql\spring-graphql-hello-world)
2026-12-24T15:08:50.963+01:00  INFO 8356 --- [           main] c.c.g.SpringGraphqlHelloWorldApplication : No active profile set, falling back to 1 default profile: "default"
2026-12-24T15:08:51.513+01:00  INFO 8356 --- [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat initialized with port 8080 (http)
2026-12-24T15:08:52.022+01:00  INFO 8356 --- [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
2026-12-24T15:08:52.026+01:00  INFO 8356 --- [           main] c.c.g.SpringGraphqlHelloWorldApplication : Started SpringGraphqlHelloWorldApplication in 1.369 seconds (process running for 1.637)
```

Open a web browser and go to [http://localhost:8080/graphiql](http://localhost:8080/graphiql). Your computer needs to be online, as the page loads its scripts from a CDN. Replace the text on the left with this mutation:

<!-- readme-check: skip -->
```graphql
mutation {
  createGreeting(message: "Hello GraphQL!") {
    id
    message
  }
}
```

Click the green button to run it. The response, on the right, contains the new greeting with its generated id:

![GraphiQL after creating a greeting](images/graphiql-create-greeting.png)

Now fetch that greeting. Your id is a different one, so copy it from the response:

<!-- readme-check: skip -->
```graphql
{
  greeting(id: "ae609343-d4c9-4dfa-9776-41e051f13570") {
    id
    message
  }
}
```

The response has the same id and message:

![GraphiQL after fetching the greeting](images/graphiql-greeting.png)

Remove the line with `id`, and run the query again. Our code didn't change, but the response now contains the message only:

![GraphiQL after fetching only the message](images/graphiql-greeting-message.png)

GraphiQL is only a client. Any HTTP client can call our API, with a `POST` that has the query in a JSON body. Here we ask for a greeting that doesn't exist (in Git Bash or a Linux or macOS terminal):

```shell
curl -s http://localhost:8080/graphql -H "Content-Type: application/json" -d '{"query": "{ greeting(id: \"unknown\") { id message } }"}'
```

The schema allows `null` here, so this isn't an error:

```text
{"data":{"greeting":null}}
```

A mutation without its message is one:

```shell
curl -s http://localhost:8080/graphql -H "Content-Type: application/json" -d '{"query": "mutation { createGreeting { id } }"}'
```

GraphQL Java rejects it, and says what is missing and where:

```text
{"errors":[{"message":"Validation error (MissingFieldArgument@[createGreeting]) : Missing field argument 'message'","locations":[{"line":1,"column":12}],"extensions":{"classification":"ValidationError"}}]}
```

> [!NOTE]
> This response has the HTTP status 200, although the request failed. A GraphQL client has to look for `errors` in the response, and can't rely on the status code.

Stop the application with `Ctrl+C`.

In this tutorial you learned how to build a GraphQL API with Spring Boot and Spring for GraphQL: a schema with a query and a mutation, a controller that connects them to Java methods, clients that choose the fields they get back, and a test that covers the valid and the rejected requests.

If you have a question or something is unclear, [open an issue or start a discussion](https://github.com/code-not-found/spring-graphql/issues).
