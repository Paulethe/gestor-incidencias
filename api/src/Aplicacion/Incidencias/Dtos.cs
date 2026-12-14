using Dominio.Entidades;

namespace Aplicacion.Incidencias;

public sealed record IncidenciaDto(int Id, string Titulo, string Descripcion, EstadoIncidencia Estado);
public sealed record CrearIncidenciaSolicitud(string? Titulo, string? Descripcion);
public sealed record ActualizarIncidenciaSolicitud(string? Titulo, string? Descripcion, EstadoIncidencia? Estado);
public sealed record CambiarEstadoSolicitud(EstadoIncidencia? Estado);
