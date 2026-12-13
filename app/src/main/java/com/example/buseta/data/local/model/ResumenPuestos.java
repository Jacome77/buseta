package com.example.buseta.data.local.model;

/**
 * Proyección agregada calculada directamente por Room/SQLite para el encabezado
 * y el cuadre de caja en tiempo real.
 */
public class ResumenPuestos {

    public int totalPuestos;
    public int ocupados;
    public int pagados;
    public int porCobrar;
    public int totalMaletas;
    public long recaudadoEfectivo;
    public long recaudadoTransferencia;
    public long pendienteCobro;

    public ResumenPuestos(
            int totalPuestos,
            int ocupados,
            int pagados,
            int porCobrar,
            int totalMaletas,
            long recaudadoEfectivo,
            long recaudadoTransferencia,
            long pendienteCobro
    ) {
        this.totalPuestos = totalPuestos;
        this.ocupados = ocupados;
        this.pagados = pagados;
        this.porCobrar = porCobrar;
        this.totalMaletas = totalMaletas;
        this.recaudadoEfectivo = recaudadoEfectivo;
        this.recaudadoTransferencia = recaudadoTransferencia;
        this.pendienteCobro = pendienteCobro;
    }
}
