package com.mayad7474.core

interface IMapper<E, D> {
    fun mapToDomain(entity: E): D
    fun mapToEntity(domain: D): E
}