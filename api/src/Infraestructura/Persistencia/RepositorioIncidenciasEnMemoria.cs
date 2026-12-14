using System.Collections.Concurrent;
using Aplicacion.Incidencias;
using Dominio.Entidades;

namespace Infraestructura.Persistencia;

/// <summary>Almacenamiento en memoria con datos ficticios (se reinicia al reiniciar la API).</summary>
public sealed class RepositorioIncidenciasEnMemoria : IIncidenciaRepositorio
{
    private readonly ConcurrentDictionary<int, Incidencia> _datos = new();
    private int _siguienteId;

    public RepositorioIncidenciasEnMemoria()
    {
        Sembrar("Impresora de planta baja sin tóner", "La impresora compartida de recepción no imprime desde ayer.", EstadoIncidencia.Abierta);
        Sembrar("No carga el portal de clientes", "El portal muestra error 500 al iniciar sesión desde la oficina norte.", EstadoIncidencia.Abierta);
        Sembrar("Solicitud de licencia de diseño", "Se necesita instalar la licencia del software de diseño en el equipo de marketing.", EstadoIncidencia.Resuelta);
        Sembrar("Wi-Fi intermitente en sala de reuniones", "La red cae cada 10 minutos durante las videollamadas.", EstadoIncidencia.Abierta);
        Sembrar("Restablecer contraseña de correo", "Un usuario olvidó la contraseña y no puede acceder a su correo.", EstadoIncidencia.Resuelta);
    }

    private void Sembrar(string titulo, string descripcion, EstadoIncidencia estado)
    {
        var i = new Incidencia(titulo, descripcion, estado) { Id = Interlocked.Increment(ref _siguienteId) };
        _datos[i.Id] = i;
    }

    public Task<IReadOnlyList<Incidencia>> ObtenerTodasAsync(CancellationToken ct) =>
        Task.FromResult<IReadOnlyList<Incidencia>>(_datos.Values.OrderBy(i => i.Id).ToList());

    public Task<Incidencia?> ObtenerPorIdAsync(int id, CancellationToken ct) =>
        Task.FromResult(_datos.TryGetValue(id, out var i) ? i : null);

    public Task<Incidencia> AgregarAsync(Incidencia incidencia, CancellationToken ct)
    {
        incidencia.Id = Interlocked.Increment(ref _siguienteId);
        _datos[incidencia.Id] = incidencia;
        return Task.FromResult(incidencia);
    }

    public Task ActualizarAsync(Incidencia incidencia, CancellationToken ct)
    {
        _datos[incidencia.Id] = incidencia;
        return Task.CompletedTask;
    }

    public Task<bool> EliminarAsync(int id, CancellationToken ct) =>
        Task.FromResult(_datos.TryRemove(id, out _));
}
