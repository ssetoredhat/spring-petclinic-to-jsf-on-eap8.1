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
package dev.megascus.samples.jsf.petclinic.system;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * JSF backing bean for error page.
 */
@Named("errorBean")
@RequestScoped
public class ErrorBean {

	@Inject
	private FacesContext facesContext;

	public Exception getException() {
		HttpServletRequest request = (HttpServletRequest) facesContext.getExternalContext().getRequest();
		return (Exception) request.getAttribute("jakarta.servlet.error.exception");
	}

	public String getExceptionMessage() {
		Exception ex = getException();
		return ex != null ? ex.getMessage() : "Unknown error";
	}

	public String getExceptionType() {
		Exception ex = getException();
		return ex != null ? ex.getClass().getName() : "Unknown";
	}

}
