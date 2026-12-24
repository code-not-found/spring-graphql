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
