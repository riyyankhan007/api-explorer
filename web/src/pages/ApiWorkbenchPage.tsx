import { parseOpenApiSpec } from "../services/api";
import type { ParseSpecResponse } from "../types/api";
import EndpointCard from "../components/EndpointCard";
import SchemaCard from "../components/SchemaCard";
import SpecModal from "../components/SpecModal";
import "../App.css";
import { useMemo, useState } from "react";

function ApiWorkbenchPage() {
  const [spec, setSpec] = useState('')
  const [result, setResult] = useState<ParseSpecResponse | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [isSpecModalOpen, setIsSpecModalOpen] = useState(false)

  function handleOpenSpecModal() {
    setError(null)
    setIsSpecModalOpen(true)
  }

  function handleCloseSpecModal() {
    if (loading) return

    setError(null)
    setIsSpecModalOpen(false)
  }

  async function handleParse() {
    if (!spec.trim()) return

    setLoading(true)
    setError(null)

    try {
      const parsed = await parseOpenApiSpec(spec)

      setResult(parsed)
      setIsSpecModalOpen(false)
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Something went wrong'
      )
    } finally {
      setLoading(false)
    }
  }

  const serverUrl =
    result?.servers?.[0]?.url ?? ''

  return (
    <main className="app">

      <header className="header">
        <div className="header-content">

          <div className="brand">
            <h1>API Explorer</h1>

            <p>
              Explore OpenAPI specifications visually.
            </p>
          </div>

          <button
            className="add-spec-button"
            type="button"
            onClick={handleOpenSpecModal}
          >
            <span className="add-spec-icon">+</span>
            Add Spec
          </button>

        </div>
      </header>

      <section className="explorer">

        {!result ? (
          <div className="empty-state">

            <div className="empty-state-icon">
              {'{ }'}
            </div>

            <h2>Explore your API</h2>

            <p>
              Add an OpenAPI specification to explore
              its endpoints, parameters, responses and
              schemas.
            </p>

            <button
              className="empty-add-spec-button"
              type="button"
              onClick={handleOpenSpecModal}
            >
              <span>+</span>
              Add your first spec
            </button>

          </div>
        ) : (
          <div className="explorer-content">

            <section className="api-overview">

              <div className="api-title">

                <div>
                  <span className="api-label">
                    OPENAPI SPECIFICATION
                  </span>

                  <h2>
                    {result.title ?? 'Untitled API'}
                  </h2>

                  {result.description && (
                    <p>{result.description}</p>
                  )}
                </div>

                {result.version && (
                  <span className="version">
                    v{result.version}
                  </span>
                )}

              </div>

              <div className="stats">

                <div className="stat-card">
                  <strong>
                    {result.endpoints.length}
                  </strong>

                  <span>Endpoints</span>
                </div>

                <div className="stat-card">
                  <strong>
                    {result.schemas.length}
                  </strong>

                  <span>Schemas</span>
                </div>

              </div>

            </section>

            {result.endpoints.length > 0 && (
              <section className="endpoints-section">

                <div className="section-heading">

                  <div>
                    <span className="section-eyebrow">
                      API OPERATIONS
                    </span>

                    <h3>Endpoints</h3>
                  </div>

                  <span className="section-count">
                    {result.endpoints.length}
                  </span>

                </div>

                <div className="endpoint-list">

                  {result.endpoints.map(
                    (endpoint, index) => (
                      <EndpointCard
                        key={`${endpoint.method}-${endpoint.path}-${index}`}
                        endpoint={endpoint}
                        serverUrl={serverUrl}
                      />
                    )
                  )}

                </div>

              </section>
            )}

            {result.schemas.length > 0 && (
              <section className="schemas-section">

                <div className="section-heading">

                  <div>
                    <span className="section-eyebrow">
                      DATA MODELS
                    </span>

                    <h3>Schemas</h3>
                  </div>

                  <span className="section-count">
                    {result.schemas.length}
                  </span>

                </div>

                <div className="schema-list">

                  {result.schemas.map((schema) => (
                    <SchemaCard
                      key={schema.name}
                      schema={schema}
                    />
                  ))}

                </div>

              </section>
            )}

          </div>
        )}

      </section>

      <SpecModal
        open={isSpecModalOpen}
        spec={spec}
        loading={loading}
        error={error}
        onSpecChange={setSpec}
        onParse={handleParse}
        onClose={handleCloseSpecModal}
      />

    </main>
  )
}

export default ApiWorkbenchPage