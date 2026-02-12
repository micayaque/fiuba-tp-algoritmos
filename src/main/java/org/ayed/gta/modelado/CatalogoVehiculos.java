package org.ayed.gta.modelado;

import org.ayed.tda.lista.Lista;

public class CatalogoVehiculos {

    public Lista<Vehiculo> crearVehiculos() {
        Lista<Vehiculo> vehiculos = new Lista<>();
        vehiculos.agregar(new Auto("Peugeot 306", 10000, 50, 0, 190, "Peugeot"));
        vehiculos.agregar(new Auto("Peugeot 308", 25000, 55, 0, 210, "Peugeot"));
        vehiculos.agregar(new Auto("Pegassi Zentorno", 725000, 70, 0, 343, "Pegassi"));
        vehiculos.agregar(new Auto("Karin Sultan", 12000, 55, 0, 235, "Karin"));
        vehiculos.agregar(new Auto("Vapid Dominator", 35000, 65, 0, 245, "Vapid"));
        vehiculos.agregar(new Moto("Shitzu Hakuchou", 82000, 30, 0, 290, "Shitzu"));
        vehiculos.agregar(new Moto("Pegassi Bati 801", 15000, 25, 0, 298, "Pegassi"));
        return vehiculos;
    }
}
