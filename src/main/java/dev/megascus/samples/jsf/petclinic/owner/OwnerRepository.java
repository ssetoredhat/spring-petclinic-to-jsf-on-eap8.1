/*
 * Copyright 2012-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package dev.megascus.samples.jsf.petclinic.owner;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;

/**
 * Repository for Owner entities.
 */
@ApplicationScoped
public class OwnerRepository {

	@PersistenceContext
	private EntityManager em;

	/**
	 * Find all owners with last name starting with the given prefix.
	 */
	public List<Owner> findByLastNameStartingWith(String lastName) {
		TypedQuery<Owner> query = em.createQuery(
			"SELECT DISTINCT o FROM Owner o LEFT JOIN FETCH o.pets WHERE o.lastName LIKE :name ORDER BY o.lastName",
			Owner.class
		);
		query.setParameter("name", lastName + "%");
		return query.getResultList();
	}

	/**
	 * Find all owners with last name starting with the given prefix (paginated).
	 */
	public List<Owner> findByLastNameStartingWith(String lastName, int page, int pageSize) {
		TypedQuery<Owner> query = em.createQuery(
			"SELECT DISTINCT o FROM Owner o LEFT JOIN FETCH o.pets WHERE o.lastName LIKE :name ORDER BY o.lastName",
			Owner.class
		);
		query.setParameter("name", lastName + "%");
		query.setFirstResult(page * pageSize);
		query.setMaxResults(pageSize);
		return query.getResultList();
	}

	/**
	 * Count owners with last name starting with the given prefix.
	 */
	public long countByLastNameStartingWith(String lastName) {
		TypedQuery<Long> query = em.createQuery(
			"SELECT COUNT(DISTINCT o) FROM Owner o WHERE o.lastName LIKE :name",
			Long.class
		);
		query.setParameter("name", lastName + "%");
		return query.getSingleResult();
	}

	/**
	 * Find owner by ID.
	 */
	public Owner findById(Integer id) {
		return em.find(Owner.class, id);
	}

	/**
	 * Save owner (create or update).
	 */
	public void save(Owner owner) {
		if (owner.getId() == null) {
			em.persist(owner);
		} else {
			em.merge(owner);
		}
	}

}
