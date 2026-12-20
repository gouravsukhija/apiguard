$oldSpec = @"
openapi: 3.0.0
info:
  title: Test API
  version: 1.0.0
paths:
  /users:
    get:
      summary: Get users
      parameters:
        - name: filter
          in: query
          required: false
          schema:
            type: string
        - name: page
          in: query
          required: false
          schema:
            type: integer
  /legacy:
    get:
      summary: Legacy endpoint
      responses:
        '200':
          description: OK
  /products:
    get:
      summary: Get products
      parameters:
        - name: id
          in: query
          required: false
          schema:
            type: string
    post:
      summary: Create product
      responses:
        '201':
          description: Created
"@

$newSpec = @"
openapi: 3.0.0
info:
  title: Test API
  version: 2.0.0
paths:
  /users:
    get:
      summary: Get users
      parameters:
        - name: filter
          in: query
          required: true
          schema:
            type: string
        - name: page
          in: query
          required: false
          schema:
            type: string
  /products:
    get:
      summary: Get products
      parameters:
        - name: id
          in: query
          required: false
          schema:
            type: string
"@

$body = @{
    oldSpec = $oldSpec
    newSpec = $newSpec
} | ConvertTo-Json -Depth 5

Write-Host "`n=== Calling POST /api/v1/analyze-change ===`n" -ForegroundColor Cyan

$response = Invoke-RestMethod `
    -Uri "http://localhost:8080/api/v1/analyze-change" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body

Write-Host "--- Semantic Diffs ($($response.changes.Count) total) ---" -ForegroundColor Yellow
$response.changes | ForEach-Object {
    Write-Host "  [$($_.type)] $($_.description)"
}

Write-Host "`n--- Breaking Changes ($($response.breakingChanges.Count) total) ---" -ForegroundColor Red
$response.breakingChanges | ForEach-Object {
    Write-Host "  [$($_.severity)] $($_.type) - $($_.description)"
}

Write-Host "`n--- Full Response (JSON) ---" -ForegroundColor Green
$response | ConvertTo-Json -Depth 10
