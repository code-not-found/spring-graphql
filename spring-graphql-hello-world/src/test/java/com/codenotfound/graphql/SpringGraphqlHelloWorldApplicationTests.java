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
