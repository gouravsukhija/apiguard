const LABELS: Record<string, string> = {
  ENDPOINT_ADDED:                'Endpoint Added',
  ENDPOINT_REMOVED:              'Endpoint Removed',
  PARAMETER_ADDED:               'Parameter Added',
  PARAMETER_REMOVED:             'Parameter Removed',
  PARAMETER_REQUIRED_CHANGED:    'Parameter Became Required',
  PARAMETER_TYPE_CHANGED:        'Parameter Type Changed',
  PARAMETER_DEFAULT_CHANGED:     'Parameter Default Changed',
  PARAMETER_DEPRECATED:          'Parameter Deprecated',
  REQUEST_BODY_ADDED:            'Request Body Added',
  REQUEST_BODY_REMOVED:          'Request Body Removed',
  REQUEST_BODY_TYPE_CHANGED:     'Request Body Type Changed',
  REQUEST_BODY_REQUIRED_CHANGED: 'Request Body Became Required',
  RESPONSE_ADDED:                'Response Status Added',
  RESPONSE_REMOVED:              'Response Status Removed',
  RESPONSE_BODY_TYPE_CHANGED:    'Response Body Type Changed',
  RESPONSE_SCHEMA_CHANGED:       'Response Schema Changed',
  RESPONSE_DESCRIPTION_CHANGED:  'Response Description Updated',
  SCHEMA_ADDED:                  'Schema Added',
  SCHEMA_REMOVED:                'Schema Removed',
  PROPERTY_ADDED:                'Property Added',
  PROPERTY_REMOVED:              'Property Removed',
  PROPERTY_TYPE_CHANGED:         'Property Type Changed',
  PROPERTY_REQUIRED_CHANGED:     'Property Became Required',
  PROPERTY_DEPRECATED:           'Property Deprecated',
  SECURITY_REQUIREMENT_ADDED:    'Security Requirement Added',
  SECURITY_REQUIREMENT_REMOVED:  'Security Requirement Removed',
  TAG_ADDED:                     'Tag Added',
  TAG_REMOVED:                   'Tag Removed',
  DESCRIPTION_CHANGED:           'Description Updated',
  ADDED:                         'Added',
  REMOVED:                       'Removed',
  MODIFIED:                      'Modified',
  CHANGED:                       'Changed',
};

export function humanizeChangeType(type: string): string {
  if (!type) return '—';
  if (LABELS[type]) return LABELS[type];
  return type
    .split('_')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1).toLowerCase())
    .join(' ');
}
