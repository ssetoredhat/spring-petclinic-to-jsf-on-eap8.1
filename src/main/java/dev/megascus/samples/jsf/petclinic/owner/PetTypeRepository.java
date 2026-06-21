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
 * Repository for PetType entities.
 */
@ApplicationScoped
public class PetTypeRepository {

	@PersistenceContext
	private EntityManager em;

	/**
	 * Find all pet types.
	 */
	public List<PetType> findAll() {
		TypedQuery<PetType> query = em.createQuery("SELECT pt FROM PetType pt ORDER BY pt.name", PetType.class);
		return query.getResultList();
	}

	/**
	 * Find pet type by ID.
	 */
	public PetType findById(Integer id) {
		return em.find(PetType.class, id);
	}

}
