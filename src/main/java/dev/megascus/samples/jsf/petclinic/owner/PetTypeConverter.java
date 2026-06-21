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

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;

/**
 * JSF converter for PetType entities.
 */
@FacesConverter(value = "petTypeConverter")
public class PetTypeConverter implements Converter<PetType> {

	@Override
	public PetType getAsObject(FacesContext context, UIComponent component, String value) {
		if (value == null || value.isEmpty() || "null".equals(value)) {
			return null;
		}

		// Get petTypes from the backing bean
		PetBean petBean = context.getApplication().evaluateExpressionGet(context, "#{petBean}", PetBean.class);
		if (petBean != null && petBean.getPetTypes() != null) {
			try {
				Integer id = Integer.valueOf(value);
				return petBean.getPetTypes().stream()
					.filter(pt -> pt.getId().equals(id))
					.findFirst()
					.orElse(null);
			} catch (NumberFormatException e) {
				return null;
			}
		}
		return null;
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, PetType value) {
		if (value == null) {
			return "";
		}
		return value.getId().toString();
	}
}
