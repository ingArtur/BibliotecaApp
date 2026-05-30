# Sistema de Gestión de Biblioteca

Prototipo en **Java** de gestion libros y usuarios usando **estructuras de datos lineales implementadas desde cero** (lista enlazada, pila y cola).

## Clonar el repositorio

```bash
git clone https://github.com/ingArtur/BibliotecaApp.git
cd BibliotecaApp
```

## Cómo abrir y ejecutar en IntelliJ IDEA

1. Abre IntelliJ → **Open** → selecciona la carpeta `BibliotecaApp`.
2. Si IntelliJ no detecta el SDK, ve a **File → Project Structure → Project** y selecciona un **JDK 17 o superior** (el proyecto se probó con JDK 21).
3. Marca la carpeta `src` como *Sources Root* si no lo está: clic derecho sobre `src` → **Mark Directory as → Sources Root**.
4. Abre `src/Main.java` y pulsa el botón (run) para ejecutar la aplicación.
5. Para ver las pruebas, abre `src/ui/Pruebas.java` y ejecútala con el boton verde.

> **Importante (acentos en consola):** para que los acentos y recuadros se vean bien, ve a
> **Help → Edit Custom VM Options** y agrega `-Dfile.encoding=UTF-8`, o en
> **Settings → Editor → File Encodings** deja todo en UTF-8.

## Estructura del proyecto

```
BibliotecaApp/
 src/
    modelo/        → Libro, Usuario, Prestamo
    estructuras/   → ListaEnlazada, Pila, Cola (implementación propia)
    servicio/      → Biblioteca (toda la lógica del proyecto)
    ui/            → MenuConsola (interfaz) y Pruebas (tests)
    Main.java      → punto de entrada
```

## Estructuras de datos usadas

Estructura  Tipo  Uso en el sistema

`ListaEnlazada`, Lineal dinámica Catálogo de libros, usuarios y préstamos activos
`Pila`,  LIFO,  Historial de acciones
`Cola`, FIFO,  Lista de espera / reservas de libros sin stock

## Funcionalidades

- Registrar y listar libros y usuarios (con validación de duplicados).
- Buscar libros por ISBN o por título parcial.
- Prestar y devolver libros con control de inventario y límite por usuario.
- Reservas automáticas: si no hay ejemplares, el usuario entra en cola FIFO y es atendido al devolverse un libro.
- Historial de acciones consultable.

## Datos de ejemplo

Al iniciar, el sistema precarga 3 libros y 2 usuarios para facilitar la demostración. Puedes prestar el libro con ISBN `978-0262` (1 ejemplar) a los usuarios `1001` y `1002` para ver el flujo de reservas en acción.
