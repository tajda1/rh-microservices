package com.rh.leave_service.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.core.registry.EntryAddedEvent;
import io.github.resilience4j.core.registry.EntryRemovedEvent;
import io.github.resilience4j.core.registry.EntryReplacedEvent;
import io.github.resilience4j.core.registry.RegistryEventConsumer;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configuration centralisée pour Resilience4J
 * Gère Circuit Breaker, Retry, Time Limiter et Bulkhead
 */
@Configuration
@Slf4j
public class Resilience4jConfig {

    /**
     * Configuration du Circuit Breaker Registry
     * Permet de monitorer l'état des circuit breakers
     */
    @Bean
    public RegistryEventConsumer<CircuitBreaker> myCircuitBreakerRegistryEventConsumer() {
        return new RegistryEventConsumer<CircuitBreaker>() {
            @Override
            public void onEntryAddedEvent(EntryAddedEvent<CircuitBreaker> entryAddedEvent) {
                entryAddedEvent.getAddedEntry().getEventPublisher()
                        .onStateTransition(event -> log.info("Circuit Breaker [{}] state changed from {} to {}",
                                event.getCircuitBreakerName(),
                                event.getStateTransition().getFromState(),
                                event.getStateTransition().getToState()))
                        .onError(event -> log.warn("Circuit Breaker [{}] recorded error: {}",
                                event.getCircuitBreakerName(),
                                event.getThrowable().getMessage()))
                        .onSuccess(event -> log.debug("Circuit Breaker [{}] recorded success",
                                event.getCircuitBreakerName()))
                        .onCallNotPermitted(
                                event -> log.warn("Circuit Breaker [{}] call not permitted - circuit is OPEN",
                                        event.getCircuitBreakerName()));
            }

            @Override
            public void onEntryRemovedEvent(EntryRemovedEvent<CircuitBreaker> entryRemoveEvent) {
            }

            @Override
            public void onEntryReplacedEvent(EntryReplacedEvent<CircuitBreaker> entryReplacedEvent) {
            }
        };
    }

    @Bean
    public RegistryEventConsumer<Retry> myRetryRegistryEventConsumer() {
        return new RegistryEventConsumer<Retry>() {
            @Override
            public void onEntryAddedEvent(EntryAddedEvent<Retry> entryAddedEvent) {
                entryAddedEvent.getAddedEntry().getEventPublisher()
                        .onRetry(event -> log.warn("Retry [{}] attempt {} after error: {}",
                                event.getName(),
                                event.getNumberOfRetryAttempts(),
                                event.getLastThrowable().getMessage()))
                        .onSuccess(event -> log.info("Retry [{}] succeeded after {} attempts",
                                event.getName(),
                                event.getNumberOfRetryAttempts()))
                        .onError(event -> log.error("Retry [{}] failed after {} attempts",
                                event.getName(),
                                event.getNumberOfRetryAttempts()));
            }

            @Override
            public void onEntryRemovedEvent(EntryRemovedEvent<Retry> entryRemoveEvent) {
            }

            @Override
            public void onEntryReplacedEvent(EntryReplacedEvent<Retry> entryReplacedEvent) {
            }
        };
    }

    @Bean
    public RegistryEventConsumer<TimeLimiter> myTimeLimiterRegistryEventConsumer() {
        return new RegistryEventConsumer<TimeLimiter>() {
            @Override
            public void onEntryAddedEvent(EntryAddedEvent<TimeLimiter> entryAddedEvent) {
                entryAddedEvent.getAddedEntry().getEventPublisher()
                        .onTimeout(event -> log.warn("Time Limiter [{}] timeout occurred", event.getTimeLimiterName()))
                        .onSuccess(event -> log.debug("Time Limiter [{}] completed successfully",
                                event.getTimeLimiterName()));
            }

            @Override
            public void onEntryRemovedEvent(EntryRemovedEvent<TimeLimiter> entryRemoveEvent) {
            }

            @Override
            public void onEntryReplacedEvent(EntryReplacedEvent<TimeLimiter> entryReplacedEvent) {
            }
        };
    }
}
