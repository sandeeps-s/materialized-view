package com.fopt.materialized_view

import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

@Repository
interface ProductViewRepository : CrudRepository<ProductView, String> 