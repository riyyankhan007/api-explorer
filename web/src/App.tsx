import { useState } from 'react'
import { parseOpenApiSpec } from './services/api'
import type { ParseSpecResponse } from './types/api'
import EndpointCard from './components/EndpointCard'
import SchemaCard from './components/SchemaCard'
import './App.css'

const exampleSpec = `openapi: 3.0.3
info:
  title: User Management API
  version: 1.0.0
  description: API for creating, retrieving, and managing users

paths:
  /users:
    get:
      summary: Get all users
      description: Returns all registered users
      tags:
        - Users
      parameters:
        - name: limit
          in: query
          required: false
          description: Maximum number of users to return
          schema:
            type: integer
        - name: active
          in: query
          required: false
          description: Filter users by active status
          schema:
            type: boolean
      responses:
        '200':
          description: Users retrieved successfully
          content:
            application/json:
              schema:
                type: array
                items:
                  $ref: '#/components/schemas/User'
        '500':
          description: Internal server error

    post:
      summary: Create a user
      description: Creates a new user
      tags:
        - Users
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateUserRequest'
      responses:
        '201':
          description: User created successfully
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/User'
        '400':
          description: Invalid request

  /users/{id}:
    get:
      summary: Get user by ID
      description: Returns a single user
      tags:
        - Users
      parameters:
        - name: id
          in: path
          required: true
          description: User identifier
          schema:
            type: integer
            format: int64
      responses:
        '200':
          description: User found
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/User'
        '404':
          description: User not found

components:
  schemas:
    User:
      type: object
      required:
        - id
        - name
        - email
      properties:
        id:
          type: integer
          format: int64
        name:
          type: string
        email:
          type: string
          format: email
        active:
          type: boolean

    CreateUserRequest:
      type: object
      required:
        - name
        - email
      properties:
        name:
          type: string
        email:
          type: string
          format: email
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

        {/* OpenAPI input */}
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

        {/* Parsed API result */}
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
              {/* API metadata */}
              <div className="api-title">
                <div>
                  <h2>{result.title ?? 'Untitled API'}</h2>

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

              {/* Statistics */}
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

              {/* Endpoints */}
              {result.endpoints.length > 0 && (
                <section className="endpoints-section">
                  <h3>Endpoints</h3>

                  <div className="endpoint-list">
                    {result.endpoints.map((endpoint, index) => (
                      <EndpointCard
                        key={`${endpoint.method}-${endpoint.path}-${index}`}
                        endpoint={endpoint}
                      />
                    ))}
                  </div>
                </section>
              )}

              {/* Schemas */}
              {result.schemas.length > 0 && (
                <section className="schemas-section">
                  <h3>Schemas</h3>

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
            </>
          )}
        </div>

      </section>
    </main>
  )
}

export default App