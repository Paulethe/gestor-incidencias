namespace Dominio.Excepciones;

/// <summary>Se lanza cuando una regla de negocio o de validación no se cumple.</summary>
public sealed class ValidacionException(string campo, string mensaje) : Exception(mensaje)
{
    public string Campo { get; } = campo;
}
