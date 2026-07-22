package com.example.domain

import com.example.data.model.FilterState
import com.example.data.model.Property
import com.example.data.repository.PropertyRepository

class FilterPropertiesUseCase(private val repository: PropertyRepository) {
    operator fun invoke(properties: List<Property>, filterState: FilterState): List<Property> {
        return repository.filterProperties(properties, filterState)
    }
}
