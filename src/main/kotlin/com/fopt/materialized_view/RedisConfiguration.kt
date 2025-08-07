package com.fopt.materialized_view

import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories

@Configuration
@EnableRedisRepositories(basePackageClasses = [ProductViewRepository::class])
@Profile("!test")
class RedisConfiguration
