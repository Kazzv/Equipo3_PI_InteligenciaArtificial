# Sistema inteligente de optimización de horarios de un festival de música

Proyecto integrador de Inteligencia Artificial — Universidad Veracruzana, LIS 701.

## Integrantes

- Carlos de Jesús Miranda Becerra — matrícula pendiente
- María Montserrat Maldonado Barrientos — matrícula pendiente
- Ethan Yael Sarricolea Cortés — matrícula pendiente
- Erick Daniel Martínez Martínez — matrícula pendiente
- Enrique Vidó Villalvazo — matrícula pendiente

## Descripción

El sistema distribuye ocho bandas en dos escenarios y cuatro franjas horarias. Integra Hill Climbing, Simulated Annealing, algoritmo genético, verificación CSP, clasificación por discriminante lineal y K-medias. Los datos adicionales de aprendizaje son simulados, no mediciones reales.

## Ejecución

Requiere JDK 17 o superior. Desde la raíz del repositorio:

```bash
javac -encoding UTF-8 -d out src/Horarios.java
java -cp out Horarios
```

## Estructura

- `src/`: código Java de los módulos 1–12.
- `data/`: CSV de entrenamiento, casos nuevos y agrupamiento.
- `docs/`: resultados de la prueba; añadir aquí el informe final PDF.

