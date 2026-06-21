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
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;

/**
 * JSF backing bean for Owner operations.
 */
@Named("ownerBean")
@RequestScoped
public class OwnerBean {

	@Inject
	private OwnerService ownerService;

	@Inject
	private FacesContext facesContext;

	// Properties
	private Owner owner;
	private String searchLastName = "";
	private Integer ownerId; // From view param

	@PostConstruct
	public void init() {
		if (ownerId != null) {
			owner = ownerService.findById(ownerId);
			if (owner == null) {
				addMessage(FacesMessage.SEVERITY_ERROR, "Owner not found");
			}
		} else {
			owner = new Owner();
		}
	}

	/**
	 * Search owners by last name (redirect to list page with GET parameter).
	 */
	public String search() {
		if (searchLastName == null) {
			searchLastName = "";
		}
		return "list?faces-redirect=true&lastName=" + searchLastName;
	}

	/**
	 * Save owner (create or update).
	 */
	public String save() {
		boolean isNew = owner.isNew();
		ownerService.save(owner);
		addMessage(FacesMessage.SEVERITY_INFO, isNew ? "New Owner Created" : "Owner Values Updated");
		return "details?faces-redirect=true&ownerId=" + owner.getId();
	}

	/**
	 * Create new owner.
	 */
	public String create() {
		ownerService.save(owner);
		addMessage(FacesMessage.SEVERITY_INFO, "New Owner Created");
		return "details?faces-redirect=true&ownerId=" + owner.getId();
	}

	/**
	 * Update existing owner.
	 */
	public String update() {
		ownerService.save(owner);
		addMessage(FacesMessage.SEVERITY_INFO, "Owner Values Updated");
		return "details?faces-redirect=true&ownerId=" + owner.getId();
	}

	/**
	 * Initialize new owner form.
	 */
	public String initNew() {
		this.owner = new Owner();
		return "form?faces-redirect=true";
	}

	/**
	 * Initialize edit form.
	 */
	public String initEdit() {
		return "form?faces-redirect=true&ownerId=" + owner.getId();
	}

	// Helper methods
	private void addMessage(FacesMessage.Severity severity, String message) {
		facesContext.addMessage(null, new FacesMessage(severity, message, null));
	}

	// Getters and setters
	public Owner getOwner() {
		return owner;
	}

	public void setOwner(Owner owner) {
		this.owner = owner;
	}

	public String getSearchLastName() {
		return searchLastName;
	}

	public void setSearchLastName(String searchLastName) {
		this.searchLastName = searchLastName;
	}

	public Integer getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(Integer ownerId) {
		this.ownerId = ownerId;
	}

}
