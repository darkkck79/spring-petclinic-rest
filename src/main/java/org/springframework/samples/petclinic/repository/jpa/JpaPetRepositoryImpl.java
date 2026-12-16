/*
 * Copyright 2002-2017 the original author or authors.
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
package org.springframework.samples.petclinic.repository.jpa;

import java.util.Collection;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import jakarta.persistence.Query;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.samples.petclinic.model.Pet;
import org.springframework.samples.petclinic.model.PetType;
import org.springframework.samples.petclinic.repository.PetRepository;
import org.springframework.samples.petclinic.repository.PetSort;
import org.springframework.stereotype.Repository;

/**
 * JPA implementation of the {@link PetRepository} interface.
 *
 * @author Mike Keith
 * @author Rod Johnson
 * @author Sam Brannen
 * @author Michael Isvy
 * @author Vitaliy Fedoriv
 */
@Repository
@Profile("jpa")
public class JpaPetRepositoryImpl implements PetRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    @SuppressWarnings("unchecked")
    public List<PetType> findPetTypes() {
        return this.em.createQuery("SELECT ptype FROM PetType ptype ORDER BY ptype.name").getResultList();
    }

    @Override
    public Pet findById(int id) {
        return this.em.find(Pet.class, id);
    }

    @Override
    public void save(Pet pet) {
        if (pet.getId() == null) {
            this.em.persist(pet);
        } else {
            this.em.merge(pet);
        }
    }

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Pet> findAll() throws DataAccessException {
		return this.em.createQuery("SELECT pet FROM Pet pet").getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Pet> findAll(PetSort sort) throws DataAccessException {
		return this.em.createQuery("SELECT pet FROM Pet pet ORDER BY " + orderBy(sort)).getResultList();
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Pet> findAllByTypeName(String typeName, PetSort sort) throws DataAccessException {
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
    public Page<Pet> findAll(@NonNull Pageable pageable) throws DataAccessException {
        Query query = this.em.createQuery("SELECT pet FROM Pet pet ORDER BY pet.id");
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<Pet> pets = query.getResultList();
        Query countQuery = this.em.createQuery("SELECT COUNT(pet) FROM Pet pet");
        long total = (long) countQuery.getSingleResult();
        return new PageImpl<>(pets, pageable, total);
    }

	@Override
	public void delete(Pet pet) throws DataAccessException {
		//this.em.remove(this.em.contains(pet) ? pet : this.em.merge(pet));
		String petId = pet.getId().toString();
		this.em.createQuery("DELETE FROM Visit visit WHERE pet.id=" + petId).executeUpdate();
		this.em.createQuery("DELETE FROM Pet pet WHERE id=" + petId).executeUpdate();
		if (em.contains(pet)) {
			em.remove(pet);
		}
	}

}
