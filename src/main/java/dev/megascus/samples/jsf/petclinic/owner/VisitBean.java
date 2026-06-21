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

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;

/**
 * JSF backing bean for Visit operations.
 */
@Named("visitBean")
@ViewScoped
public class VisitBean implements Serializable {

	@Inject
	private OwnerService ownerService;

	@Inject
	private FacesContext facesContext;

	// Properties
	private Visit visit;
	private Integer ownerId;
	private Integer petId;
	private Owner owner;
	private Pet pet;

	@PostConstruct
	public void init() {
		visit = new Visit(); // Default date is tomorrow

		if (ownerId != null && petId != null) {
			owner = ownerService.findById(ownerId);
			if (owner == null) {
				addMessage(FacesMessage.SEVERITY_ERROR, "Owner not found");
				return;
			}

			pet = owner.getPet(petId);
			if (pet == null) {
				addMessage(FacesMessage.SEVERITY_ERROR, "Pet not found");
			}
		}
	}

	/**
	 * Save visit.
	 */
	public String save() {
		owner.addVisit(petId, visit);
		ownerService.save(owner);
		addMessage(FacesMessage.SEVERITY_INFO, "Visit added successfully");
		return "/owners/details?faces-redirect=true&ownerId=" + ownerId;
	}

	private void addMessage(FacesMessage.Severity severity, String message) {
		facesContext.addMessage(null, new FacesMessage(severity, message, null));
	}

	// Getters and setters
	public Visit getVisit() {
		return visit;
	}

	public void setVisit(Visit visit) {
		this.visit = visit;
	}

	public Integer getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Integer ownerId) {
		this.ownerId = ownerId;
	}

	public Integer getPetId() {
		return petId;
	}

	public void setPetId(Integer petId) {
		this.petId = petId;
	}

	public Owner getOwner() {
		return owner;
	}

	public Pet getPet() {
		return pet;
	}

}
