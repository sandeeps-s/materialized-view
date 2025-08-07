package com.fopt.materialized_view.infrastructure.adapters.outbound.persistence

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

/**
 * Spring Data Redis repository for ProductViewEntity.
 * This is the actual Spring Data repository that interacts with Redis.
 */
@Repository
interface RedisProductViewRepository : CrudRepository<ProductViewEntity, String>
