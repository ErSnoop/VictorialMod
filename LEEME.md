# Geopolítico (Fabric 1.21.11) + GeoPings (Purpur 1.21.11)

## Compilar sin instalar nada (GitHub)
1. Crea un repositorio en github.com y sube TODO el contenido de esta carpeta, incluida `.github`.
   Si la web no sube la carpeta oculta: "Add file > Create new file", nombre `.github/workflows/build.yml`, y pega su contenido.
2. Pestaña Actions > Compilar > espera a que termine.
3. Descarga "jars". Si falla, copia el error y pásamelo.

## Compilar en tu PC
Con Java 21 y Gradle 9.2.1: `gradle -p mod build` y `gradle -p plugin build`.

## Instalar
- Cada jugador: `geopolitico-1.0.0.jar` + Fabric API en `mods/`.
- Servidor: `GeoPings-1.0.0.jar` en `plugins/`.
(No uses los jar que terminen en -sources.)

## Uso
- `+` abre el menú (se cambia en Opciones > Controles).
- `K` pone un ping (duración ajustable). Sobre un enemigo sale en rojo y avisa por chat.
- Los nombres pueden ir por líneas, espacios o comas.
