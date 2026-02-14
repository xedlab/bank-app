package org.example.gatewayserver.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.time.LocalDateTime;

@Configuration
public class RoutesConfig {

  private final RedisRateLimiter rateLimiter;
  private final KeyResolver keyResolver;

  public RoutesConfig(
    RedisRateLimiter rateLimiter,
    @Qualifier("userKeyResolver") KeyResolver keyResolver
  ) {
    this.rateLimiter = rateLimiter;
    this.keyResolver = keyResolver;
  }

  @Bean
  public RouteLocator routes(RouteLocatorBuilder builder) {
    return builder.routes()
      .route(p -> p
        .path("/eazybank/accounts/**")
        .filters(f -> f.rewritePath("/eazybank/accounts/(?<segment>.*)", "/${segment}")
          .addResponseHeader("X-Response-Time", LocalDateTime.now().toString())
          .circuitBreaker(config -> config.setName("accountsCircuitBreaker")
            .setFallbackUri("forward:/contactSupport"))
        ).uri("lb://ACCOUNTS"))
      .route(p -> p
        .path("/eazybank/loans/**")
        .filters(f -> f.rewritePath("/eazybank/loans/(?<segment>.*)", "/${segment}")
          .addResponseHeader("X-Response-Time", LocalDateTime.now().toString())
          .retry(retry -> retry
            .setRetries(3)
            .setMethods(HttpMethod.GET)
            .setStatuses(HttpStatus.INTERNAL_SERVER_ERROR)
            .setBackoff(Duration.ofMillis(100), Duration.ofMillis(1000), 2, true))
        ).uri("lb://LOANS"))
      .route(p -> p
        .path("/eazybank/cards/**")
        .filters(f -> f.rewritePath("/eazybank/cards/(?<segment>.*)", "/${segment}")
          .addResponseHeader("X-Response-Time", LocalDateTime.now().toString())
          .requestRateLimiter(config -> config
            .setRateLimiter(rateLimiter)
            .setKeyResolver(keyResolver))
        ).uri("lb://CARDS"))
      .build();
  }


}
