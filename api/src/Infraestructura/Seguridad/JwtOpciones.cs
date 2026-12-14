using System.Security.Cryptography;
using System.Text;
using Microsoft.Extensions.Configuration;

namespace Infraestructura.Seguridad;

public sealed class JwtOpciones
{
    public string Emisor { get; set; } = "IncidenciasApi";
    public string Audiencia { get; set; } = "IncidenciasApp";
    public string Clave { get; set; } = "";
    public int ExpiracionMinutos { get; set; } = 30;

    /// <summary>
    /// Lee la sección "Jwt". La clave NUNCA se guarda en el repositorio:
    /// en producción llega por variable de entorno (Jwt__Clave) y en desarrollo,
    /// si no existe, se genera una aleatoria al arrancar (los tokens caducan al reiniciar).
    /// </summary>
    public static JwtOpciones Cargar(IConfiguration config, bool esDesarrollo)
    {
        var o = config.GetSection("Jwt").Get<JwtOpciones>() ?? new JwtOpciones();

        if (string.IsNullOrWhiteSpace(o.Clave))
        {
            if (!esDesarrollo)
                throw new InvalidOperationException("Falta la clave JWT. Defina la variable de entorno Jwt__Clave (mínimo 32 caracteres).");
            o.Clave = Convert.ToBase64String(RandomNumberGenerator.GetBytes(48));
        }

        if (Encoding.UTF8.GetByteCount(o.Clave) < 32)
            throw new InvalidOperationException("La clave JWT debe tener al menos 32 caracteres.");
        if (o.ExpiracionMinutos <= 0) o.ExpiracionMinutos = 30;
        return o;
    }
}
