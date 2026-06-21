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
import java.util.List;

/**
 * JSF backing bean for Owner list page.
 */
@Named("ownerListBean")
@ViewScoped
public class OwnerListBean implements Serializable {

	@Inject
	private OwnerService ownerService;

	private String searchLastName;
	private List<Owner> searchResults;

	@PostConstruct
	public void init() {
		// searchLastName will be set by f:viewParam from query parameter
	}

	/**
	 * Load search results based on searchLastName parameter.
	 */
	public void loadResults() {
		if (searchLastName == null) {
			searchLastName = "";
		}
		searchResults = ownerService.findByLastNameStartingWith(searchLastName);

		// Handle special cases
		if (searchResults.isEmpty()) {
			FacesContext context = FacesContext.getCurrentInstance();
			context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "No owners found", null));
		}
	}

	// Getters and Setters
	public String getSearchLastName() {
		return searchLastName;
	}

	public void setSearchLastName(String searchLastName) {
		this.searchLastName = searchLastName;
	}

	public List<Owner> getSearchResults() {
		return searchResults;
	}

	public void setSearchResults(List<Owner> searchResults) {
		this.searchResults = searchResults;
	}
}
