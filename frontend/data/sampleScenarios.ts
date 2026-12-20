export interface SampleScenario {
  id: string;
  name: string;
  description: string;
  oldSpec: string;
  newSpec: string;
  expectedRisk: 'HIGH' | 'LOW';
}

// ─── E-Commerce Platform v1.0 → v1.1 ────────────────────────────────────────

export const ecommercePlatformScenario: SampleScenario = {
  id: 'ecommerce-v1-to-v1.1',
  name: 'E-Commerce Platform — v1.0 → v1.1',
  description:
    'Product catalog update introducing inventory restructuring, mandatory customer identification for orders, and new discovery endpoints. Contains breaking schema changes and several governance gaps.',
  expectedRisk: 'HIGH',

  oldSpec: `openapi: 3.0.3
info:
  title: E-Commerce Platform API
  version: '1.0.0'
  description: >
    Core API for the e-commerce platform covering product catalog management,
    order processing, and customer account management.
tags:
  - name: Products
    description: Product catalog management.
  - name: Orders
    description: Order creation and lifecycle management.
  - name: Customers
    description: Customer account and profile management.
paths:
  /products:
    get:
      operationId: listProducts
      summary: List products
      description: Returns a paginated list of active products in the catalog.
      tags: [Products]
      parameters:
        - name: category
          in: query
          required: false
          description: Filter by product category.
          schema:
            type: string
            enum: [electronics, clothing, books, sports, home]
        - name: limit
          in: query
          required: false
          description: Maximum number of products per page. Defaults to 20.
          schema:
            type: integer
            default: 20
            maximum: 100
        - name: cursor
          in: query
          required: false
          description: Opaque pagination cursor from the previous page response.
          schema:
            type: string
      responses:
        '200':
          description: Product list retrieved successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ProductPage'
    post:
      operationId: createProduct
      summary: Create a product
      description: Adds a new product to the catalog. SKU must be unique across the catalog.
      tags: [Products]
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateProductRequest'
      responses:
        '201':
          description: Product created successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Product'
        '400':
          description: Invalid product data supplied.
        '409':
          description: A product with this SKU already exists.
  /products/{productId}:
    get:
      operationId: getProduct
      summary: Get a product
      description: Returns the full product record for the specified identifier.
      tags: [Products]
      parameters:
        - name: productId
          in: path
          required: true
          description: Unique product identifier (UUID v4).
          schema:
            type: string
            format: uuid
      responses:
        '200':
          description: Product retrieved successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Product'
        '404':
          description: Product not found.
    put:
      operationId: updateProduct
      summary: Update a product
      description: Fully replaces the product record with the supplied data.
      tags: [Products]
      parameters:
        - name: productId
          in: path
          required: true
          description: Unique product identifier (UUID v4).
          schema:
            type: string
            format: uuid
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateProductRequest'
      responses:
        '200':
          description: Product updated successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Product'
        '404':
          description: Product not found.
    delete:
      operationId: deleteProduct
      summary: Delete a product
      description: Permanently removes the product from the catalog. This action cannot be undone.
      tags: [Products]
      parameters:
        - name: productId
          in: path
          required: true
          description: Unique product identifier (UUID v4).
          schema:
            type: string
            format: uuid
      responses:
        '204':
          description: Product deleted. No content returned.
        '404':
          description: Product not found.
        '409':
          description: Product cannot be deleted while referenced by active orders.
  /orders:
    get:
      operationId: listOrders
      summary: List orders
      description: Returns a paginated list of orders, optionally filtered by status or customer.
      tags: [Orders]
      parameters:
        - name: status
          in: query
          required: false
          description: Filter orders by lifecycle status.
          schema:
            type: string
            enum: [pending, processing, shipped, delivered, cancelled]
        - name: customerId
          in: query
          required: false
          description: Filter orders belonging to a specific customer.
          schema:
            type: string
            format: uuid
        - name: limit
          in: query
          required: false
          description: Maximum number of orders per page.
          schema:
            type: integer
            default: 20
      responses:
        '200':
          description: Order list retrieved successfully.
    post:
      operationId: createOrder
      summary: Place an order
      description: Creates a new order for the specified line items.
      tags: [Orders]
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateOrderRequest'
      responses:
        '201':
          description: Order placed successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Order'
        '400':
          description: Invalid order data.
        '422':
          description: Insufficient stock for one or more items.
  /orders/{orderId}:
    get:
      operationId: getOrder
      summary: Get an order
      description: Returns the full order record including line items and status history.
      tags: [Orders]
      parameters:
        - name: orderId
          in: path
          required: true
          description: Unique order identifier (UUID v4).
          schema:
            type: string
            format: uuid
      responses:
        '200':
          description: Order retrieved successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Order'
        '404':
          description: Order not found.
  /orders/{orderId}/status:
    put:
      operationId: updateOrderStatus
      summary: Update order status
      description: Transitions the order to a new lifecycle status.
      tags: [Orders]
      parameters:
        - name: orderId
          in: path
          required: true
          description: Unique order identifier (UUID v4).
          schema:
            type: string
            format: uuid
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/UpdateOrderStatusRequest'
      responses:
        '200':
          description: Order status updated.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Order'
        '404':
          description: Order not found.
        '409':
          description: Invalid status transition for the current order state.
  /customers:
    get:
      operationId: listCustomers
      summary: List customers
      description: Returns a paginated list of registered customer accounts.
      tags: [Customers]
      parameters:
        - name: limit
          in: query
          required: false
          description: Maximum number of customers per page.
          schema:
            type: integer
            default: 20
      responses:
        '200':
          description: Customer list retrieved successfully.
    post:
      operationId: createCustomer
      summary: Register a customer
      description: Creates a new customer account. Email must be unique.
      tags: [Customers]
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateCustomerRequest'
      responses:
        '201':
          description: Customer registered successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Customer'
        '409':
          description: A customer with this email already exists.
  /customers/{customerId}:
    get:
      operationId: getCustomer
      summary: Get a customer
      description: Returns the customer profile for the specified identifier.
      tags: [Customers]
      parameters:
        - name: customerId
          in: path
          required: true
          description: Unique customer identifier (UUID v4).
          schema:
            type: string
            format: uuid
      responses:
        '200':
          description: Customer retrieved successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Customer'
        '404':
          description: Customer not found.
components:
  schemas:
    CreateProductRequest:
      type: object
      required: [name, price, category, sku]
      properties:
        name:
          type: string
          description: Product display name shown on the listing page.
        description:
          type: string
          description: Full product description. Supports plain text.
        price:
          type: number
          format: double
          description: Unit price in USD. Must be greater than zero.
          minimum: 0
        category:
          type: string
          description: Product category used for browsing and filtering.
          enum: [electronics, clothing, books, sports, home]
        sku:
          type: string
          description: Stock keeping unit — must be unique across the catalog.
        stock:
          type: integer
          description: Number of units currently available in the warehouse.
          minimum: 0
          default: 0
        tags:
          type: array
          description: Search and marketing tags for discoverability.
          items:
            type: string
    Product:
      type: object
      properties:
        productId:
          type: string
          format: uuid
          description: Immutable product identifier assigned at creation.
        name:
          type: string
          description: Product display name.
        description:
          type: string
          description: Full product description.
        price:
          type: number
          format: double
          description: Current unit price in USD.
        category:
          type: string
          enum: [electronics, clothing, books, sports, home]
          description: Product category.
        sku:
          type: string
          description: Unique stock keeping unit.
        stock:
          type: integer
          description: Available units in inventory.
        tags:
          type: array
          items:
            type: string
        createdAt:
          type: string
          format: date-time
        updatedAt:
          type: string
          format: date-time
    ProductPage:
      type: object
      properties:
        data:
          type: array
          items:
            $ref: '#/components/schemas/Product'
        nextCursor:
          type: string
          description: Cursor to retrieve the next page of results.
        totalCount:
          type: integer
          description: Total number of products matching the query.
    CreateOrderRequest:
      type: object
      required: [items]
      properties:
        customerEmail:
          type: string
          format: email
          description: Email address of the customer placing the order.
        items:
          type: array
          description: One or more products included in this order.
          minItems: 1
          items:
            $ref: '#/components/schemas/OrderLineItem'
        shippingAddress:
          $ref: '#/components/schemas/Address'
        notes:
          type: string
          description: Optional order notes or special delivery instructions.
    OrderLineItem:
      type: object
      required: [productId, quantity]
      properties:
        productId:
          type: string
          format: uuid
          description: Identifier of the product being ordered.
        quantity:
          type: integer
          minimum: 1
          description: Number of units ordered.
        unitPrice:
          type: number
          format: double
          description: Price per unit captured at time of order.
    Order:
      type: object
      properties:
        orderId:
          type: string
          format: uuid
          description: Immutable order identifier.
        customerEmail:
          type: string
          format: email
          description: Email address of the customer who placed the order.
        items:
          type: array
          items:
            $ref: '#/components/schemas/OrderLineItem'
        total:
          type: number
          format: double
          description: Total order value in USD.
        status:
          type: string
          enum: [pending, processing, shipped, delivered, cancelled]
          description: Current order lifecycle status.
        shippingAddress:
          $ref: '#/components/schemas/Address'
        createdAt:
          type: string
          format: date-time
        updatedAt:
          type: string
          format: date-time
    UpdateOrderStatusRequest:
      type: object
      required: [status]
      properties:
        status:
          type: string
          enum: [processing, shipped, delivered, cancelled]
          description: Target status for the order lifecycle transition.
    CreateCustomerRequest:
      type: object
      required: [email, name]
      properties:
        email:
          type: string
          format: email
          description: Customer email address. Must be unique across all accounts.
        name:
          type: string
          description: Customer full name.
        phone:
          type: string
          description: Contact phone number in E.164 format.
        address:
          $ref: '#/components/schemas/Address'
    Customer:
      type: object
      properties:
        customerId:
          type: string
          format: uuid
          description: Immutable customer identifier.
        email:
          type: string
          format: email
        name:
          type: string
        phone:
          type: string
        address:
          $ref: '#/components/schemas/Address'
        createdAt:
          type: string
          format: date-time
    Address:
      type: object
      properties:
        street:
          type: string
          description: Street address including house or apartment number.
        city:
          type: string
          description: City name.
        state:
          type: string
          description: State or province code.
        postalCode:
          type: string
          description: Postal or ZIP code.
        country:
          type: string
          description: ISO 3166-1 alpha-2 country code.`,

  newSpec: `openapi: 3.0.3
info:
  title: E-Commerce Platform API
  version: '1.1.0'
  description: >
    Core API for the e-commerce platform covering product catalog management,
    order processing, and customer account management.
tags:
  - name: Products
    description: Product catalog management.
  - name: Orders
    description: Order creation and lifecycle management.
  - name: Customers
    description: Customer account and profile management.
  - name: Discovery
    description: Product recommendations and search.
paths:
  /products:
    get:
      operationId: listProducts
      summary: List products
      description: Returns a paginated list of active products in the catalog.
      tags: [Products]
      parameters:
        - name: category
          in: query
          required: false
          description: Filter by product category.
          schema:
            type: string
            enum: [electronics, clothing, books, sports, home]
        - name: limit
          in: query
          required: false
          description: Maximum number of products per page. Defaults to 20.
          schema:
            type: integer
            default: 20
            maximum: 100
        - name: cursor
          in: query
          required: false
          description: Opaque pagination cursor from the previous page response.
          schema:
            type: string
      responses:
        '200':
          description: Product list retrieved successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ProductPage'
    post:
      operationId: createProduct
      summary: Create a product
      tags: [Products]
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateProductRequest'
      responses:
        '201':
          description: Product created successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Product'
        '400':
          description: Invalid product data supplied.
        '409':
          description: A product with this SKU already exists.
  /products/{productId}:
    get:
      operationId: getProduct
      summary: Get a product
      description: Returns the full product record for the specified identifier.
      tags: [Products]
      parameters:
        - name: productId
          in: path
          required: true
          description: Unique product identifier (UUID v4).
          schema:
            type: string
            format: uuid
      responses:
        '200':
          description: Product retrieved successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Product'
        '404':
          description: Product not found.
    put:
      operationId: updateProduct
      summary: Update a product
      tags: [Products]
      parameters:
        - name: productId
          in: path
          required: true
          schema:
            type: string
            format: uuid
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateProductRequest'
      responses:
        '200':
          description: Product updated successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Product'
        '404':
          description: Product not found.
  /orders:
    get:
      operationId: listOrders
      summary: List orders
      description: Returns a paginated list of orders, optionally filtered by status or customer.
      tags: [Orders]
      parameters:
        - name: status
          in: query
          required: false
          description: Filter orders by lifecycle status.
          schema:
            type: string
            enum: [pending, processing, shipped, delivered]
        - name: customerId
          in: query
          required: false
          description: Filter orders belonging to a specific customer.
          schema:
            type: string
            format: uuid
        - name: limit
          in: query
          required: false
          description: Maximum number of orders per page.
          schema:
            type: integer
            default: 20
      responses:
        '200':
          description: Order list retrieved successfully.
    post:
      operationId: createOrder
      summary: Place an order
      description: Creates a new order for the specified line items. Customer email is now required.
      tags: [Orders]
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateOrderRequest'
      responses:
        '201':
          description: Order placed successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Order'
        '400':
          description: Invalid order data.
        '422':
          description: Insufficient stock for one or more items.
  /orders/{orderId}:
    get:
      operationId: getOrder
      summary: Get an order
      description: Returns the full order record including line items and status history.
      tags: [Orders]
      parameters:
        - name: orderId
          in: path
          required: true
          description: Unique order identifier (UUID v4).
          schema:
            type: string
            format: uuid
      responses:
        '200':
          description: Order retrieved successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Order'
        '404':
          description: Order not found.
  /orders/{orderId}/status:
    put:
      operationId: updateOrderStatus
      summary: Update order status
      description: Transitions the order to a new lifecycle status.
      tags: [Orders]
      parameters:
        - name: orderId
          in: path
          required: true
          description: Unique order identifier (UUID v4).
          schema:
            type: string
            format: uuid
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/UpdateOrderStatusRequest'
      responses:
        '200':
          description: Order status updated.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Order'
        '404':
          description: Order not found.
        '409':
          description: Invalid status transition for the current order state.
  /customers:
    get:
      operationId: listCustomers
      summary: List customers
      description: Returns a paginated list of registered customer accounts.
      tags: [Customers]
      parameters:
        - name: limit
          in: query
          required: false
          description: Maximum number of customers per page.
          schema:
            type: integer
            default: 20
      responses:
        '200':
          description: Customer list retrieved successfully.
    post:
      operationId: createCustomer
      summary: Register a customer
      description: Creates a new customer account. Email must be unique.
      tags: [Customers]
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateCustomerRequest'
      responses:
        '201':
          description: Customer registered successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Customer'
        '409':
          description: A customer with this email already exists.
  /customers/{customerId}:
    get:
      operationId: getCustomer
      summary: Get a customer
      description: Returns the customer profile for the specified identifier.
      tags: [Customers]
      parameters:
        - name: customerId
          in: path
          required: true
          description: Unique customer identifier (UUID v4).
          schema:
            type: string
            format: uuid
      responses:
        '200':
          description: Customer retrieved successfully.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/Customer'
        '404':
          description: Customer not found.
  /recommendations:
    get:
      operationId: getRecommendations
      summary: Get product recommendations
      tags: [Discovery]
      parameters:
        - name: customerId
          in: query
          required: false
          schema:
            type: string
            format: uuid
        - name: limit
          in: query
          required: false
          schema:
            type: integer
            default: 10
            maximum: 50
      responses:
        '200':
          description: Recommendations retrieved.
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/ProductPage'
  /products/{productId}/reviews:
    get:
      operationId: listProductReviews
      summary: List product reviews
      tags: [Products]
      parameters:
        - name: productId
          in: path
          required: true
          schema:
            type: string
            format: uuid
        - name: limit
          in: query
          required: false
          schema:
            type: integer
            default: 20
      responses:
        '200':
          description: Review list retrieved.
components:
  schemas:
    CreateProductRequest:
      type: object
      required: [name, price, category, sku]
      properties:
        name:
          type: string
          description: Product display name shown on the listing page.
        description:
          type: string
          description: Full product description. Supports plain text.
        price:
          type: number
          format: double
          description: Unit price in USD. Must be greater than zero.
          minimum: 0
        category:
          type: string
          description: Product category used for browsing and filtering.
          enum: [electronics, clothing, books, sports, home]
        sku:
          type: string
          description: Stock keeping unit — must be unique across the catalog.
        inventoryCount:
          type: integer
          minimum: 0
          default: 0
        tags:
          type: array
          description: Search and marketing tags for discoverability.
          items:
            type: string
    Product:
      type: object
      properties:
        productId:
          type: string
          format: uuid
          description: Immutable product identifier assigned at creation.
        name:
          type: string
          description: Product display name.
        description:
          type: string
          description: Full product description.
        price:
          type: number
          format: double
          description: Current unit price in USD.
        category:
          type: string
          enum: [electronics, clothing, books, sports, home]
          description: Product category.
        sku:
          type: string
          description: Unique stock keeping unit.
        inventoryCount:
          type: integer
        rating:
          type: number
          format: float
          description: Average customer rating from 1.0 to 5.0.
          minimum: 1
          maximum: 5
        tags:
          type: array
          items:
            type: string
        createdAt:
          type: string
          format: date-time
        updatedAt:
          type: string
          format: date-time
    ProductPage:
      type: object
      properties:
        data:
          type: array
          items:
            $ref: '#/components/schemas/Product'
        nextCursor:
          type: string
          description: Cursor to retrieve the next page of results.
        totalCount:
          type: integer
          description: Total number of products matching the query.
    CreateOrderRequest:
      type: object
      required: [customerEmail, items]
      properties:
        customerEmail:
          type: string
          format: email
          description: Email address of the customer placing the order. Required as of v1.1.
        items:
          type: array
          description: One or more products included in this order.
          minItems: 1
          items:
            $ref: '#/components/schemas/OrderLineItem'
        couponCode:
          type: string
        shippingAddress:
          $ref: '#/components/schemas/Address'
        notes:
          type: string
          description: Optional order notes or special delivery instructions.
    OrderLineItem:
      type: object
      required: [productId, quantity]
      properties:
        productId:
          type: string
          format: uuid
          description: Identifier of the product being ordered.
        quantity:
          type: integer
          minimum: 1
          description: Number of units ordered.
        unitPrice:
          type: number
          format: double
          description: Price per unit captured at time of order.
    Order:
      type: object
      properties:
        orderId:
          type: string
          format: uuid
          description: Immutable order identifier.
        customerEmail:
          type: string
          format: email
          description: Email address of the customer who placed the order.
        items:
          type: array
          items:
            $ref: '#/components/schemas/OrderLineItem'
        total:
          type: number
          format: double
          description: Total order value in USD.
        status:
          type: string
          enum: [pending, processing, shipped, delivered]
          description: Current order lifecycle status.
        couponCode:
          type: string
        shippingAddress:
          $ref: '#/components/schemas/Address'
        createdAt:
          type: string
          format: date-time
        updatedAt:
          type: string
          format: date-time
    UpdateOrderStatusRequest:
      type: object
      required: [status]
      properties:
        status:
          type: string
          enum: [processing, shipped, delivered]
          description: Target status for the order lifecycle transition.
    CreateCustomerRequest:
      type: object
      required: [email, name]
      properties:
        email:
          type: string
          format: email
          description: Customer email address. Must be unique across all accounts.
        name:
          type: string
          description: Customer full name.
        phone:
          type: string
          description: Contact phone number in E.164 format.
        address:
          $ref: '#/components/schemas/Address'
    Customer:
      type: object
      properties:
        customerId:
          type: string
          format: uuid
          description: Immutable customer identifier.
        email:
          type: string
          format: email
        name:
          type: string
        phone:
          type: string
        address:
          $ref: '#/components/schemas/Address'
        createdAt:
          type: string
          format: date-time
    Address:
      type: object
      properties:
        street:
          type: string
          description: Street address including house or apartment number.
        city:
          type: string
          description: City name.
        state:
          type: string
          description: State or province code.
        postalCode:
          type: string
          description: Postal or ZIP code.
        country:
          type: string
          description: ISO 3166-1 alpha-2 country code.`,
};

export const sampleScenarios: SampleScenario[] = [ecommercePlatformScenario];
