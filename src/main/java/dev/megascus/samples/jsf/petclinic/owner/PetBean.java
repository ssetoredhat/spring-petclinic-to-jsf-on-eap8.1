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
import java.time.LocalDate;
import java.util.List;

/**
 * JSF backing bean for Pet operations.
 */
@Named("petBean")
@ViewScoped
public class PetBean implements Serializable {

	@Inject
	private OwnerService ownerService;

	@Inject
	private PetTypeService petTypeService;

	@Inject
	private FacesContext facesContext;

	// Properties
	private Pet pet;
	private Integer ownerId;
	private Integer petId;
	private Owner owner;
	private List<PetType> petTypes;

	@PostConstruct
	public void init() {
		petTypes = petTypeService.findAll();

		if (ownerId != null) {
			owner = ownerService.findById(ownerId);
			if (owner == null) {
				addMessage(FacesMessage.SEVERITY_ERROR, "Owner not found");
				return;
			}

			if (petId != null) {
				// Edit existing pet
				pet = owner.getPet(petId);
				if (pet == null) {
					addMessage(FacesMessage.SEVERITY_ERROR, "Pet not found");
				}
			} else {
				// Create new pet
				pet = new Pet();
			}
		}
	}

	/**
	 * Save pet (create or update).
	 */
	public String save() {
		// Validate
		if (!validatePet()) {
			return null;
		}

		if (pet.isNew()) {
			owner.addPet(pet);
		}

		ownerService.save(owner);
		addMessage(FacesMessage.SEVERITY_INFO, "Pet saved successfully");
		return "/owners/details?faces-redirect=true&ownerId=" + ownerId;
	}

	/**
	 * Validate pet.
	 */
	private boolean validatePet() {
		// Check birth date not in future
		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(LocalDate.now())) {
			addMessage(FacesMessage.SEVERITY_ERROR, "Birth date cannot be in the future");
			return false;
		}

		// Check for duplicate name
		Pet existingPet = owner.getPet(pet.getName(), true);
		if (existingPet != null && !existingPet.getId().equals(pet.getId())) {
			addMessage(FacesMessage.SEVERITY_ERROR, "Pet name already exists for this owner");
			return false;
		}

		return true;
	}

	private void addMessage(FacesMessage.Severity severity, String message) {
		facesContext.addMessage(null, new FacesMessage(severity, message, null));
	}

	// Getters and setters
	public Pet getPet() {
		return pet;
	}

	public void setPet(Pet pet) {
		this.pet = pet;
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

	public List<PetType> getPetTypes() {
		return petTypes;
	}

}
