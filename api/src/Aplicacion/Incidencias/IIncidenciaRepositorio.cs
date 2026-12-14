using Dominio.Entidades;

namespace Aplicacion.Incidencias;

/// <summary>Contrato de persistencia; lo implementa Infraestructura.</summary>
public interface IIncidenciaRepositorio
{
    Task<IReadOnlyList<Incidencia>> ObtenerTodasAsync(CancellationToken ct);
    Task<Incidencia?> ObtenerPorIdAsync(int id, CancellationToken ct);
    Task<Incidencia> AgregarAsync(Incidencia incidencia, CancellationToken ct);
    Task ActualizarAsync(Incidencia incidencia, CancellationToken ct);
    Task<bool> EliminarAsync(int id, CancellationToken ct);
}
