import { useMemo, useState } from 'react'
import type {
  Endpoint,
  ExecuteResponse,
} from '../types/api'
import { executeApiRequest } from '../services/api'


function TryItPanel({
  endpoint,
  serverUrl,
}: TryItPanelProps) {
  const [parameterValues, setParameterValues] = useState<
    Record<string, string>
  >({})

  const [requestBody, setRequestBody] = useState('')
  const [auth, setAuth] = useState({
    type: 'NONE',
    token: '',
    username: '',
    password: '',
    apiKeyName: 'X-API-Key',
    apiKeyValue: '',
  })

  const [response, setResponse] =
    useState<ExecuteResponse | null>(null)

  const [loading, setLoading] = useState(false)

  const [error, setError] =
    useState<string | null>(null)

  /*
   * Build final request URL.
   */
  const requestUrl = useMemo(() => {
    let path = endpoint.path

    endpoint.parameters
      .filter((parameter) => parameter.in === 'path')
      .forEach((parameter) => {
        const value =
          parameterValues[
            `path-${parameter.name}`
          ]

        if (value?.trim()) {
          path = path.replace(
            `{${parameter.name}}`,
            encodeURIComponent(value.trim())
          )
        }
      })

    const query = new URLSearchParams()

    endpoint.parameters
      .filter((parameter) => parameter.in === 'query')
      .forEach((parameter) => {
        const value =
          parameterValues[
            `query-${parameter.name}`
          ]

        if (value?.trim()) {
          query.append(
            parameter.name,
            value.trim()
          )
        }
      })

    const cleanServerUrl =
      serverUrl.endsWith('/')
        ? serverUrl.slice(0, -1)
        : serverUrl

    const cleanPath =
      path.startsWith('/')
        ? path
        : `/${path}`

    const baseUrl =
      `${cleanServerUrl}${cleanPath}`

    const queryString = query.toString()

    return queryString
      ? `${baseUrl}?${queryString}`
      : baseUrl
  }, [
    endpoint,
    parameterValues,
    serverUrl,
  ])

  function updateParameter(
    location: string,
    name: string,
    value: string
  ) {
    setParameterValues((current) => ({
      ...current,
      [`${location}-${name}`]: value,
    }))

    // Remove an old validation message while
    // the user fixes the request.
    setError(null)
  }

  /*
   * Validate everything required by the
   * OpenAPI operation before execution.
   */
  function validateRequest(): string | null {
    if (!serverUrl.trim()) {
      return 'No server URL is defined for this API.'
    }

    /*
     * Required parameters.
     */
    for (const parameter of endpoint.parameters) {
      if (!parameter.required) {
        continue
      }

      const value =
        parameterValues[
          `${parameter.in}-${parameter.name}`
        ]

      if (!value?.trim()) {
        return `Required ${parameter.in} parameter "${parameter.name}" is missing.`
      }
    }

    /*
     * Never execute an unresolved path such as:
     *
     * /users/{id}
     */
    if (/\{[^}]+\}/.test(requestUrl)) {
      return 'All path parameters must be filled before sending the request.'
    }

    /*
     * Required request body.
     */
    if (
      endpoint.requestBody?.required &&
      !requestBody.trim()
    ) {
      return 'Request body is required.'
    }

    /*
     * Validate JSON bodies.
     */
    if (
      endpoint.requestBody &&
      requestBody.trim()
    ) {
      const contentType =
        endpoint.requestBody.content[0]
          ?.contentType

      if (
        contentType?.toLowerCase().includes(
          'application/json'
        )
      ) {
        try {
          JSON.parse(requestBody)
        } catch {
          return 'Request body must contain valid JSON.'
        }
      }
    }

    return null
  }

  async function handleExecute() {
      console.log("HANDLE EXECUTE CALLED");
    setError(null)
    setResponse(null)

    /*
     * Validate before making any HTTP call.
     */
    const validationError =
      validateRequest()

    if (validationError) {
      setError(validationError)
      return
    }

    setLoading(true)

    try {
      /*
       * Build headers from OpenAPI
       * header parameters.
       */
      const headers: Record<string, string> = {}

      endpoint.parameters
        .filter(
          (parameter) =>
            parameter.in === 'header'
        )
        .forEach((parameter) => {
          const value =
            parameterValues[
              `header-${parameter.name}`
            ]

          if (value?.trim()) {
            headers[parameter.name] =
              value.trim()
          }
        })

      /*
       * Automatically add Content-Type
       * for request bodies.
       */
      if (endpoint.requestBody) {
        const contentType =
          endpoint.requestBody.content[0]
            ?.contentType

        if (contentType) {
          headers['Content-Type'] =
            contentType
        }
      }
      const result =
        await executeApiRequest({
          method: endpoint.method,
          url: requestUrl,
          headers,
          body:
            endpoint.requestBody
              ? requestBody.trim() || null
              : null,

          auth,
        })
      setResponse(result)
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : 'Failed to execute request'
      )
    } finally {
      setLoading(false)
    }
  }

  function formatResponseBody(
    body: string
  ) {
    if (!body) {
      return ''
    }

    try {
      return JSON.stringify(
        JSON.parse(body),
        null,
        2
      )
    } catch {
      return body
    }
  }

  return (
    <section className="try-it-section">
      <div className="try-it-heading">
        <div>
          <h4>Try It</h4>

          <p>
            Execute this endpoint directly
            from API Explorer.
          </p>
        </div>
      </div>

      {/* Parameters */}

      {endpoint.parameters.length > 0 && (
        <div className="try-it-parameters">
          <h5>Parameters</h5>

          {endpoint.parameters.map(
            (parameter) => (
              <div
                className="try-it-parameter"
                key={`${parameter.in}-${parameter.name}`}
              >
                <div className="try-it-parameter-info">
                  <span className="try-it-parameter-name">
                    {parameter.name}
                  </span>

                  <span className="try-it-parameter-location">
                    {parameter.in}
                  </span>

                  {parameter.required && (
                    <span className="try-it-required">
                      required
                    </span>
                  )}
                </div>

                <input
                  type="text"
                  value={
                    parameterValues[
                      `${parameter.in}-${parameter.name}`
                    ] ?? ''
                  }
                  placeholder={
                    parameter.description ??
                    `Enter ${parameter.name}`
                  }
                  onChange={(event) =>
                    updateParameter(
                      parameter.in,
                      parameter.name,
                      event.target.value
                    )
                  }
                />
              </div>
            )
          )}
        </div>
      )}

      {/* Request body */}

      {endpoint.requestBody && (
        <div className="try-it-body">
          <div className="try-it-body-heading">
            <h5>Request Body</h5>

            <span>
              {
                endpoint.requestBody
                  .content[0]?.contentType
              }
            </span>
          </div>

          <textarea
            value={requestBody}
            onChange={(event) => {
              setRequestBody(
                event.target.value
              )

              setError(null)
            }}
            spellCheck={false}
            placeholder={`{
  "example": "value"
}`}
          />
        </div>
      )}

      {/* Final request URL */}

      <div className="try-it-url-section">
        <h5>Request URL</h5>

        <div className="try-it-url">
          {requestUrl}
        </div>
      </div>

      {/* Execute */}
      <div className="try-it-auth-section">
        <h5>Authentication</h5>

        <select
          value={auth.type}
          onChange={(e) =>
            setAuth({
              ...auth,
              type: e.target.value,
            })
          }
        >
          <option value="NONE">None</option>
          <option value="BEARER">Bearer Token</option>
          <option value="BASIC">Basic Auth</option>
          <option value="API_KEY">API Key</option>
        </select>
                {auth.type === 'BEARER' && (
                  <div className="try-it-auth-fields">

                    <label className="try-it-label">
                      Bearer Token
                    </label>

                    <input
                      className="try-it-input"
                      type="password"
                      placeholder="Enter bearer token"
                      value={auth.token}
                      onChange={(e) =>
                        setAuth({
                          ...auth,
                          token: e.target.value,
                        })
                      }
                    />

                  </div>
                )}
            {auth.type === 'BASIC' && (
              <div className="try-it-auth-grid">

                <div className="try-it-auth-field">
                  <label className="try-it-label">
                    Username
                  </label>

                  <input
                    className="try-it-input"
                    type="text"
                    value={auth.username}
                    placeholder="Username"
                    onChange={(e) =>
                      setAuth({
                        ...auth,
                        username: e.target.value,
                      })
                    }
                  />
                </div>

                <div className="try-it-auth-field">
                  <label className="try-it-label">
                    Password
                  </label>

                  <input
                    className="try-it-input"
                    type="password"
                    value={auth.password}
                    placeholder="Password"
                    onChange={(e) =>
                      setAuth({
                        ...auth,
                        password: e.target.value,
                      })
                    }
                  />
                </div>

              </div>
            )}
        {auth.type === 'API_KEY' && (
          <div className="try-it-auth-grid">

            <div className="try-it-auth-field">
              <label className="try-it-label">
                Header Name
              </label>

              <input
                className="try-it-input"
                type="text"
                value={auth.apiKeyName}
                onChange={(e) =>
                  setAuth({
                    ...auth,
                    apiKeyName: e.target.value,
                  })
                }
              />
            </div>

            <div className="try-it-auth-field">
              <label className="try-it-label">
                API Key
              </label>

              <input
                className="try-it-input"
                type="password"
                value={auth.apiKeyValue}
                placeholder="Enter API Key"
                onChange={(e) =>
                  setAuth({
                    ...auth,
                    apiKeyValue: e.target.value,
                  })
                }
              />
            </div>

          </div>
        )}
      </div>

      <div className="try-it-actions">
        <button
          type="button"
          className="try-it-button"
          onClick={handleExecute}
          disabled={
            loading || !serverUrl
          }
        >
          {loading
            ? 'Sending...'
            : '▶ Send Request'}
        </button>
      </div>

      {/* Validation / execution error */}

      {error && (
        <div className="try-it-error">
          {error}
        </div>
      )}

      {/* Response */}

      {response && (
        <div className="try-it-response">
          <div className="try-it-response-heading">
            <h5>Response</h5>

            <div className="try-it-response-meta">
              <span
                className={`response-code ${
                  response.status >= 200 &&
                  response.status < 300
                    ? 'response-code-success'
                    : 'response-code-error'
                }`}
              >
                {response.status}
              </span>

              <span>
                {response.durationMs} ms
              </span>
            </div>
          </div>

          <pre className="try-it-response-body">
            {formatResponseBody(
              response.body
            )}
          </pre>
        </div>
      )}
    </section>
  )
}

export default TryItPanel