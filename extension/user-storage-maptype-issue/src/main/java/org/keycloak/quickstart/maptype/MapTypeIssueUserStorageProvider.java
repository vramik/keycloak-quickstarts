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
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;
import org.keycloak.storage.UserStorageProvider;
import org.keycloak.storage.user.UserLookupProvider;

/**
 * Simple User Storage Provider for reproducing MAP_TYPE configuration issues.
 *
 * This is a minimal implementation - the focus is on the configuration UI behavior,
 * not the actual user storage functionality.
 *
 * @author Keycloak Quickstarts
 */
public class MapTypeIssueUserStorageProvider implements UserStorageProvider, UserLookupProvider {

    private static final Logger logger = Logger.getLogger(MapTypeIssueUserStorageProvider.class);

    protected KeycloakSession session;
    protected ComponentModel model;

    public MapTypeIssueUserStorageProvider(KeycloakSession session, ComponentModel model) {
        this.session = session;
        this.model = model;
    }

    @Override
    public UserModel getUserByUsername(RealmModel realm, String username) {
        // This is a stub implementation - we're not actually storing users
        // The purpose is to test the configuration UI behavior
        logger.infof("getUserByUsername called for: %s", username);
        return null;
    }

    @Override
    public UserModel getUserById(RealmModel realm, String id) {
        logger.infof("getUserById called for: %s", id);
        return null;
    }

    @Override
    public UserModel getUserByEmail(RealmModel realm, String email) {
        logger.infof("getUserByEmail called for: %s", email);
        return null;
    }

    @Override
    public void close() {
        // Nothing to close
    }
}
