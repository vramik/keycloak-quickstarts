/*
 * Copyright 2016 Red Hat, Inc. and/or its affiliates
 * and other contributors as indicated by the @author tags.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.keycloak.quickstart.maptype;

import org.jboss.logging.Logger;
import org.keycloak.component.ComponentModel;
import org.keycloak.component.ComponentValidationException;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.provider.ProviderConfigurationBuilder;
import org.keycloak.storage.UserStorageProviderFactory;

import java.util.List;
import java.util.Map;

/**
 * User Storage Provider Factory to reproduce issue #43127.
 *
 * This provider demonstrates the bug where:
 * 1. Save button does not enable when adding/removing/updating MAP_TYPE fields
 * 2. Required String fields can be saved without values
 * 3. Default values for MULTIVALUED_STRING_TYPE and MAP_TYPE do not persist
 *
 * @author Keycloak Quickstarts
 */
public class MapTypeIssueUserStorageProviderFactory implements UserStorageProviderFactory<MapTypeIssueUserStorageProvider> {

    private static final Logger logger = Logger.getLogger(MapTypeIssueUserStorageProviderFactory.class);

    public static final String PROVIDER_NAME = "maptype-issue-demo";

    protected static final List<ProviderConfigProperty> configMetadata;

    static {
        configMetadata = ProviderConfigurationBuilder.create()
                // Required string field - Issue: can be saved without value
                .property()
                    .name("requiredString")
                    .type(ProviderConfigProperty.STRING_TYPE)
                    .label("Required String Field")
                    .helpText("This is a required field that should not allow empty values")
                    .required(true)
                    .add()

                // Optional string field for comparison
                .property()
                    .name("optionalString")
                    .type(ProviderConfigProperty.STRING_TYPE)
                    .label("Optional String Field")
                    .helpText("This is an optional field")
                    .add()

                // MAP_TYPE field - Issue: Save button doesn't enable on changes
                .property()
                    .name("customHeaders")
                    .type(ProviderConfigProperty.MAP_TYPE)
                    .label("Custom Headers")
                    .helpText("Map of custom headers (Save button should enable when modifying this)")
                    .add()

                // Another MAP_TYPE field
                .property()
                    .name("attributes")
                    .type(ProviderConfigProperty.MAP_TYPE)
                    .label("User Attributes Mapping")
                    .helpText("Map user attributes from external system")
                    .add()

                // MULTIVALUED_STRING_TYPE - Issue: Default values don't persist
                .property()
                    .name("allowedRoles")
                    .type(ProviderConfigProperty.MULTIVALUED_STRING_TYPE)
                    .label("Allowed Roles")
                    .helpText("List of allowed roles (default values should persist)")
                    .add()

                // LIST_TYPE for comparison
                .property()
                    .name("scope")
                    .type(ProviderConfigProperty.LIST_TYPE)
                    .label("Scope")
                    .helpText("Scope selection")
                    .options(List.of("openid", "profile", "email"))
                    .defaultValue("openid")
                    .add()

                .build();
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        return configMetadata;
    }

    @Override
    public void validateConfiguration(KeycloakSession session, RealmModel realm, ComponentModel config) throws ComponentValidationException {
        String requiredString = config.getConfig().getFirst("requiredString");

        logger.infof("Validating configuration - requiredString value: '%s'", requiredString);

        // This validation should prevent saving when required field is empty
        // but the issue reports it can be saved anyway
        if (requiredString == null || requiredString.trim().isEmpty()) {
            throw new ComponentValidationException("Required String Field must not be empty");
        }

        // Log the MAP_TYPE fields to see if defaults are present
        Map<String, List<String>> config1 = config.getConfig();
        logger.infof("Custom Headers config: %s", config1.get("customHeaders"));
        logger.infof("Allowed Roles config: %s", config1.get("allowedRoles"));
    }

    @Override
    public String getId() {
        return PROVIDER_NAME;
    }

    @Override
    public MapTypeIssueUserStorageProvider create(KeycloakSession session, ComponentModel model) {
        logger.infof("Creating MapTypeIssueUserStorageProvider instance");

        // Log configuration values to help with debugging
        logger.infof("Configuration - Required String: %s", model.getConfig().getFirst("requiredString"));
        logger.infof("Configuration - Optional String: %s", model.getConfig().getFirst("optionalString"));
        logger.infof("Configuration - Custom Headers: %s", model.getConfig().get("customHeaders"));
        logger.infof("Configuration - Attributes: %s", model.getConfig().get("attributes"));
        logger.infof("Configuration - Allowed Roles: %s", model.getConfig().get("allowedRoles"));
        logger.infof("Configuration - Scope: %s", model.getConfig().getFirst("scope"));

        return new MapTypeIssueUserStorageProvider(session, model);
    }
}
