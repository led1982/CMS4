CREATE TABLE IF NOT EXISTS folders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    parent_id UUID REFERENCES folders(id),
    name TEXT NOT NULL,
    slug TEXT NOT NULL,
    description TEXT,
    sort_order INTEGER NOT NULL DEFAULT 0,
    path TEXT NOT NULL,
    depth INTEGER NOT NULL DEFAULT 0,
    is_published BOOLEAN NOT NULL DEFAULT FALSE,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by TEXT NOT NULL,
    UNIQUE (parent_id, name),
    UNIQUE (parent_id, slug)
);

CREATE TABLE IF NOT EXISTS documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    folder_id UUID NOT NULL REFERENCES folders(id),
    title TEXT NOT NULL,
    slug TEXT NOT NULL,
    summary TEXT,
    body_markdown TEXT,
    body_plain_text TEXT,
    status TEXT NOT NULL,
    current_version_id UUID,
    published_at TIMESTAMPTZ,
    unpublished_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,
    sort_order INTEGER NOT NULL DEFAULT 0,
    has_attachments BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by TEXT NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by TEXT NOT NULL,
    UNIQUE (folder_id, slug)
);

CREATE TABLE IF NOT EXISTS document_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    version_number INTEGER NOT NULL,
    title TEXT NOT NULL,
    summary TEXT,
    body_markdown TEXT NOT NULL,
    body_plain_text TEXT,
    change_note TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by TEXT NOT NULL,
    UNIQUE (document_id, version_number)
);

CREATE TABLE IF NOT EXISTS document_status_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    document_id UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    from_status TEXT,
    to_status TEXT NOT NULL,
    reason TEXT,
    changed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    changed_by TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS document_attachments (
    document_id UUID NOT NULL REFERENCES documents(id) ON DELETE CASCADE,
    attachment_id UUID NOT NULL REFERENCES attachments(id),
    display_order INTEGER NOT NULL DEFAULT 0,
    linked_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    linked_by TEXT NOT NULL,
    PRIMARY KEY (document_id, attachment_id)
);

CREATE INDEX IF NOT EXISTS idx_folders_parent_sort ON folders(parent_id, sort_order, name);
CREATE INDEX IF NOT EXISTS idx_documents_folder_status ON documents(folder_id, status, sort_order);
CREATE INDEX IF NOT EXISTS idx_documents_status_published ON documents(status, published_at DESC);
CREATE INDEX IF NOT EXISTS idx_document_status_history_doc ON document_status_history(document_id, changed_at DESC);
CREATE INDEX IF NOT EXISTS idx_document_attachments_attachment ON document_attachments(attachment_id);
