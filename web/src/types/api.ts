export interface ParseSpecResponse {
  title: string | null
  version: string | null
  description: string | null
  servers: Server[]
  endpoints: Endpoint[]
  schemas: Schema[]
}

export interface Endpoint {
  method: string
  path: string
  summary: string | null
  description: string | null
  tags: string[]
  parameters: Parameter[]
  requestBody: RequestBody | null
  responses: ApiResponse[]
}

export interface Parameter {
  name: string
  in: string
  description: string | null
  required: boolean
  type: string | null
  format: string | null
  schemaRef: string | null
}

export interface RequestBody {
  description: string | null
  required: boolean
  content: MediaType[]
}

export interface ApiResponse {
  statusCode: string
  description: string | null
  content: MediaType[]
}
export interface Server {
  url: string
  description: string | null
}

export interface MediaType {
  contentType: string
  schemaType: string | null
  schemaRef: string | null
  itemType: string | null
  itemSchemaRef: string | null
}

export interface Schema {
  name: string
  type: string | null
  description: string | null
  properties: SchemaProperty[]
  composition: SchemaComposition
}

export interface SchemaProperty {
  name: string
  type: string | null
  format: string | null
  description: string | null
  required: boolean
  schemaRef: string | null
  enumValues: string[]
  itemType: string | null
  itemSchemaRef: string | null
  properties: SchemaProperty[]
}

export interface SchemaComposition {
  allOf: string[]
  oneOf: string[]
  anyOf: string[]
}

export interface ExecuteRequest {
  method: string
  url: string
  headers: Record<string, string>
  body: string | null

  auth?: {
    type: 'NONE' | 'BEARER' | 'BASIC' | 'API_KEY'

    token?: string

    username?: string
    password?: string

    apiKeyName?: string
    apiKeyValue?: string
  }
}

export interface ExecuteResponse {
  status: number
  headers: Record<string, string[]>
  body: string
  durationMs: number
}