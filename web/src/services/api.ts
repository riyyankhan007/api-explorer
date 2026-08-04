import type {
  ParseSpecResponse,
  ExecuteRequest,
  ExecuteResponse,
} from '../types/api'

export async function parseOpenApiSpec(
  spec: string
): Promise<ParseSpecResponse> {
  const response = await fetch('/api/v1/specs/parse', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      spec,
    }),
  })

  if (!response.ok) {
    let message = 'Failed to parse OpenAPI specification'

    try {
      const errorData = await response.json()

      if (errorData.message) {
        message = errorData.message
      }
    } catch {
      // Response wasn't JSON
    }

    throw new Error(message)
  }

  return response.json()
}

export async function executeApiRequest(
  request: ExecuteRequest
): Promise<ExecuteResponse> {
  const response = await fetch('/api/execute', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  })

  if (!response.ok) {
    let message = 'Failed to execute API request'

    try {
      const errorData = await response.json()

      if (errorData.message) {
        message = errorData.message
      }
    } catch {
      // Response wasn't JSON
    }

    throw new Error(message)
  }

  return response.json()
}