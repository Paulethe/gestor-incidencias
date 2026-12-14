using System.Security.Cryptography;
using System.Text;
using Aplicacion.Autenticacion;
using Microsoft.Extensions.Configuration;

namespace Infraestructura.Seguridad;

/// <summary>Valida contra la cuenta de prueba definida en configuración ("CuentaPrueba").</summary>
public sealed class ValidadorCredencialesConfig(IConfiguration config) : IValidadorCredenciales
{
    public bool Validar(string usuario, string password)
    {
        var u = config["CuentaPrueba:Usuario"];
        var p = config["CuentaPrueba:Password"];
        if (string.IsNullOrEmpty(u) || string.IsNullOrEmpty(p)) return false;

        // Comparación en tiempo constante para ambos campos.
        var okUsuario = CryptographicOperations.FixedTimeEquals(Encoding.UTF8.GetBytes(usuario), Encoding.UTF8.GetBytes(u));
        var okPassword = CryptographicOperations.FixedTimeEquals(Encoding.UTF8.GetBytes(password), Encoding.UTF8.GetBytes(p));
        return okUsuario & okPassword;
    }
}
