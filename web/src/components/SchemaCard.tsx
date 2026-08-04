import { useState } from 'react'
import type { Schema } from '../types/api'

interface SchemaCardProps {
  schema: Schema
}

function SchemaCard({ schema }: SchemaCardProps) {
  const [expanded, setExpanded] = useState(false)

  return (
    <article className="schema-card">
      <button
        className="schema-header"
        onClick={() => setExpanded(!expanded)}
      >
        <div>
          <span className="schema-name">
            {schema.name}
          </span>

          {schema.type && (
            <span className="schema-type">
              {schema.type}
            </span>
          )}
        </div>

        <span className="expand-icon">
          {expanded ? '−' : '+'}
        </span>
      </button>

      {expanded && (
        <div className="schema-details">
          {schema.description && (
            <p className="schema-description">
              {schema.description}
            </p>
          )}

          {schema.properties.length > 0 && (
            <section className="schema-properties">
              <h4>Properties</h4>

              <div className="schema-property-list">
                {schema.properties.map((property) => (
                  <div
                    className="schema-property"
                    key={property.name}
                  >
                    <div className="schema-property-header">
                      <span className="schema-property-name">
                        {property.name}
                      </span>

                      <span className="schema-property-type">
                        {property.schemaRef
                          ? property.schemaRef.split('/').pop()
                          : property.type ?? 'unknown'}

                        {property.format &&
                          ` (${property.format})`}
                      </span>

                      <span
                        className={
                          property.required
                            ? 'parameter-required'
                            : 'parameter-optional'
                        }
                      >
                        {property.required
                          ? 'required'
                          : 'optional'}
                      </span>
                    </div>

                    {property.description && (
                      <p className="schema-property-description">
                        {property.description}
                      </p>
                    )}
                  </div>
                ))}
              </div>
            </section>
          )}
        </div>
      )}
    </article>
  )
}

export default SchemaCard