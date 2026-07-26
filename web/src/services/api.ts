import type { ParseSpecResponse } from '../types/api'

export async function parseOpenApiSpec(
  spec: string
): Promise<ParseSpecResponse> {

  const response = await fetch(
    '/api/v1/specs/parse',
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ spec }),
    }
  )

  if (!response.ok) {
    const errorBody = await response.json().catch(() => null)

    const message =
      errorBody?.message ??
      errorBody?.spec ??
      'Failed to parse OpenAPI specification'

    throw new Error(message)
  }

  return response.json()
}