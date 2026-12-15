/*
 * Copyright 2016-2017 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.repository.springdatajpa;

import java.util.Collection;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.context.annotation.Profile;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.repository.PetSort;

/**
 * @author Vitaliy Fedoriv
 *
 */

@Profile("spring-data-jpa")
public class SpringDataPetRepositoryImpl implements PetRepositoryOverride {

	@PersistenceContext
    private EntityManager em;

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Pet> findAll(PetSort sort) {
		return this.em.createQuery("SELECT pet FROM Pet pet ORDER BY " + orderBy(sort)).getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Pet> findAllByTypeName(String typeName, PetSort sort) {
		return this.em.createQuery("SELECT pet FROM Pet pet WHERE LOWER(pet.type.name) = LOWER(:type) ORDER BY "
				+ orderBy(sort)).setParameter("type", typeName).getResultList();
	}

	private String orderBy(PetSort sort) {
		if (sort == null) {
			return "pet.id ASC";
		}
		return switch (sort) {
			case NAME_ASC -> "LOWER(pet.name) ASC, pet.id ASC";
			case NAME_DESC -> "LOWER(pet.name) DESC, pet.id ASC";
			case BIRTH_DATE_ASC -> "pet.birthDate ASC, pet.id ASC";
			case BIRTH_DATE_DESC -> "pet.birthDate DESC, pet.id ASC";
		};
	}

	@Override
	public void delete(Pet pet) {
		String petId = pet.getId().toString();
		this.em.createQuery("DELETE FROM Visit visit WHERE pet.id=" + petId).executeUpdate();
		this.em.createQuery("DELETE FROM Pet pet WHERE id=" + petId).executeUpdate();
        if (em.contains(pet)) {
            em.remove(pet);
        }
	}

}
