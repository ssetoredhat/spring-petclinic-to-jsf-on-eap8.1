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
package dev.megascus.samples.jsf.petclinic.web;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.Locale;

/**
 * JSF backing bean for locale/language switching.
 */
@Named("localeBean")
@SessionScoped
public class LocaleBean implements Serializable {

	@Inject
	private FacesContext facesContext;

	private Locale locale = Locale.ENGLISH;

	/**
	 * Change the application locale.
	 */
	public void changeLocale(String language) {
		locale = Locale.forLanguageTag(language);
		facesContext.getViewRoot().setLocale(locale);
	}

	public Locale getLocale() {
		return locale;
	}

	public String getLanguage() {
		return locale.getLanguage();
	}

}
