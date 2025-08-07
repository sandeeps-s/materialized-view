package com.fopt.materialized_view

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class MaterializedViewApplication

fun main(args: Array<String>) {
	runApplication<MaterializedViewApplication>(*args)
}
