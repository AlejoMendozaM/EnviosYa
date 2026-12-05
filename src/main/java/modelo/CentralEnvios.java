package modelo;

import java.util.ArrayList;

/**
 * Clase contenedora del sistema: implemente aqui la logica. Use ArrayList para
 * guardar los objetos. Cree en el paquete modelo las demas clases que necesite.
 * NO cambie el nombre ni los parametros de estos metodos: el controlador los
 * usa tal cual.
 */
public class CentralEnvios {

    private ArrayList<Vehiculo> vehiculos;
    private ArrayList<Paquete> pendientes;

    public CentralEnvios() {
        vehiculos = new ArrayList<>();
        pendientes = new ArrayList<>();
    }

    private Vehiculo buscarPorPlaca(String placa) {
        for (Vehiculo v : vehiculos) {
            if (v.getPlaca().equalsIgnoreCase(placa)) {
                return v;
            }
        }
        return null;
    }

    private boolean existeGuia(String guia) {
        for (Paquete p : pendientes) {
            if (p.getGuia().equalsIgnoreCase(guia)) {
                return true;
            }
        }
        for (Vehiculo v : vehiculos) {
            for (Paquete p : v.getPaquetes()) {
                if (p.getGuia().equalsIgnoreCase(guia)) {
                    return true;
                }
            }
        }
        return false;
    }

    private Vehiculo buscarMejorVehiculo(double peso) {
        Vehiculo elegido = null;
        double mayorLibre = -1;

        for (Vehiculo v : vehiculos) {
            if (v.getEstado().equalsIgnoreCase("DISPONIBLE")) {
                double libre = v.getCapacidadLibre();
                if (libre >= peso && libre > mayorLibre) {
                    mayorLibre = libre;
                    elegido = v;
                }
            }
        }
        return elegido;
    }

    // RF1. Vehiculos - boton "Registrar vehiculo"
    public String registrarVehiculo(String placa, double capacidad) {
        if (placa.isEmpty()) {
            return "ERROR: La placa es obligatoria";
        }
        if (buscarPorPlaca(placa) != null) {
            return "ERROR: La placa ya esta registrada";
        }
        if (capacidad < 100 || capacidad > 2000) {
            return "ERROR: La capacidad debe estar entre 100 y 2000 kg";
        }

        Vehiculo nuevo = new Vehiculo(placa, capacidad);
        vehiculos.add(nuevo);
        return "Vehiculo " + placa + " registrado exitosamente";
    }

    // RF1. Vehiculos - boton "Ver estado"
    public String verEstado() {
        if (vehiculos.isEmpty() && pendientes.isEmpty()) {
            return "ERROR: No hay vehiculos ni paquetes registrados";
        }

        String resultado = "";
        for (Vehiculo v : vehiculos) {
            resultado += v.getPlaca() + " [" + v.getEstado() + "] - Carga: "
                    + v.getPesoCargado() + "/" + v.getCapacidad() + " kg\n";
            resultado += "  Paquetes: ";
            if (v.getPaquetes().isEmpty()) {
                resultado += "Ninguno";
            } else {
                for (Paquete p : v.getPaquetes()) {
                    resultado += p.getGuia() + " (" + p.getDestino() + ", " + p.getPeso() + " kg), ";
                }
            }
            resultado += "\n";
        }

        resultado += "--- PENDIENTES ---\n";
        if (pendientes.isEmpty()) {
            resultado += "No hay paquetes pendientes";
        } else {
            for (Paquete p : pendientes) {
                resultado += p.getGuia() + " (" + p.getDestino() + ", " + p.getPeso() + " kg)\n";
            }
        }

        return resultado;
    }

    // RF2. Registrar paquete - boton "Registrar paquete"
    public String registrarPaquete(String guia, String destino, double peso) {
        if (guia.isEmpty() || destino.isEmpty()) {
            return "ERROR: La guia y el destino son obligatorios";
        }
        if (existeGuia(guia)) {
            return "ERROR: La guia ya existe en el sistema";
        }
        if (peso <= 0) {
            return "ERROR: El peso debe ser mayor que cero";
        }

        Paquete nuevo = new Paquete(guia, destino, peso);
        Vehiculo destinoVehiculo = buscarMejorVehiculo(peso);

        if (destinoVehiculo != null) {
            destinoVehiculo.getPaquetes().add(nuevo);
            return "Paquete " + guia + " asignado al vehiculo " + destinoVehiculo.getPlaca()
                    + ". Capacidad libre restante: " + destinoVehiculo.getCapacidadLibre() + " kg";
        } else {
            pendientes.add(nuevo);
            return "No hay vehiculo disponible con capacidad suficiente. Paquete " + guia + " quedo en pendientes";
        }
    }

    // RF3. Enviar vehiculo a taller - boton "Enviar a taller"
    public String enviarATaller(String placa) {
        if (placa.isEmpty()) {
            return "ERROR: La placa es obligatoria";
        }

        Vehiculo vehiculoTaller = buscarPorPlaca(placa);
        if (vehiculoTaller == null) {
            return "ERROR: El vehiculo no existe";
        }
        if (vehiculoTaller.getEstado().equalsIgnoreCase("EN TALLER")) {
            return "ERROR: El vehiculo ya se encuentra en taller";
        }

        vehiculoTaller.setEstado("EN TALLER");
        ArrayList<Paquete> aRedistribuir = new ArrayList<>(vehiculoTaller.getPaquetes());
        vehiculoTaller.getPaquetes().clear();
        if (aRedistribuir.isEmpty()) {
            return "Vehiculo " + placa + " enviado a taller. No tenia paquetes cargados.";
        }

        String detalle = "Vehiculo " + placa + " enviado a taller.\n";
        int redistribuidos = 0;
        int aPendientes = 0;

        for (Paquete p : aRedistribuir) {
            Vehiculo receptor = buscarMejorVehiculo(p.getPeso());
            if (receptor != null) {
                receptor.getPaquetes().add(p);
                redistribuidos++;
                detalle += "- Paquete " + p.getGuia() + " reasignado a " + receptor.getPlaca() + "\n";
            } else {
                pendientes.add(p);
                aPendientes++;
                detalle += "- Paquete " + p.getGuia() + " enviado a pendientes\n";
            }
        }

        detalle += "Total redistribuidos: " + redistribuidos + " | Total a pendientes: " + aPendientes;
        return detalle;
    }
}
