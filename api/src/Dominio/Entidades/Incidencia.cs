using Dominio.Excepciones;

namespace Dominio.Entidades;

public class Incidencia
{
    public const int MaxTitulo = 120;
    public const int MaxDescripcion = 1000;

    public int Id { get; set; }
    public string Titulo { get; private set; }
    public string Descripcion { get; private set; }
    public EstadoIncidencia Estado { get; private set; }

    public Incidencia(string? titulo, string? descripcion, EstadoIncidencia estado = EstadoIncidencia.Abierta)
    {
        Titulo = ValidarTexto(titulo, "titulo", MaxTitulo);
        Descripcion = ValidarTexto(descripcion, "descripcion", MaxDescripcion);
        Estado = ValidarEstado(estado);
    }

    public void Actualizar(string? titulo, string? descripcion, EstadoIncidencia estado)
    {
        Titulo = ValidarTexto(titulo, "titulo", MaxTitulo);
        Descripcion = ValidarTexto(descripcion, "descripcion", MaxDescripcion);
        Estado = ValidarEstado(estado);
    }

    public void CambiarEstado(EstadoIncidencia estado) => Estado = ValidarEstado(estado);

    private static string ValidarTexto(string? valor, string campo, int max)
    {
        if (string.IsNullOrWhiteSpace(valor))
            throw new ValidacionException(campo, $"El campo '{campo}' es obligatorio.");
        var limpio = valor.Trim();
        if (limpio.Length > max)
            throw new ValidacionException(campo, $"El campo '{campo}' no puede superar {max} caracteres.");
        return limpio;
    }

    private static EstadoIncidencia ValidarEstado(EstadoIncidencia estado) =>
        Enum.IsDefined(estado) ? estado : throw new ValidacionException("estado", "Estado inválido. Use 'Abierta' o 'Resuelta'.");
}
