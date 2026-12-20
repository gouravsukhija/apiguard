export interface SemanticDiff {
  newRequired?: boolean | null;
  type: string;
  entityType: string | null;
  path: string | null;
  method: string | null;
  description: string | null;
}

export interface BreakingChange {
  type: string;
  entityType: string | null;
  path: string | null;
  method: string | null;
  description: string | null;
}

export interface GovernanceIssue {
  ruleId: string;
  entityType: string | null;
  path: string | null;
  method: string | null;
  message: string | null;
  severity: string | null;
}

export interface Suggestion {
  suggestionType: string;
  scope: string | null;
  path: string | null;
  method: string | null;
  message: string | null;
  priority: string | null;
}

export interface RiskSummary {
  riskLevel: string;
  breakingChangeCount: number;
  governanceIssueCount: number;
  hasBreakingChanges: boolean;
}

export interface SchemaDiff {
  newRequired?: boolean | null;
  changeType: string;
  schemaName: string;
  propertyPath: string | null;
  oldType: string | null;
  newType: string | null;
  description: string | null;
}

export interface ImpactedOperation {
  path: string;
  method: string;
  usageType: string;
  mediaType: string | null;
}

export interface SchemaImpact {
  description?: string | null;
  newRequired?: boolean | null;
  schemaName: string;
  propertyPath: string | null;
  changeType: string;
  impactedOperations: ImpactedOperation[];
}

export interface SchemaImpactDetail {
  breaking?: boolean;
  schemaName: string;
  propertyPath: string | null;
  changeType: string;
  description: string | null;
}

export interface EndpointImpact {
  path: string;
  method: string;
  requestImpacts: SchemaImpactDetail[];
  responseImpacts: SchemaImpactDetail[];
  breakingChanges: BreakingChange[];
  governanceIssues: GovernanceIssue[];
  riskLevel: string;
}

export interface AnalyzeResponse {
  changes: SemanticDiff[];
  schemaDiffs: SchemaDiff[];
  schemaImpacts: SchemaImpact[];
  endpointImpacts: EndpointImpact[];
  breakingChanges: BreakingChange[];
  governanceIssues: GovernanceIssue[];
  riskSummary: RiskSummary;
  suggestions: Suggestion[];
}
