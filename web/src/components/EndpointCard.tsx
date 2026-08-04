import { useState } from 'react'
import type { Endpoint } from '../types/api'
import TryItPanel from './TryItPanel'

interface EndpointCardProps {
  endpoint: Endpoint
  serverUrl: string
}

function getSchemaName(ref: string | null): string | null {
  if (!ref) {
    return null
  }

  return ref.split('/').pop() ?? ref
}

function getMediaTypeSchema(
  schemaType: string | null,
  schemaRef: string | null,
  itemType: string | null,
  itemSchemaRef: string | null
): string {
  if (schemaType === 'array') {
    const itemSchema =
      getSchemaName(itemSchemaRef) ??
      itemType ??
      'unknown'

    return `array → ${itemSchema}`
  }

  return (
    getSchemaName(schemaRef) ??
    schemaType ??
    'No schema'
  )
}

function EndpointCard({
  endpoint,
  serverUrl,
}: EndpointCardProps) {
  const [expanded, setExpanded] = useState(false)

  return (
    <article className="endpoint-card">
      <button
        className="endpoint-header"
        onClick={() => setExpanded(!expanded)}
      >
        <span
          className={`method method-${endpoint.method.toLowerCase()}`}
        >
          {endpoint.method}
        </span>

        <span className="endpoint-path">
          {endpoint.path}
        </span>

        <span className="endpoint-summary">
          {endpoint.summary ?? ''}
        </span>

        <span className="expand-icon">
          {expanded ? '−' : '+'}
        </span>
      </button>

      {expanded && (
        <div className="endpoint-details">

          {/* Description */}
          {endpoint.description && (
            <p>{endpoint.description}</p>
          )}

          {/* Tags */}
          {endpoint.tags.length > 0 && (
            <div className="endpoint-tags">
              {endpoint.tags.map((tag) => (
                <span key={tag} className="tag">
                  {tag}
                </span>
              ))}
            </div>
          )}

          {/* Endpoint counts */}
          <div className="endpoint-counts">
            <span>
              {endpoint.parameters.length} Parameters
            </span>

            <span>
              {endpoint.requestBody
                ? 'Request body'
                : 'No request body'}
            </span>

            <span>
              {endpoint.responses.length} Responses
            </span>
          </div>

          {/* Parameters */}
          {endpoint.parameters.length > 0 && (
            <section className="parameters-section">
              <h4>Parameters</h4>

              <div className="parameter-list">
                {endpoint.parameters.map((parameter) => (
                  <div
                    className="parameter-item"
                    key={`${parameter.in}-${parameter.name}`}
                  >
                    <div className="parameter-header">
                      <span className="parameter-name">
                        {parameter.name}
                      </span>

                      <span className="parameter-location">
                        {parameter.in}
                      </span>

                      <span className="parameter-type">
                        {parameter.schemaRef
                          ? getSchemaName(parameter.schemaRef)
                          : parameter.type ?? 'unknown'}

                        {parameter.format &&
                          ` (${parameter.format})`}
                      </span>

                      <span
                        className={
                          parameter.required
                            ? 'parameter-required'
                            : 'parameter-optional'
                        }
                      >
                        {parameter.required
                          ? 'required'
                          : 'optional'}
                      </span>
                    </div>

                    {parameter.description && (
                      <p className="parameter-description">
                        {parameter.description}
                      </p>
                    )}
                  </div>
                ))}
              </div>
            </section>
          )}

          {/* Request Body */}
          {endpoint.requestBody && (
            <section className="request-body-section">
              <div className="section-title-row">
                <h4>Request Body</h4>

                <span
                  className={
                    endpoint.requestBody.required
                      ? 'parameter-required'
                      : 'parameter-optional'
                  }
                >
                  {endpoint.requestBody.required
                    ? 'required'
                    : 'optional'}
                </span>
              </div>

              {endpoint.requestBody.description && (
                <p className="request-body-description">
                  {endpoint.requestBody.description}
                </p>
              )}

              <div className="request-content-list">
                {endpoint.requestBody.content.map(
                  (mediaType) => (
                    <div
                      className="request-content-item"
                      key={mediaType.contentType}
                    >
                      <span className="content-type">
                        {mediaType.contentType}
                      </span>

                      <span className="content-schema">
                        {getMediaTypeSchema(
                          mediaType.schemaType,
                          mediaType.schemaRef,
                          mediaType.itemType,
                          mediaType.itemSchemaRef
                        )}
                      </span>
                    </div>
                  )
                )}
              </div>
            </section>
          )}

          {/* Responses */}
          {endpoint.responses.length > 0 && (
            <section className="responses-section">
              <h4>Responses</h4>

              <div className="response-list">
                {endpoint.responses.map((response) => (
                  <div
                    className="response-item"
                    key={response.statusCode}
                  >
                    <div className="response-header">
                      <span className="response-status">
                        {response.statusCode}
                      </span>

                      <span className="response-description">
                        {response.description ??
                          'No description'}
                      </span>
                    </div>

                    {response.content.length > 0 && (
                      <div className="response-content-list">
                        {response.content.map(
                          (mediaType) => (
                            <div
                              className="response-content-item"
                              key={mediaType.contentType}
                            >
                              <span className="content-type">
                                {mediaType.contentType}
                              </span>

                              <span className="content-schema">
                                {getMediaTypeSchema(
                                  mediaType.schemaType,
                                  mediaType.schemaRef,
                                  mediaType.itemType,
                                  mediaType.itemSchemaRef
                                )}
                              </span>
                            </div>
                          )
                        )}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </section>
          )}

          {/* Try It */}
          <TryItPanel
            endpoint={endpoint}
            serverUrl={serverUrl}
          />

        </div>
      )}
    </article>
  )
}

export default EndpointCard