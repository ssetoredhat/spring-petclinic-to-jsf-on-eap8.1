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
package dev.megascus.samples.jsf.petclinic.vet;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;

/**
 * Repository for Vet entities.
 */
@ApplicationScoped
public class VetRepository {

	@PersistenceContext
	private EntityManager em;

	/**
	 * Find all vets.
	 */
	public List<Vet> findAll() {
		TypedQuery<Vet> query = em.createQuery(
			"SELECT DISTINCT v FROM Vet v LEFT JOIN FETCH v.specialties ORDER BY v.lastName, v.firstName",
			Vet.class
		);
		return query.getResultList();
	}

	/**
	 * Find vets with pagination.
	 */
	public List<Vet> findAll(int page, int pageSize) {
		TypedQuery<Vet> query = em.createQuery(
			"SELECT DISTINCT v FROM Vet v LEFT JOIN FETCH v.specialties ORDER BY v.lastName, v.firstName",
			Vet.class
		);
		query.setFirstResult(page * pageSize);
		query.setMaxResults(pageSize);
		return query.getResultList();
	}

	/**
	 * Count all vets.
	 */
	public long count() {
		TypedQuery<Long> query = em.createQuery("SELECT COUNT(v) FROM Vet v", Long.class);
		return query.getSingleResult();
	}

}
