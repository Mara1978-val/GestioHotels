package gestiohotels_exerciciavaluable;

import java.util.HashMap;
import java.util.Scanner;
import java.util.ArrayList;

public class GestioReservesHotel {
    static final int N_ESTANDARD = 30;
    static final int N_SUITE = 20;
    static final int N_DELUXE = 10;
    static final int IVA = 21;
    static Scanner lectura = new Scanner(System.in);

    // HashMaps per preus i disponibilitat. Alguns són de consulta i altres es modifiquen dinàmicament
    static HashMap<String, Float> preusHabitacions = new HashMap<>(); // Consulta els preus d'habitacions
    static HashMap<String, Double> preusServeis = new HashMap<>(); // Consulta els preus dels serveis adicionals
    static HashMap<String, Integer> disponibilitatTipusHabitacio = new HashMap<>(); // Actualitza la disponibilitat d'habitacions
    static HashMap<String, Integer> capacitatInicial = new HashMap<>(); // Consulta les capacitats inicials d'habitacions
    
    // HashMap per emmagatzemar les reserves amb codi de reserva com a clau
    static HashMap<Integer, ArrayList<String>> reserves = new HashMap<>();

    public static void main(String[] args) {
        inicialitzarPreus();
        int opcio;

        // Bucle principal del programa per gestionar el menú
        do {
            mostrarMenu();
            opcio = lectura.nextInt();
            lectura.nextLine(); // Neteja el buffer
            gestionarOpcio(opcio);
        } while (opcio != 6);

        lectura.close();
    }

    // Inicialitza els preus dels tipus d’habitació i serveis, així com la disponibilitat inicial
    static void inicialitzarPreus() {
        // Tipus d’habitació i els seus preus
        preusHabitacions.put("Estàndard", 50f);
        preusHabitacions.put("Suite", 100f);
        preusHabitacions.put("Deluxe", 150f);

        // Serveis addicionals i els seus preus
        preusServeis.put("Esmorzar", 10.0);
        preusServeis.put("Gimnàs", 15.0);
        preusServeis.put("Spa", 20.0);
        preusServeis.put("Piscina", 25.0);

        // Inicialitzar la disponibilitat per a cada tipus d'habitació
        disponibilitatTipusHabitacio.put("Estàndard", N_ESTANDARD);
        disponibilitatTipusHabitacio.put("Suite", N_SUITE);
        disponibilitatTipusHabitacio.put("Deluxe", N_DELUXE);
        
        capacitatInicial.putAll(disponibilitatTipusHabitacio);
    }
    
    // Mostra el menú principal
    static void mostrarMenu() {
        System.out.println("\n===== Gestió de Reserves d'Hotel =====");
        System.out.println("1. Reservar una habitació");
        System.out.println("2. Alliberar una habitació");
        System.out.println("3. Consultar disponibilitat");
        System.out.println("4. Consultar dades d'una reserva");
        System.out.println("5. Consultar reserves per tipus");
        System.out.println("6. Sortir");
        System.out.print("Selecciona una opció: ");
    }

    // Gestiona l'opció seleccionada pel menú
    static void gestionarOpcio(int opcio) {
        switch (opcio) {
            case 1:
                reservarHabitacio();
                break;
            case 2:
                alliberarHabitacio();
                break;
            case 3:
                consultarDisponibilitat();
                break;
            case 4:
                obtindreReserva();
                break;
            case 5:
                obtindreReservaPerTipus();
                break;
            case 6:
                System.out.println("Sortint del sistema de reserves.");
                break;
            default:
                System.out.println("Opció no vàlida.");
        }
    }

    // Funció per reservar una habitació amb tipus i serveis
    static void reservarHabitacio() {
        String tipusHabitacio = seleccionarTipusHabitacioDisponible();
        if (tipusHabitacio == null) return;

        // Seleccionar servei addicional
        ArrayList<String> serveisSeleccionats = seleccionarServeis();

        // Calcular el preu total
        float preuTotal = calcularPreuTotal(tipusHabitacio, serveisSeleccionats);

        // Generar un codi de reserva
        int codiReserva = generarCodiReserva();

        //Emplenar ArrayList de detalls de la reserva
        ArrayList<String> reservaDetalls = new ArrayList<>();
        reservaDetalls.add(0, tipusHabitacio);
        reservaDetalls.add(1, String.valueOf(preuTotal));
        reservaDetalls.addAll(serveisSeleccionats);
        
        // Guardar la reserva en el HashMap
        reserves.put(codiReserva, reservaDetalls);
        
        // Actualitzar la disponibilitat
        int disponibles = disponibilitatTipusHabitacio.get(tipusHabitacio) - 1;
        disponibilitatTipusHabitacio.put(tipusHabitacio, disponibles);

        System.out.println("Reserva creada correctament.");
        System.out.println("Codi de reserva: " + codiReserva);
        System.out.printf("Preu total de la reserva: %.2f€%n", preuTotal);
    }
    
    static String seleccionarTipusHabitacio() {
        int opc;
        do {
            System.out.print("Introdueix un tipus d'habitació: 1(Estàndard), 2(Suite) o 3(Deluxe): ");
            opc = lectura.nextInt();
            lectura.nextLine();
            switch(opc) {
                case 1:
                    return "Estàndard";
                case 2:
                    return "Suite";
                case 3:
                    return "Deluxe";
                default:
                    System.out.println("No has triat una opció correcta.");
            }
        } while(opc < 1 || opc > 3);
        return null;
    }

    // Funció per seleccionar el tipus d'habitació i comprovar disponibilitat
    static String seleccionarTipusHabitacioDisponible() {

        String tipusHabitacio;
        
        System.out.println("\nTipus d'habitació disponibles:");
        for (String tipus : preusHabitacions.keySet()) {
            int disponibles = disponibilitatTipusHabitacio.get(tipus);
            System.out.println("- " + tipus + " (" + disponibles + " disponibles) - " + preusHabitacions.get(tipus) + "€ per nit");
        }
        
        tipusHabitacio = seleccionarTipusHabitacio();

        int disponibles = disponibilitatTipusHabitacio.get(tipusHabitacio);
        if (disponibles > 0) {
            return tipusHabitacio;
        } else {
            System.out.println("No queden habitacions disponibles de tipus " + tipusHabitacio + ".");
            return null;
        }
    }

    // Funció per seleccionar un servei addicional
    static ArrayList<String> seleccionarServeis() {
        int opc;
        String servei;
        ArrayList<String> serveis = new ArrayList();

        System.out.println("\nSelecciona un servei addicional:");
        System.out.println("Opcions: 1(Esmorzar - 10€), 2(Gimnàs - 15€), 3(Spa - 20€), 4(Piscina - 25€) o 0(Finalitzar)");
        do {
            System.out.print("Introdueix el servei: ");
            opc = lectura.nextInt();
            lectura.nextLine();

            switch(opc) {
                case 1:
                    servei = "Esmorzar";
                    if(!serveis.contains(servei)) serveis.add(servei);
                    else System.out.println("Ja has afegit " + servei);
                    break;
                case 2:
                    servei = "Gimnàs";
                    if(!serveis.contains(servei)) serveis.add(servei);
                    else System.out.println("Ja has afegit " + servei);
                    break;
                case 3:
                    servei = "Spa";
                    if(!serveis.contains(servei)) serveis.add(servei);
                    else System.out.println("Ja has afegit " + servei);
                    break;
                case 4:
                    servei = "Piscina";
                    if(!serveis.contains(servei)) serveis.add(servei);
                    else System.out.println("Ja has afegit " + servei);
                    break;
                case 0:
                    System.out.println("S'ha finalitzat la introducció de serveis adicionals");
                    break;
                default:
                    System.out.println("L'opció triada no és correcta.");
            }
        } while(opc != 0);

        return serveis;
    }

    // Funció per calcular el preu total de la reserva
    static float calcularPreuTotal(String tipusHabitacio, ArrayList<String> serveisSeleccionats) {
        float preuTotal = preusHabitacions.get(tipusHabitacio);
        
        for(String servei : serveisSeleccionats){
            preuTotal += preusServeis.get(servei);
        }

        preuTotal *= (1 + IVA / 100f);
        return preuTotal;
    }

    // Funció per generar un codi de reserva únic de tres xifres
    static int generarCodiReserva() {
        int codi;
        do {
            codi = (int) (Math.random()*900) + 100; // Genera un número de tres xifres (entre 100 i 999)
        } while (reserves.containsKey(codi));
        return codi;
    }
    
    // Funció per alliberar una habitació mitjançant el codi de reserva
    static void alliberarHabitacio(){
        String tipusHabitacio;
        
        System.out.print("Introdueix el codi de reserva per alliberar l'habitació: ");
        int codiReserva = lectura.nextInt();
        lectura.nextLine(); // Neteja el buffer
    
        if(reserves.containsKey(codiReserva)){
            tipusHabitacio = reserves.get(codiReserva).get(0);
            reserves.remove(codiReserva);
            disponibilitatTipusHabitacio.put(tipusHabitacio, disponibilitatTipusHabitacio.get(tipusHabitacio) + 1);
            System.out.println("Reserva alliberada correctament.");
        } else {
            System.out.println("Codi de reserva no trobat.");
        }
    }
    
    // Funció per consultar la disponibilitat d'habitacions
    static void consultarDisponibilitat() {
        System.out.println("\nDisponibilitat d'habitacions:");
        for (String tipus : disponibilitatTipusHabitacio.keySet() ){
            int disponibles = disponibilitatTipusHabitacio.get(tipus);
            int ocupades = capacitatInicial.get(tipus) - disponibles;
            System.out.println("- " + tipus + ": " + disponibles + " lliures, " + ocupades + " ocupades");
        }
    }

    // Funció per consultar la disponibilitat d'habitacions
    static void llistarReservesPerTipus(int[] codis, String tipus) {
        int codi = codis[0];
        if(reserves.get(codi).get(0).equals(tipus)){
            mostrarDadesReserva(codi);
        }
        if(codis.length > 1){
            int[] newCodis = new int[codis.length - 1];
           
            System.arraycopy(codis, 1, newCodis, 0, newCodis.length);
            llistarReservesPerTipus(newCodis, tipus);
        }
    }
    
        // Funció per consultar les dades d'una reserva a partir del codi
    static void obtindreReservaPerTipus() {
        String tipus = seleccionarTipusHabitacio();
        
        int [] codis = new int[reserves.size()];
        int i = 0;
        for (Integer codi : reserves.keySet()) {
            codis[i] = codi;
            i++;
        }
        llistarReservesPerTipus(codis, tipus);
    }
    
    // Funció per consultar les dades d'una reserva a partir del codi
    static void obtindreReserva() {
        System.out.print("Introdueix el codi de reserva: ");
        int codiReserva = lectura.nextInt();
        lectura.nextLine(); // Neteja el buffer
        mostrarDadesReserva(codiReserva);
    }
    
    // Funció per consultar les dades d'una reserva a partir del codi
    static void mostrarDadesReserva(int codi) {
        ArrayList<String> detallsReserva = reserves.get(codi);
        if (detallsReserva != null) {
            System.out.println("Dades de la reserva:");
            System.out.println("- Codi de reserva: " + codi);
            System.out.println("- Tipus d'habitació: " + detallsReserva.get(0));
            System.out.println("- Preu total: " +  detallsReserva.get(1) + "€");
            System.out.println("- Serveis adicionals: ");
            for(int i= 2; i < detallsReserva.size(); i++){
                System.out.println("   -> " +  detallsReserva.get(i));
            }            
        } else {
            System.out.println("Codi de reserva no trobat.");
        }
    }
}
