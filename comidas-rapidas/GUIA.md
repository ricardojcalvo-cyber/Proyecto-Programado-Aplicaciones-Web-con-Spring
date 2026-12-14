# Guía de uso: Comidas Rápidas

Aplicación web para controlar las tareas y los suministros de un negocio de comidas rápidas.

## Arquitectura
Navegador o Postman → Controladores (`controller`, `api`) → Servicios (`service`, reglas de negocio) → Repositorios (`repository`, Spring Data JDBC) → MySQL en Docker.
Las entidades están en `data` y la seguridad en `config`. Spring entrega las dependencias por el constructor (inyección de dependencias).

## 1. Requisitos
JDK 21, IntelliJ IDEA, Docker Desktop y Postman.

## 2. Levantar la base de datos
1. Abra Docker Desktop y espere a que esté activo.
2. En la terminal de IntelliJ, dentro de la carpeta del proyecto: `docker compose up -d`
3. Verifique que `mysql-comidas` aparezca en ejecución. La primera vez espere cerca de un minuto.

## 3. Ejecutar
1. IntelliJ → File → Open → carpeta `comidas-rapidas` (abrir como proyecto Maven).
2. Project Structure → SDK 21.
3. Ejecute la clase `App` (o `mvnw.cmd spring-boot:run` en Windows).
4. Abra http://localhost:8080

## 4. Usuarios de prueba
| Usuario | Contraseña | Perfil |
|---|---|---|
| admin | admin123 | Administrativo |
| empleado | empleado123 | Empleado |

## 5. Qué puede hacer cada perfil
| Acción | Admin | Empleado |
|---|---|---|
| Ver tareas | Todas | Solo las suyas |
| Avanzar tareas | Todas | Solo las suyas |
| Asignar tareas | Sí | No |
| Crear insumos e ingresar inventario | Sí | No |
| Registrar consumo (cantidad negativa) | Sí | Sí |

## 6. Demostración paso a paso
1. Entre como `admin`, escriba una tarea, asígnela a `empleado` y presione **Asignar**: queda en PENDING.
2. Presione **Salir** y entre como `empleado`.
3. Presione **Avanzar**: PENDING → INPROGRESS. Presione otra vez: DONE, y el botón desaparece.
4. En Suministros escriba `-2` en Pan de hamburguesa y presione **Aplicar**.
5. Intente restar `-1000`: verá "Inventario insuficiente".
6. Detenga y vuelva a ejecutar la aplicación: los datos siguen guardados.

## 7. Pruebas con Postman
Import → `postman/coleccion.json`, y envíe las peticiones con la aplicación encendida.

| Petición | Respuesta esperada |
|---|---|
| GET /api/tasks, GET /api/supplies | 200 |
| POST /api/tasks, POST /api/supplies | 201 |
| PATCH /api/tasks/{id}/advance | 200; 409 si ya está DONE |
| PATCH /api/supplies/{id}/stock | 200; 409 si no alcanza |

Repetir "Crear insumo" devuelve 409 porque el nombre ya existe. La API no pide contraseña, como permite el enunciado.

## 8. Reglas de negocio
- Toda tarea nueva inicia en PENDING y avanza un paso a la vez; DONE es final.
- El inventario nunca es negativo y no se repiten nombres de insumos.
- Las contraseñas se guardan con BCrypt.

## 9. Ver los datos y apagar
- `docker exec -it mysql-comidas mysql -ucomidas -psecret comidasdb -e "SELECT * FROM tasks"`
- `docker compose down` apaga y conserva los datos; `docker compose down -v` los borra.
