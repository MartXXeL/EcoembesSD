package es.deusto.sd.contsocket.model;

public class ContenedorCarga {
    private int id;
    private int capacidad;
    private int cantidadActual;

    public ContenedorCarga() {}

    public ContenedorCarga(int id, int capacidad, int cantidadActual) {
        this.id = id;
        this.capacidad = capacidad;
        this.cantidadActual = cantidadActual;
    }

    public int getId() {
        return id;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getCantidadActual() {
        return cantidadActual;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public void setCantidadActual(int cantidadActual) {
        this.cantidadActual = cantidadActual;
    }

    @Override
    public String toString() {
        return "ContenedorCarga{" +
                "id=" + id +
                ", capacidad=" + capacidad +
                ", cantidadActual=" + cantidadActual +
                '}';
    }
}
