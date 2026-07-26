import { useState } from 'react'
import { parseOpenApiSpec } from './services/api'
import type { ParseSpecResponse } from './types/api'
import './App.css'

const exampleSpec = `openapi: 3.0.3
info:
  title: User API
  version: 1.0.0
  description: Simple API for managing users

paths:
  /users:
    get:
      summary: Get all users
      tags:
        - Users
      responses:
        '200':
          description: Successful response
`

function App() {
  const [spec, setSpec] = useState(exampleSpec)
  const [result, setResult] = useState<ParseSpecResponse | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  async function handleParse() {
    setLoading(true)
    setError(null)

    try {
      const parsed = await parseOpenApiSpec(spec)
      setResult(parsed)
    } catch (err) {
      setResult(null)

      setError(
        err instanceof Error
          ? err.message
          : 'Something went wrong'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="app">
      <header className="header">
        <div>
          <h1>API Explorer</h1>
          <p>Paste an OpenAPI specification and explore it.</p>
        </div>
      </header>

      <section className="workspace">
        <div className="input-panel">
          <div className="panel-header">
            <h2>OpenAPI Specification</h2>

            <button
              onClick={handleParse}
              disabled={loading || !spec.trim()}
            >
              {loading ? 'Parsing...' : 'Parse API'}
            </button>
          </div>

          <textarea
            value={spec}
            onChange={(event) => setSpec(event.target.value)}
            spellCheck={false}
          />

          {error && (
            <div className="error-message">
              {error}
            </div>
          )}
        </div>

        <div className="result-panel">
          {!result ? (
            <div className="empty-state">
              <h2>Nothing parsed yet</h2>
              <p>
                Paste an OpenAPI specification and click Parse API.
              </p>
            </div>
          ) : (
            <>
              <div className="api-title">
                <div>
                  <h2>{result.title ?? 'Untitled API'}</h2>
                  <p>{result.description}</p>
                </div>

                {result.version && (
                  <span className="version">
                    v{result.version}
                  </span>
                )}
              </div>

              <div className="stats">
                <div>
                  <strong>{result.endpoints.length}</strong>
                  <span>Endpoints</span>
                </div>

                <div>
                  <strong>{result.schemas.length}</strong>
                  <span>Schemas</span>
                </div>
              </div>
            </>
          )}
        </div>
      </section>
    </main>
  )
}

export default App