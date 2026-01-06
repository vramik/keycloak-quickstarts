# User Storage MAP_TYPE Issue Reproduction

This module demonstrates and helps reproduce issue [#43127](https://github.com/keycloak/keycloak/issues/43127) - Save button not enabled when changes made for MAP_TYPE type field in custom User Federation config.

## Issues Demonstrated

This custom User Federation provider includes configuration fields that reproduce the following bugs:

1. **MAP_TYPE Save Button Issue**: Save button does not enable when:
   - Adding key-value pairs to MAP_TYPE fields
   - Removing key-value pairs from MAP_TYPE fields
   - Updating key-value pairs in MAP_TYPE fields

2. **Required String Field Issue**: Required String fields can be saved without values (validation doesn't work properly in UI)

3. **Default Values Issue**: Default values for MULTIVALUED_STRING_TYPE and MAP_TYPE do not persist in ComponentModel

## Configuration Fields

The provider includes the following configuration fields:

- **Required String Field** (STRING_TYPE, required) - Should not allow empty values
- **Optional String Field** (STRING_TYPE, optional) - For comparison
- **Custom Headers** (MAP_TYPE) - Map field with default values
- **User Attributes Mapping** (MAP_TYPE) - Map field without defaults
- **Allowed Roles** (MULTIVALUED_STRING_TYPE) - List field with default values
- **Scope** (LIST_TYPE) - Dropdown field for comparison

## Building the Module

```bash
cd extension/user-storage-maptype-issue
mvn clean package -Pextension
```

Note: The `-Pextension` profile is required to activate the necessary Keycloak dependencies.

## Deploying to Keycloak

### For Keycloak running in standalone mode:

```bash
# Copy the JAR to Keycloak providers directory
cp target/user-storage-maptype-issue-example.jar $KEYCLOAK_HOME/providers/

# Rebuild Keycloak (if using Quarkus distribution)
$KEYCLOAK_HOME/bin/kc.sh build

# Restart Keycloak
$KEYCLOAK_HOME/bin/kc.sh start-dev
```

### For Docker/Container deployments:

Add the JAR to your Keycloak providers directory before starting.

## Reproduction Steps

1. Log in to the Keycloak Admin Console
2. Navigate to **User Federation** in your realm
3. Click **Add provider** and select **maptype-issue-demo**
4. Observe the configuration form with various field types

### Test Case 1: MAP_TYPE Save Button Issue

1. In the **Custom Headers** field (MAP_TYPE), click to add a new key-value pair
2. Add a key (e.g., "X-Test-Header") and value (e.g., "TestValue")
3. **Expected**: Save button should be enabled
4. **Actual**: Save button remains disabled

5. Try removing an existing key-value pair
6. **Expected**: Save button should be enabled
7. **Actual**: Save button remains disabled

8. Try modifying a value for an existing key
9. **Expected**: Save button should be enabled
10. **Actual**: Save button remains disabled

### Test Case 2: Required Field Issue

1. Leave the **Required String Field** empty
2. Try to click Save (if it becomes enabled by modifying other fields)
3. **Expected**: Validation error preventing save
4. **Actual**: May allow saving without value

### Test Case 3: Default Values Issue

1. When creating a new provider instance, check if default values appear:
   - **Custom Headers** should show: `X-Default-Header=DefaultValue`, `X-Another-Header=AnotherValue`
   - **Allowed Roles** should show: `user`, `admin`
   - **Scope** should show: `openid`

2. Save the configuration
3. Edit the provider again
4. **Expected**: Default values should still be present
5. **Actual**: Default values for MAP_TYPE and MULTIVALUED_STRING_TYPE may be lost

## Checking Logs

The provider logs configuration values when created. Check your Keycloak logs for output like:

```
Creating MapTypeIssueUserStorageProvider instance
Configuration - Required String: [value]
Configuration - Custom Headers: [map values]
Configuration - Allowed Roles: [list values]
```

This helps verify whether default values are being persisted correctly.

## Notes

- This is a minimal provider implementation focusing on configuration UI behavior
- The provider doesn't actually store or retrieve users - it's purely for testing the configuration interface
- All methods return null or empty results since the focus is on reproducing the configuration bugs

## Related Issue

GitHub Issue: https://github.com/keycloak/keycloak/issues/43127
