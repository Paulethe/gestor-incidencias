using Dominio.Entidades;
using Dominio.Excepciones;

namespace Aplicacion.Incidencias;

public sealed class IncidenciaServicio(IIncidenciaRepositorio repositorio) : IIncidenciaServicio
{
    public async Task<IReadOnlyList<IncidenciaDto>> ListarAsync(CancellationToken ct) =>
        (await repositorio.ObtenerTodasAsync(ct)).Select(Mapear).ToList();

    public async Task<IncidenciaDto?> ObtenerAsync(int id, CancellationToken ct)
    {
        var i = await repositorio.ObtenerPorIdAsync(id, ct);
        return i is null ? null : Mapear(i);
    }

    public async Task<IncidenciaDto> CrearAsync(CrearIncidenciaSolicitud s, CancellationToken ct)
    {
        var nueva = new Incidencia(s.Titulo, s.Descripcion);
        return Mapear(await repositorio.AgregarAsync(nueva, ct));
    }

    public async Task<IncidenciaDto?> ActualizarAsync(int id, ActualizarIncidenciaSolicitud s, CancellationToken ct)
    {
        var i = await repositorio.ObtenerPorIdAsync(id, ct);
        if (i is null) return null;
        i.Actualizar(s.Titulo, s.Descripcion, s.Estado ?? throw EstadoObligatorio());
        await repositorio.ActualizarAsync(i, ct);
        return Mapear(i);
    }

    public async Task<IncidenciaDto?> CambiarEstadoAsync(int id, CambiarEstadoSolicitud s, CancellationToken ct)
    {
        var i = await repositorio.ObtenerPorIdAsync(id, ct);
        if (i is null) return null;
        i.CambiarEstado(s.Estado ?? throw EstadoObligatorio());
        await repositorio.ActualizarAsync(i, ct);
        return Mapear(i);
    }

    public Task<bool> EliminarAsync(int id, CancellationToken ct) => repositorio.EliminarAsync(id, ct);

    private static ValidacionException EstadoObligatorio() => new("estado", "El campo 'estado' es obligatorio.");
    private static IncidenciaDto Mapear(Incidencia i) => new(i.Id, i.Titulo, i.Descripcion, i.Estado);
}
