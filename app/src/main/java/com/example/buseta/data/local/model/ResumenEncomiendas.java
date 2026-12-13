package com.example.buseta.data.local.model;

/**
 * Proyección agregada de encomiendas calculada en SQLite para el cuadre de caja.
 */
public class ResumenEncomiendas {

    public int totalEncomiendas;
    public int pagadas;
    public int porCobrar;
    public int entregadas;
    public long recaudadoEfectivo;
    public long recaudadoTransferencia;
    public long pendienteCobro;

    public ResumenEncomiendas(
            int totalEncomiendas,
            int pagadas,
            int porCobrar,
            int entregadas,
            long recaudadoEfectivo,
            long recaudadoTransferencia,
            long pendienteCobro
    ) {
        this.totalEncomiendas = totalEncomiendas;
        this.pagadas = pagadas;
        this.porCobrar = porCobrar;
        this.entregadas = entregadas;
        this.recaudadoEfectivo = recaudadoEfectivo;
        this.recaudadoTransferencia = recaudadoTransferencia;
        this.pendienteCobro = pendienteCobro;
    }
}
