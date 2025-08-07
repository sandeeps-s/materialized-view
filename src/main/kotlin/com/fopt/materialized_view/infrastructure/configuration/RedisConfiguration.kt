package com.fopt.materialized_view.infrastructure.configuration

import com.fopt.materialized_view.infrastructure.adapters.outbound.persistence.RedisProductViewRepository
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories

/**
 * Redis configuration for the hexagonal architecture.
 * This configures the outbound persistence adapter.
 */
@Configuration
@EnableRedisRepositories(basePackageClasses = [RedisProductViewRepository::class])
@Profile("!test")
class RedisConfiguration
