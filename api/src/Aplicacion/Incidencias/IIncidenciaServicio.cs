namespace Aplicacion.Incidencias;

/// <summary>Casos de uso de incidencias.</summary>
public interface IIncidenciaServicio
{
    Task<IReadOnlyList<IncidenciaDto>> ListarAsync(CancellationToken ct);
    Task<IncidenciaDto?> ObtenerAsync(int id, CancellationToken ct);
    Task<IncidenciaDto> CrearAsync(CrearIncidenciaSolicitud solicitud, CancellationToken ct);
    Task<IncidenciaDto?> ActualizarAsync(int id, ActualizarIncidenciaSolicitud solicitud, CancellationToken ct);
    Task<IncidenciaDto?> CambiarEstadoAsync(int id, CambiarEstadoSolicitud solicitud, CancellationToken ct);
    Task<bool> EliminarAsync(int id, CancellationToken ct);
}
