import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Horarios {

    static class Banda {
        String nombre;
        int popularidad;
        String genero;

        Banda(String nombre, int popularidad, String genero) {
            this.nombre = nombre;
            this.popularidad = popularidad;
            this.genero = genero;
        }
    }

    static class Individuo {
        int[] cromosoma;
        double fitness;

        Individuo(int[] cromosoma) {
            this.cromosoma = cromosoma.clone();
            this.fitness = evaluarHorario(this.cromosoma);
        }
    }

    static final int TAM_POBLACION = 30;
    static final int GENERACIONES = 60;
    static final int HIJOS_POR_GENERACION = 12;
    static final int TAM_TORNEO = 3;
    static final double PROB_MUTACION = 0.12;
    static final long SEMILLA = 20261022L;

    static Banda[] bandas;
    static int numFranjas;
    static int numEscenarios;
    static int numSlots;
    static int[] estadoInicial;
    static boolean inicializado = false;

    static int[] mejorEstadoHC;
    static double costoFinalHC;
    static int iteracionesHC;
    static boolean hcEjecutado = false;

    static int[] mejorEstadoSA;
    static double costoFinalSA;
    static int iteracionesSA;
    static boolean saEjecutado = false;

    static int[] mejorEstadoGA;
    static double costoFinalGA;
    static double fitnessInicialGA;
    static double promedioInicialGA;
    static double promedioFinalGA;
    static boolean gaEjecutado = false;

    static final Comparator<Individuo> POR_FITNESS =
            (a, b) -> Double.compare(b.fitness, a.fitness);

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n============================================");
            System.out.println(" SISTEMA INTELIGENTE DE OPTIMIZACION");
            System.out.println(" Caso: Horarios de Festival de Musica");
            System.out.println("============================================");
            System.out.println("1. Cargar escenario");
            System.out.println("2. Ejecutar Hill Climbing");
            System.out.println("3. Ejecutar Simulated Annealing");
            System.out.println("4. Ejecutar Algoritmo Genetico");
            System.out.println("5. Comparar los tres algoritmos");
            System.out.println("6. Ejecutar los tres y comparar");
            System.out.println("7. Verificar restricciones CSP");
            System.out.println("8. Discriminante lineal");
            System.out.println("9. K-medias");
            System.out.println("10. Salir");
            System.out.print("Seleccione una opcion: ");

            opcion = leerOpcion(sc);
            switch (opcion) {
                case 1 -> cargarParametros();
                case 2 -> ejecutarHillClimbing();
                case 3 -> ejecutarSimulatedAnnealing();
                case 4 -> ejecutarAlgoritmoGenetico();
                case 5 -> mostrarComparacion();
                case 6 -> {
                    if (!inicializado) {
                        System.out.println("Primero cargue el escenario (opcion 1).");
                    } else {
                        ejecutarHillClimbing();
                        ejecutarSimulatedAnnealing();
                        ejecutarAlgoritmoGenetico();
                        mostrarComparacion();
                    }
                }
                case 7 -> ejecutarCSP();
                case 8 -> ejecutarLDA();
                case 9 -> ejecutarKMedias();
                case 10 -> System.out.println("Saliendo del sistema...");
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 10);

        sc.close();
    }

    static int leerOpcion(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.print("Ingrese un numero entre 1 y 8: ");
            sc.next();
        }
        int opcion = sc.nextInt();
        sc.nextLine();
        return opcion;
    }

    // MODULO 1: DATOS DEL ESCENARIO
    static void cargarParametros() {
        numEscenarios = 2;
        numFranjas = 4;
        numSlots = numEscenarios * numFranjas;

        bandas = new Banda[]{
            new Banda("Ecos del Valle", 8, "Rock"),
            new Banda("Noche Electrica", 9, "Electronica"),
            new Banda("Ritmo Salvaje", 6, "Cumbia"),
            new Banda("Aurora Boreal", 7, "Pop"),
            new Banda("Fuego Cruzado", 5, "Rock"),
            new Banda("Selva Sonica", 9, "Electronica"),
            new Banda("Viento del Sur", 4, "Cumbia"),
            new Banda("Luz de Neon", 6, "Pop")
        };

        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < numSlots; i++) slots.add(i);
        Collections.shuffle(slots, new Random(SEMILLA));

        estadoInicial = new int[bandas.length];
        for (int i = 0; i < bandas.length; i++) estadoInicial[i] = slots.get(i);

        inicializado = true;
        hcEjecutado = false;
        saEjecutado = false;
        gaEjecutado = false;

        System.out.println("\n--- ESCENARIO CARGADO ---");
        System.out.printf("%d bandas, %d escenarios, %d franjas y %d espacios.%n",
                bandas.length, numEscenarios, numFranjas, numSlots);
        System.out.println("La puntuacion premia las franjas finales y penaliza los cruces");
        System.out.println("entre bandas populares o del mismo genero. Se busca maximizarla.");
        System.out.println("\nHorario inicial:");
        imprimirHorario(estadoInicial);
        System.out.printf("Puntuacion inicial: %.2f%n", evaluarHorario(estadoInicial));
    }

    // MODULO 2: HILL CLIMBING
    static void ejecutarHillClimbing() {
        if (!verificarEscenario()) return;

        int[] actual = estadoInicial.clone();
        double valorActual = evaluarHorario(actual);
        int mejoras = 0;
        int evaluaciones = 0;

        while (true) {
            int[] mejorVecino = null;
            double mejorValor = valorActual;

            for (int i = 0; i < actual.length - 1; i++) {
                for (int j = i + 1; j < actual.length; j++) {
                    int[] vecino = actual.clone();
                    intercambiar(vecino, i, j);
                    double valor = evaluarHorario(vecino);
                    evaluaciones++;
                    if (valor > mejorValor) {
                        mejorValor = valor;
                        mejorVecino = vecino;
                    }
                }
            }

            if (mejorVecino == null) break;
            actual = mejorVecino;
            valorActual = mejorValor;
            mejoras++;
            System.out.printf("HC mejora %d: %.2f%n", mejoras, valorActual);
        }

        mejorEstadoHC = actual.clone();
        costoFinalHC = valorActual;
        iteracionesHC = evaluaciones;
        hcEjecutado = true;

        System.out.println("\n--- HILL CLIMBING ---");
        System.out.printf("Optimo local respecto a intercambios: %.2f%n", costoFinalHC);
        System.out.printf("Mejoras: %d | Vecinos evaluados: %d%n", mejoras, evaluaciones);
        imprimirHorario(mejorEstadoHC);
    }

    // MODULO 3: SIMULATED ANNEALING
    static void ejecutarSimulatedAnnealing() {
        if (!verificarEscenario()) return;

        Random azar = new Random(SEMILLA + 1);
        double temperatura = 100.0;
        double tasaEnfriamiento = 0.95;
        int maxIteraciones = 500;

        int[] actual = estadoInicial.clone();
        double valorActual = evaluarHorario(actual);
        int[] mejor = actual.clone();
        double mejorValor = valorActual;
        int aceptados = 0;
        int peoresAceptados = 0;

        System.out.println("\n--- SIMULATED ANNEALING ---");
        for (int i = 0; i < maxIteraciones; i++) {
            temperatura = Math.max(0.01, temperatura * tasaEnfriamiento);
            int[] vecino = generarVecino(actual, azar);
            double valorVecino = evaluarHorario(vecino);
            double delta = valorVecino - valorActual;

            if (delta > 0 || azar.nextDouble() < Math.exp(delta / temperatura)) {
                actual = vecino;
                valorActual = valorVecino;
                aceptados++;
                if (delta < 0) peoresAceptados++;

                if (valorActual > mejorValor) {
                    mejor = actual.clone();
                    mejorValor = valorActual;
                    System.out.printf("Nuevo mejor: %.2f (T=%.2f)%n", mejorValor, temperatura);
                }
            }
        }

        mejorEstadoSA = mejor;
        costoFinalSA = mejorValor;
        iteracionesSA = maxIteraciones;
        saEjecutado = true;

        System.out.printf("Mejor puntuacion: %.2f | Evaluaciones: %d%n", costoFinalSA, maxIteraciones);
        System.out.printf("Movimientos aceptados: %d | Empeoramientos aceptados: %d%n",
                aceptados, peoresAceptados);
        imprimirHorario(mejorEstadoSA);
    }

    // MODULO 5: POBLACION INICIAL
    static List<Individuo> inicializarPoblacion(Random azar) {
        List<Individuo> poblacion = new ArrayList<>();
        poblacion.add(new Individuo(estadoInicial));

        for (int i = 1; i < TAM_POBLACION; i++) {
            int[] cromosoma = estadoInicial.clone();
            for (int j = cromosoma.length - 1; j > 0; j--) {
                intercambiar(cromosoma, j, azar.nextInt(j + 1));
            }
            poblacion.add(new Individuo(cromosoma));
        }
        poblacion.sort(POR_FITNESS);
        return poblacion;
    }

    // MODULO 6: SELECCION POR TORNEO
    static Individuo seleccionarPadre(List<Individuo> poblacion, Random azar) {
        Individuo mejor = null;
        for (int i = 0; i < TAM_TORNEO; i++) {
            Individuo candidato = poblacion.get(azar.nextInt(poblacion.size()));
            if (mejor == null || candidato.fitness > mejor.fitness) mejor = candidato;
        }
        return mejor;
    }

    // MODULO 7: CRUCE OX Y MUTACION
    static int[] cruzar(int[] padre1, int[] padre2, Random azar) {
        int n = padre1.length;
        int inicio = azar.nextInt(n);
        int fin = azar.nextInt(n);
        if (inicio > fin) {
            int temporal = inicio;
            inicio = fin;
            fin = temporal;
        }

        int[] hijo = new int[n];
        Arrays.fill(hijo, -1);
        boolean[] usados = new boolean[numSlots];

        for (int i = inicio; i <= fin; i++) {
            hijo[i] = padre1[i];
            usados[hijo[i]] = true;
        }

        int posicion = (fin + 1) % n;
        for (int k = 0; k < n; k++) {
            int gen = padre2[(fin + 1 + k) % n];
            if (!usados[gen]) {
                hijo[posicion] = gen;
                usados[gen] = true;
                posicion = (posicion + 1) % n;
            }
        }
        return hijo;
    }

    static void mutar(int[] cromosoma, Random azar) {
        if (azar.nextDouble() < PROB_MUTACION) {
            int i = azar.nextInt(cromosoma.length);
            int j = azar.nextInt(cromosoma.length - 1);
            if (j >= i) j++;
            intercambiar(cromosoma, i, j);
        }
    }

    // MODULO 8: EVOLUCION Y REEMPLAZO
    static void ejecutarAlgoritmoGenetico() {
        if (!verificarEscenario()) return;

        Random azar = new Random(SEMILLA + 2);
        List<Individuo> poblacion = inicializarPoblacion(azar);
        fitnessInicialGA = poblacion.get(0).fitness;
        promedioInicialGA = promedioFitness(poblacion);

        System.out.println("\n--- ALGORITMO GENETICO ---");
        System.out.printf("Poblacion: %d | Generaciones: %d | Mutacion: %.0f%%%n",
                TAM_POBLACION, GENERACIONES, PROB_MUTACION * 100);
        System.out.println("Generacion 0: fitness de toda la poblacion");
        for (int i = 0; i < poblacion.size(); i++) {
            System.out.printf("Individuo %02d: %.2f%n", i + 1, poblacion.get(i).fitness);
        }
        System.out.printf("Mejor de generacion 0: %.2f | Promedio: %.2f%n",
                fitnessInicialGA, promedioInicialGA);
        System.out.println("\nGeneracion | Mejor fitness | Promedio fitness | Reemplazos");
        System.out.printf("%10d | %13.2f | %15.2f | %10s%n",
                0, fitnessInicialGA, promedioInicialGA, "-");

        for (int g = 1; g <= GENERACIONES; g++) {
            int reemplazos = 0;
            List<Individuo> hijos = new ArrayList<>();

            for (int h = 0; h < HIJOS_POR_GENERACION; h++) {
                Individuo padre1 = seleccionarPadre(poblacion, azar);
                Individuo padre2 = seleccionarPadre(poblacion, azar);
                int[] cromosoma = cruzar(padre1.cromosoma, padre2.cromosoma, azar);
                mutar(cromosoma, azar);
                hijos.add(new Individuo(cromosoma));
            }

            hijos.sort(POR_FITNESS);
            for (Individuo hijo : hijos) {
                poblacion.sort(POR_FITNESS);
                int peor = poblacion.size() - 1;
                if (hijo.fitness > poblacion.get(peor).fitness) {
                    poblacion.set(peor, hijo);
                    reemplazos++;
                }
            }
            poblacion.sort(POR_FITNESS);
            System.out.printf("%10d | %13.2f | %15.2f | %10d%n",
                    g, poblacion.get(0).fitness, promedioFitness(poblacion), reemplazos);
        }

        mejorEstadoGA = poblacion.get(0).cromosoma.clone();
        costoFinalGA = poblacion.get(0).fitness;
        promedioFinalGA = promedioFitness(poblacion);
        gaEjecutado = true;

        System.out.println("\nMejor horario obtenido por el algoritmo genetico:");
        imprimirHorario(mejorEstadoGA);
        System.out.printf("Mejor fitness: %.2f | Mejora respecto al mejor inicial: %.2f%n",
                costoFinalGA, costoFinalGA - fitnessInicialGA);
    }

    // MODULO 9: COMPARACION FINAL
    static void mostrarComparacion() {
        if (!hcEjecutado || !saEjecutado || !gaEjecutado) {
            System.out.println("Ejecute primero los tres algoritmos (opciones 2, 3 y 4, o bien 6).");
            return;
        }

        System.out.println("\n--- COMPARACION FINAL ---");
        System.out.printf("%-22s %12s %16s%n", "Algoritmo", "Puntuacion", "Evaluaciones");
        System.out.printf("%-22s %12.2f %16d%n", "Hill Climbing", costoFinalHC, iteracionesHC);
        System.out.printf("%-22s %12.2f %16d%n", "Simulated Annealing", costoFinalSA, iteracionesSA);
        System.out.printf("%-22s %12.2f %16d%n", "Algoritmo Genetico", costoFinalGA,
                TAM_POBLACION + GENERACIONES * HIJOS_POR_GENERACION);
        System.out.printf("\nAG: mejor inicial = %.2f, mejor final = %.2f%n", fitnessInicialGA, costoFinalGA);
        System.out.printf("AG: promedio inicial = %.2f, promedio final = %.2f%n",
                promedioInicialGA, promedioFinalGA);

        double mejor = Math.max(costoFinalHC, Math.max(costoFinalSA, costoFinalGA));
        System.out.printf("Mejor puntuacion observada: %.2f%n", mejor);
        System.out.println("Los algoritmos pueden empatar. Este resultado no demuestra un optimo global.");
    }

    // MODULO 10: PROBLEMA DE SATISFACCION DE RESTRICCIONES
    static List<String> verificarRestricciones(int[] estado) {
        List<String> incumplimientos = new ArrayList<>();
        if (estado == null || estado.length != bandas.length) {
            incumplimientos.add("Global: cada banda debe tener una asignacion.");
            return incumplimientos;
        }

        Set<Integer> ocupados = new HashSet<>();
        for (int i = 0; i < estado.length; i++) {
            int espacio = estado[i];
            // Unaria: el espacio asignado pertenece al dominio.
            if (espacio < 0 || espacio >= numSlots) {
                incumplimientos.add("Unaria: espacio invalido para " + bandas[i].nombre);
                continue;
            }
            // Global: todas las asignaciones deben ser diferentes (AllDifferent).
            if (!ocupados.add(espacio)) {
                incumplimientos.add("Global: espacio repetido " + espacio);
            }
            for (int j = 0; j < i; j++) {
                if (estado[j] < 0 || estado[j] >= numSlots) continue;
                if (espacio / numEscenarios != estado[j] / numEscenarios) continue;
                // Binarias: evitar coincidencias de popularidad alta y genero.
                if (bandas[i].popularidad >= 7 && bandas[j].popularidad >= 7) {
                    incumplimientos.add("Binaria (popularidad): " + bandas[i].nombre
                            + " y " + bandas[j].nombre);
                }
                if (bandas[i].genero.equals(bandas[j].genero)) {
                    incumplimientos.add("Binaria (genero): " + bandas[i].nombre
                            + " y " + bandas[j].nombre);
                }
            }
        }
        return incumplimientos;
    }

    static void mostrarFactibilidad(String algoritmo, int[] estado) {
        System.out.println("\nAlgoritmo: " + algoritmo);
        List<String> incumplimientos = verificarRestricciones(estado);
        if (incumplimientos.isEmpty()) {
            System.out.println("FACTIBLE: cumple todas las restricciones.");
        } else {
            System.out.println("NO FACTIBLE: restricciones incumplidas:");
            for (String error : incumplimientos) System.out.println(" - " + error);
        }
    }

    static void ejecutarCSP() {
        if (!verificarEscenario()) return;
        if (!hcEjecutado || !saEjecutado || !gaEjecutado) {
            System.out.println("Ejecute primero los tres algoritmos (opcion 6).");
            return;
        }
        System.out.println("\n--- MODULO 10: CSP ---");
        System.out.println("Variables: las ocho bandas del festival.");
        System.out.println("Dominio: espacios 0 a " + (numSlots - 1));
        System.out.println("Unaria: espacio valido para cada banda.");
        System.out.println("Binarias: sin coincidencias de bandas populares ni del mismo genero.");
        System.out.println("Global: todos los espacios asignados son diferentes.");
        mostrarFactibilidad("Hill Climbing", mejorEstadoHC);
        mostrarFactibilidad("Simulated Annealing", mejorEstadoSA);
        mostrarFactibilidad("Algoritmo Genetico", mejorEstadoGA);
    }


    // Datos CSV relativos a la raiz del proyecto (o a src/).
    static List<String> leerDatos(String archivo) throws IOException {
        Path ruta = Path.of("data", archivo);
        if (!Files.exists(ruta)) ruta = Path.of("..", "data", archivo);
        List<String> filas = Files.readAllLines(ruta);
        return filas.subList(1, filas.size());
    }

    static void ejecutarLDA() {
        System.out.println("\n--- MODULO 11: DISCRIMINANTE LINEAL ---");
        try {
            List<Double> a = new ArrayList<>(), b = new ArrayList<>();
            for (String fila : leerDatos("entrenamiento.csv")) {
                String[] c = fila.split(",");
                double valor = Double.parseDouble(c[1]);
                if (c[2].equals("Moderada")) a.add(valor);
                else if (c[2].equals("Alta")) b.add(valor);
                else throw new IllegalArgumentException("Clase desconocida");
            }
            if (a.size() < 10 || b.size() < 10) throw new IllegalArgumentException("Se requieren 10 datos por clase");
            double sumaA = a.stream().mapToDouble(Double::doubleValue).sum();
            double sumaB = b.stream().mapToDouble(Double::doubleValue).sum();
            double mediaA = sumaA / a.size(), mediaB = sumaB / b.size();
            double corte = (mediaA + mediaB) / 2;
            System.out.println("Moderada: " + a);
            System.out.println("Alta: " + b);
            System.out.printf(Locale.US, "Media moderada = %.2f / %d = %.2f%n", sumaA, a.size(), mediaA);
            System.out.printf(Locale.US, "Media alta = %.2f / %d = %.2f%n", sumaB, b.size(), mediaB);
            System.out.printf(Locale.US, "Punto de corte = (%.2f + %.2f) / 2 = %.2f%n", mediaA, mediaB, corte);
            for (String fila : leerDatos("casos_nuevos.csv")) {
                String[] c = fila.split(",");
                double x = Double.parseDouble(c[1]);
                String clase = x >= corte ? "Alta" : "Moderada";
                System.out.printf(Locale.US, "%s: %.2f -> %s%n", c[0], x, clase);
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Error en datos LDA: " + e.getMessage());
        }
    }

    static void ejecutarKMedias() {
        System.out.println("\n--- MODULO 12: K-MEDIAS (k=3) ---");
        try {
            List<String> nombres = new ArrayList<>();
            List<Double> valores = new ArrayList<>();
            for (String fila : leerDatos("agrupamiento.csv")) {
                String[] c = fila.split(",");
                nombres.add(c[0]); valores.add(Double.parseDouble(c[1]));
            }
            if (valores.size() < 20) throw new IllegalArgumentException("Se requieren 20 datos");
            double[] centros = {2, 5, 8};
            System.out.println("Centroides iniciales: " + Arrays.toString(centros));
            for (int iter = 1; iter <= 100; iter++) {
                double[] sumas = new double[3]; int[] conteos = new int[3];
                List<List<String>> grupos = new ArrayList<>();
                for (int j = 0; j < 3; j++) grupos.add(new ArrayList<>());
                for (int i = 0; i < valores.size(); i++) {
                    double x = valores.get(i); int mejor = 0;
                    for (int j = 1; j < 3; j++) {
                        if (Math.abs(x-centros[j]) < Math.abs(x-centros[mejor])) mejor = j;
                    }
                    grupos.get(mejor).add(nombres.get(i) + " (" + x + ")");
                    sumas[mejor] += x; conteos[mejor]++;
                }
                double[] nuevos = centros.clone();
                System.out.println("Iteracion " + iter);
                for (int j = 0; j < 3; j++) {
                    if (conteos[j] > 0) nuevos[j] = sumas[j] / conteos[j];
                    System.out.printf(Locale.US, "Grupo %d: %s%nNuevo centroide: %.4f (%d datos)%n", j+1, grupos.get(j), nuevos[j], conteos[j]);
                }
                boolean estable = true;
                for (int j = 0; j < 3; j++) if (Math.abs(nuevos[j]-centros[j]) > 1e-9) estable = false;
                centros = nuevos;
                if (estable) { System.out.println("Convergencia alcanzada. Grupos de popularidad baja, media y alta."); return; }
            }
            System.out.println("Limite de iteraciones alcanzado sin convergencia.");
        } catch (IOException | RuntimeException e) {
            System.out.println("Error en datos K-medias: " + e.getMessage());
        }
    }

    static double evaluarHorario(int[] estado) {
        double valor = 0;
        Map<Integer, List<Integer>> porFranja = new HashMap<>();

        for (int i = 0; i < estado.length; i++) {
            int franja = estado[i] / numEscenarios;
            porFranja.computeIfAbsent(franja, k -> new ArrayList<>()).add(i);
        }

        for (List<Integer> grupo : porFranja.values()) {
            for (int a = 0; a < grupo.size(); a++) {
                for (int b = a + 1; b < grupo.size(); b++) {
                    Banda ba = bandas[grupo.get(a)];
                    Banda bb = bandas[grupo.get(b)];
                    if (ba.popularidad >= 7 && bb.popularidad >= 7) {
                        valor -= (ba.popularidad + bb.popularidad) * 2.0;
                    }
                    if (ba.genero.equals(bb.genero)) valor -= 5.0;
                }
            }
        }

        for (int i = 0; i < estado.length; i++) {
            int franja = estado[i] / numEscenarios;
            if (franja >= numFranjas - 2) {
                valor += bandas[i].popularidad * 3.0;
            } else {
                valor += bandas[i].popularidad;
            }
        }
        return valor;
    }

    static int[] generarVecino(int[] estado, Random azar) {
        int[] vecino = estado.clone();
        int i = azar.nextInt(vecino.length);
        int j = azar.nextInt(vecino.length - 1);
        if (j >= i) j++;
        intercambiar(vecino, i, j);
        return vecino;
    }

    static void intercambiar(int[] cromosoma, int i, int j) {
        int temporal = cromosoma[i];
        cromosoma[i] = cromosoma[j];
        cromosoma[j] = temporal;
    }

    static double promedioFitness(List<Individuo> poblacion) {
        double suma = 0;
        for (Individuo individuo : poblacion) suma += individuo.fitness;
        return suma / poblacion.size();
    }

    static boolean verificarEscenario() {
        if (!inicializado) {
            System.out.println("Primero debe cargar el escenario (opcion 1).");
            return false;
        }
        return true;
    }

    static void imprimirHorario(int[] estado) {
        String[][] tabla = new String[numFranjas][numEscenarios];
        for (int i = 0; i < estado.length; i++) {
            int franja = estado[i] / numEscenarios;
            int escenario = estado[i] % numEscenarios;
            tabla[franja][escenario] = bandas[i].nombre + "(" + bandas[i].popularidad + ")";
        }

        for (int f = 0; f < numFranjas; f++) {
            StringBuilder linea = new StringBuilder("Franja " + (f + 1) + ": ");
            for (int e = 0; e < numEscenarios; e++) {
                if (e > 0) linea.append(" | ");
                linea.append("Esc").append(e + 1).append("=")
                        .append(tabla[f][e] != null ? tabla[f][e] : "-");
            }
            System.out.println(linea);
        }
    }
}
