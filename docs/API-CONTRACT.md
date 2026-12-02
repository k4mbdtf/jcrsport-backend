# JCRSport - Contrato de API v1

Contrato obligatorio. No cambiar nombres de rutas, campos ni codigos de respuesta sin avisar al equipo.

- Base de rutas: `/api/v1`
- Autenticacion: header `Authorization: Bearer <token>`
- JWT con expiracion de 2 horas
- Puerto 8080, CORS habilitado para `http://localhost:5173`

## Roles

| Rol | Alcance |
|---|---|
| ADMIN | Acceso total |
| VENDEDOR | Lista y detalle de productos; lista y detalle de ordenes |
| CLIENTE | Solo la tienda (compra y sus propias compras) |

## Entidades

- `Categoria(id, nombre unico)`
- `Producto(id, name, description, price, offerPrice nullable, stock, image, categoria FK)`
- `Usuario(id, name, email unico, password BCrypt, rol)` con `Rol { ADMIN, VENDEDOR, CLIENTE }`
- `Boleta(id, fecha, usuario FK nullable, clienteNombre, clienteEmail, calle, comuna, indicaciones, total, estado)` con estado `"pagada"` o `"error"`
- `DetalleBoleta(id, boleta FK, producto FK, nombreProducto, precioUnitario, cantidad, subtotal)`

## JSON de producto

```json
{ "id": 1, "name": "...", "category": "Ropa", "categoryId": 1, "price": 64990, "offerPrice": null, "stock": 10, "image": "img/camisetacolocolo.jpg", "description": "..." }
```

Al crear o editar se recibe `categoryId` o `category` (por nombre; si no existe, se crea).

## Endpoints y permisos

| Metodo y ruta | Descripcion | Acceso |
|---|---|---|
| POST /auth/login | Body `{email, password}` | Publico |
| POST /auth/register | Body `{name, email, password}`; crea un CLIENTE | Publico |
| GET /productos, GET /productos/{id} | Listado y detalle | Publico |
| POST /productos, PUT /productos/{id}, DELETE /productos/{id} | Gestion de productos | ADMIN |
| GET /categorias | Listado | Publico |
| POST /categorias, PUT /categorias/{id}, DELETE /categorias/{id} | Gestion de categorias | ADMIN |
| POST /boletas | Crear compra | CLIENTE o ADMIN autenticado |
| GET /boletas, GET /boletas/{id} | Listado y detalle de ordenes | ADMIN y VENDEDOR |
| GET /boletas/mis-compras | Solo las boletas del usuario autenticado | CLIENTE |
| GET, POST, PUT, DELETE /usuarios | CRUD de usuarios | ADMIN |
| Swagger UI | Documentacion | Publico |

Login y registro responden:

```json
{ "token": "...", "user": { "id": 1, "name": "...", "email": "...", "role": "ADMIN" } }
```

## Crear boleta: POST /boletas

Entrada:

```json
{
  "customer": { "nombre": "", "email": "", "calle": "", "comuna": "", "indicaciones": "" },
  "items": [ { "productId": 1, "qty": 2 } ],
  "resultadoPago": "ok"
}
```

Reglas de negocio:

- El servidor ignora los precios del cliente y recalcula el total desde la base de datos (usa `offerPrice` si existe).
- Si `resultadoPago` es `"ok"`: valida que haya stock suficiente, descuenta el stock y guarda el estado `"pagada"`.
- Si es `"error"`: guarda el estado `"error"` y no descuenta stock.
- El detalle guarda el nombre y el precio unitario del momento de la compra.
- La operacion es transaccional.

Salida:

```json
{ "id": 1001, "date": "...", "customer": {}, "items": [ { "productId": 1, "name": "...", "price": 64990, "qty": 2 } ], "total": 129980, "status": "pagada" }
```

## Errores

Formato `{ "status": 400, "message": "..." }`.

| Codigo | Significado |
|---|---|
| 400 | Datos invalidos |
| 401 | Sin token o token invalido |
| 403 | Sin permiso |
| 404 | No encontrado |
| 409 | Stock insuficiente |

## Validaciones (Bean Validation)

- Nombre de producto: minimo 3 caracteres
- `price` mayor a 0
- `offerPrice`, si existe: mayor a 0 y menor que `price`
- `stock`: entero mayor o igual a 0
- Correo valido
- Contrasena obligatoria

## Usuarios semilla

| Correo | Clave | Rol |
|---|---|---|
| admin@jcrsport.cl | Admin123 | ADMIN |
| vendedor@jcrsport.cl | Vendedor123 | VENDEDOR |
| cliente@jcrsport.cl | Cliente123 | CLIENTE |

Tambien se cargan al inicio las categorias y los 3 productos de JCRSport.
