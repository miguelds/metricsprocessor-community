# 🧱 BLOQUE 7 — Persistencia (versión Miguel + Copilot, nivel 10)


## 1️⃣ Diferencia entre FetchType.LAZY y EAGER

### LAZY (perezoso)
Carga la relación solo cuando se accede a ella.

java
@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
private List<Order> orders;
✔ Más eficiente
✔ Evita cargar datos innecesarios
✔ Evita explosiones de memoria
✔ Es el valor recomendado en el 99% de los casos

### EAGER (ansioso)
Carga la relación siempre, aunque no la necesites.

java
@OneToMany(mappedBy = "user", fetch = FetchType.EAGER)
private List<Order> orders;
❌ Puede generar queries gigantes
❌ Puede traer miles de registros sin necesidad
❌ Puede provocar N+1 queries
❌ Puede romper el rendimiento en producción

👉 Regla de oro:  
Nunca uses EAGER en colecciones. Jamás.

## 2️⃣ Cómo mapear una relación @OneToMany correctamente
Ejemplo clásico: User → Orders

User.java
java
@Entity
public class User {

    @Id
    private Long id;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();
}
Order.java
java
@Entity
public class Order {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;
}
✔ LAZY en ambos lados
✔ mappedBy en el lado “uno”
✔ @ManyToOne siempre LAZY (desde Hibernate 5.3)

## 3️⃣ Cómo evitar N+1 queries
El famoso problema:

1 query para obtener usuarios

N queries para obtener sus pedidos

Soluciones:

✔ A) JOIN FETCH
java
@Query("SELECT u FROM User u JOIN FETCH u.orders")
List<User> findAllWithOrders();
✔ B) @EntityGraph
java
@EntityGraph(attributePaths = "orders")
List<User> findAll();
✔ C) Batch size (Hibernate)
En application.yml:

yaml
spring.jpa.properties.hibernate.default_batch_fetch_size: 50
Hibernate agrupa las cargas en lotes.

✔ D) DTO Projections
java
@Query("SELECT new com.example.UserOrderDTO(u.name, o.total) FROM User u JOIN u.orders o")
List<UserOrderDTO> findUserOrders();
## 4️⃣ Qué es Flyway o Liquibase
Son herramientas de versionado de base de datos.

Flyway
Basado en scripts SQL

Muy simple

Muy usado en microservicios

Convención: V1__init.sql, V2__add_table.sql

Liquibase
Más potente

Permite XML, YAML, JSON

Permite rollback

Ideal para entornos enterprise

## 5️⃣ Cómo versionar cambios de base de datos
Ejemplo con Flyway:

Código
src/main/resources/db/migration/
V1__create_user_table.sql
V2__add_order_table.sql
V3__add_audit_table.sql
Flyway detecta la versión y aplica solo las nuevas.

✔ Control de versiones
✔ Reproducible
✔ Evita “scripts sueltos”
✔ Perfecto para CI/CD