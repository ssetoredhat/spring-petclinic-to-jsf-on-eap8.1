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

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;

/**
 * JSF backing bean for Vet operations.
 */
@Named("vetBean")
@RequestScoped
public class VetBean {

	@Inject
	private VetService vetService;

	private List<Vet> vets;

	@PostConstruct
	public void init() {
		vets = vetService.findAll();
	}

	// Getters
	public List<Vet> getVets() {
		return vets;
	}

}
