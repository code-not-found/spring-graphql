# Spring GraphQL Tutorials

[![Build](https://github.com/code-not-found/spring-graphql/actions/workflows/build.yml/badge.svg)](https://github.com/code-not-found/spring-graphql/actions/workflows/build.yml)
[![CodeQL](https://github.com/code-not-found/spring-graphql/actions/workflows/codeql.yml/badge.svg)](https://github.com/code-not-found/spring-graphql/actions/workflows/codeql.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=code-not-found_spring-graphql&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=code-not-found_spring-graphql)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=code-not-found_spring-graphql&metric=coverage)](https://sonarcloud.io/summary/new_code?id=code-not-found_spring-graphql)
[![MIT licensed](https://img.shields.io/badge/license-MIT-blue.svg)](./LICENSE)

_These tutorials are also on [codenotfound.com](https://codenotfound.com/topics/spring-graphql/)._

Hands-on tutorials that get you up and running with [Spring for GraphQL](https://spring.io/projects/spring-graphql) in record time.

Every tutorial is a **self-contained Maven project** with a detailed explanation, working source code and tests that prove it works. Each tutorial's `README.md` sits right next to the code and walks you through it step by step. It includes a **Run it** section that shows you how to start the application and try it yourself. All tutorials use **Spring Boot 4.2** and **Java 25**.

## What is Spring GraphQL?

[Spring for GraphQL](https://spring.io/projects/spring-graphql) is the official Spring project for building [GraphQL](https://graphql.org/) APIs. Clients of such an API ask for exactly the fields they need, from one endpoint with a typed schema. The project is built on [GraphQL Java](https://www.graphql-java.com/), and lets you handle the requests in annotated controller methods, as in Spring MVC.

Spring Boot reads your schema files, connects them to your controllers and serves the API over HTTP, without configuration code.

## Tutorials

The tutorials are ordered as a learning path. If you are new to Spring GraphQL, start at the top.

_Would you like to see another tutorial? [Open an issue](https://github.com/code-not-found/spring-graphql/issues)._

### Basics

| Tutorial | What you will learn |
| --- | --- |
| [Spring GraphQL Hello World Example](spring-graphql-hello-world/README.md) | Build a GraphQL API with a query and a mutation, using a schema, `@QueryMapping` and `@MutationMapping`, and test it with `HttpGraphQlTester` |

## Requirements

* A JDK 25. A free open source build is available from [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=25). Spring Boot 4 runs on Java 17 and higher, so an older JDK works if you change the `java.version` property in the `pom.xml`.
* Nothing else: every project contains the [Maven wrapper](https://maven.apache.org/tools/wrapper/), so you build it with `./mvnw verify` (`mvnw verify` on Windows). Run `./mvnw verify` in the repository root to build all tutorials at once. The tests run against the application in the same JVM.

## Looking for the old versions?

This repository used to be called `graphql-java`, and its one tutorial targeted Spring Boot 1.5 with the `graphql-spring-boot` starter, which is no longer maintained. That code is still available under the [`legacy` tag](https://github.com/code-not-found/spring-graphql/tree/legacy).

## References

* [Spring for GraphQL - Project](https://spring.io/projects/spring-graphql)
* [Spring for GraphQL - Reference Documentation](https://docs.spring.io/spring-graphql/reference/)
* [GraphQL - Learn](https://graphql.org/learn/)
* [GitHub - spring-projects/spring-graphql](https://github.com/spring-projects/spring-graphql)
* [Stack Overflow - Spring GraphQL Questions](https://stackoverflow.com/questions/tagged/spring-graphql)
* [Reddit - r/SpringBoot](https://www.reddit.com/r/SpringBoot/)
