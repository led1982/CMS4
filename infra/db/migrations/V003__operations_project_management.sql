INSERT INTO roles (code, name, description) VALUES
    ('OPERATOR', 'Operator', 'Can manage health, backups, migrations, software assets, and deployments'),
    ('PM', 'Project Manager', 'Can manage schedules, scope, staffing, risks, deliverables, and change requests')
ON CONFLICT (code) DO NOTHING;

INSERT INTO users (id, employee_id, display_name, email, department, job_title, identity_provider_subject) VALUES
    ('00000000-0000-0000-0000-000000000006', 'OP01', 'Operator User', 'operator@example.com', 'IT Operations', 'Operator', 'dev-operator'),
    ('00000000-0000-0000-0000-000000000007', 'PM01', 'PM User', 'pm@example.com', 'Project Office', 'Project Manager', 'dev-pm')
ON CONFLICT (id) DO NOTHING;

CREATE TABLE backup_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_type TEXT NOT NULL,
    status TEXT NOT NULL,
    target_scope TEXT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    finished_at TIMESTAMPTZ,
    retention_until DATE,
    requested_by TEXT NOT NULL,
    verification_result TEXT,
    failure_message TEXT
);

CREATE TABLE backup_artifacts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    backup_job_id UUID NOT NULL REFERENCES backup_jobs(id) ON DELETE CASCADE,
    artifact_type TEXT NOT NULL,
    storage_key TEXT NOT NULL,
    checksum TEXT NOT NULL,
    size_bytes BIGINT NOT NULL CHECK (size_bytes >= 0)
);

CREATE TABLE migration_jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_name TEXT NOT NULL,
    source_format TEXT NOT NULL,
    target_entity TEXT NOT NULL,
    status TEXT NOT NULL,
    total_count INTEGER NOT NULL DEFAULT 0,
    success_count INTEGER NOT NULL DEFAULT 0,
    failure_count INTEGER NOT NULL DEFAULT 0,
    duplicate_count INTEGER NOT NULL DEFAULT 0,
    error_summary TEXT,
    started_at TIMESTAMPTZ,
    finished_at TIMESTAMPTZ
);

CREATE TABLE migration_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    migration_job_id UUID NOT NULL REFERENCES migration_jobs(id) ON DELETE CASCADE,
    source_identifier TEXT NOT NULL,
    target_identifier TEXT,
    status TEXT NOT NULL,
    error_message TEXT,
    raw_payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE software_assets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    version TEXT NOT NULL,
    license TEXT NOT NULL,
    usage_scope TEXT NOT NULL,
    support_type TEXT NOT NULL,
    review_status TEXT NOT NULL DEFAULT 'PENDING',
    vulnerability_severity TEXT NOT NULL DEFAULT 'NONE',
    remediation_plan TEXT,
    last_checked_at TIMESTAMPTZ
);

CREATE TABLE deployment_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_commit TEXT NOT NULL,
    build_number TEXT NOT NULL,
    artifact_version TEXT NOT NULL,
    target_environment TEXT NOT NULL,
    approved_by TEXT,
    rollback_available BOOLEAN NOT NULL DEFAULT FALSE,
    status TEXT NOT NULL DEFAULT 'READY',
    deployed_at TIMESTAMPTZ,
    rollback_reference TEXT
);

CREATE TABLE project_schedules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phase TEXT NOT NULL,
    task_name TEXT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    owner_id TEXT NOT NULL,
    progress_rate INTEGER NOT NULL DEFAULT 0 CHECK (progress_rate BETWEEN 0 AND 100),
    status TEXT NOT NULL DEFAULT 'PLANNED',
    delay_reason TEXT,
    mitigation_plan TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE scope_requirements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    requirement_id TEXT NOT NULL UNIQUE,
    source TEXT NOT NULL,
    name TEXT NOT NULL,
    scope_type TEXT NOT NULL,
    owner_id TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'REGISTERED',
    change_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE project_members (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    organization TEXT NOT NULL,
    role TEXT NOT NULL,
    allocation_start DATE NOT NULL,
    allocation_end DATE NOT NULL,
    allocation_rate INTEGER NOT NULL CHECK (allocation_rate BETWEEN 0 AND 100),
    responsibility TEXT NOT NULL,
    approval_status TEXT NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE risk_issues (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL,
    type TEXT NOT NULL,
    cause TEXT NOT NULL,
    impact TEXT NOT NULL,
    owner_id TEXT NOT NULL,
    due_date DATE NOT NULL,
    severity TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'OPEN',
    action_result TEXT,
    reopen_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE deliverables (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    type TEXT NOT NULL,
    due_date DATE NOT NULL,
    owner_id TEXT NOT NULL,
    approver_id TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'PLANNED',
    latest_version TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE deliverable_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    deliverable_id UUID NOT NULL REFERENCES deliverables(id) ON DELETE CASCADE,
    version_no TEXT NOT NULL,
    storage_key TEXT,
    approval_status TEXT NOT NULL DEFAULT 'SUBMITTED',
    rejection_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(deliverable_id, version_no)
);

CREATE TABLE change_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    target_type TEXT NOT NULL,
    target_id TEXT NOT NULL,
    reason TEXT NOT NULL,
    expected_effect TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'REQUESTED',
    requested_by TEXT NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    impact_analysis TEXT,
    decision_reason TEXT,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_backup_jobs_started ON backup_jobs(started_at DESC);
CREATE INDEX idx_migration_jobs_started ON migration_jobs(started_at DESC);
CREATE INDEX idx_software_assets_review ON software_assets(review_status, vulnerability_severity);
CREATE INDEX idx_deployment_records_target ON deployment_records(target_environment, deployed_at DESC);
CREATE INDEX idx_project_schedules_status ON project_schedules(status, end_date);
CREATE INDEX idx_scope_requirements_status ON scope_requirements(status);
CREATE INDEX idx_risk_issues_status ON risk_issues(status, severity);
CREATE INDEX idx_change_requests_status ON change_requests(status, requested_at DESC);
