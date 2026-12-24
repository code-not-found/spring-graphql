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
